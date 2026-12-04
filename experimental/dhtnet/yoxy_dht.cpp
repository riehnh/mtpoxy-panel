// SPDX-License-Identifier: GPL-3.0-or-later
// Local SOCKS transport over authenticated DHTNet channels. No direct fallback.
#include "common.h"
#include "fileutils.h"
#include "channel_socket.h"
#include <asio.hpp>
#include <deque>
#include <atomic>
#include <thread>
#include <fstream>
using namespace dhtnet;
namespace {
std::atomic<int> channels{0}, phase{0}, status4{0}, status6{0};
std::atomic<unsigned long long> received{0}, sent{0};
std::string lastError;
struct Pipe: std::enable_shared_from_this<Pipe> {
 std::shared_ptr<asio::ip::tcp::socket> tcp;
 std::shared_ptr<ChannelSocket> channel;
 std::array<uint8_t,32768> input;
 std::deque<std::shared_ptr<std::vector<uint8_t>>> output;
 std::shared_ptr<asio::steady_timer> deadline;
 bool closed=false;
 Pipe(std::shared_ptr<asio::ip::tcp::socket> s):tcp(s){}
 void close(){if(closed)return;closed=true;std::error_code e;tcp->close(e);if(channel){channel->shutdown();channels--;}if(deadline)deadline->cancel();}
 void read(){auto self=shared_from_this();tcp->async_read_some(asio::buffer(input),[self](auto e,size_t n){if(e){self->close();return;}std::error_code error;size_t done=0;while(done<n){auto k=self->channel->write(self->input.data()+done,n-done,error);if(error||!k){self->close();return;}done+=k;}sent+=n;self->read();});}
 void write(){if(output.empty()||closed)return;auto self=shared_from_this();asio::async_write(*tcp,asio::buffer(*output.front()),[self](auto e,size_t n){if(e){self->close();return;}received+=n;self->output.pop_front();self->write();});}
 void attach(std::shared_ptr<ChannelSocket> c){if(closed){if(c)c->shutdown();return;}if(!c){phase=3;close();return;}deadline->cancel();channel=c;channels++;phase=2;std::weak_ptr<Pipe> weak=shared_from_this();
  c->setOnRecv([weak](const uint8_t* p,size_t n){auto self=weak.lock();if(!self)return n;auto data=std::make_shared<std::vector<uint8_t>>(p,p+n);asio::post(self->tcp->get_executor(),[self,data]{if(self->closed)return;size_t queued=0;for(auto& b:self->output)queued+=b->size();if(queued+data->size()>1048576){self->close();return;}bool idle=self->output.empty();self->output.push_back(data);if(idle)self->write();});return n;});
  c->onShutdown([weak](const std::error_code&){if(auto self=weak.lock())asio::post(self->tcp->get_executor(),[self]{self->close();});});read();
 }
};
struct Engine {
 std::shared_ptr<asio::io_context> io=std::make_shared<asio::io_context>();
 asio::executor_work_guard<asio::io_context::executor_type> work=asio::make_work_guard(*io);
 std::shared_ptr<tls::CertificateStore> store;
 std::shared_ptr<IceTransportFactory> ice;
 std::shared_ptr<ConnectionManager> manager;
 std::shared_ptr<dht::crypto::Certificate> peer;
 std::unique_ptr<asio::ip::tcp::acceptor> listener;
 std::thread thread;
 void accept(){auto sock=std::make_shared<asio::ip::tcp::socket>(*io);listener->async_accept(*sock,[this,sock](auto e){if(!e){if(channels>=32){std::error_code ec;sock->close(ec);}else{auto pipe=std::make_shared<Pipe>(sock);pipe->deadline=std::make_shared<asio::steady_timer>(*io,std::chrono::seconds(75));pipe->deadline->async_wait([pipe](auto e){if(!e){phase=4;pipe->close();}});phase=1;manager->connectDevice(peer,"nc://127.0.0.1:19081",[this,pipe](std::shared_ptr<ChannelSocket> c,const auto&){asio::post(*io,[pipe,c]{pipe->attach(c);});});}}if(listener->is_open())accept();});}
 void start(const char* root,const char* bootstrap,const char* stun,const char* turn,const char* user,const char* pass,const char* realm,int port){
  setenv("DHTNET_CACHE_DIR",root,1);std::filesystem::path dir(root);
  dht::crypto::Identity identity(std::make_unique<dht::crypto::PrivateKey>(fileutils::loadFile(dir/"client.pem")),std::make_unique<dht::crypto::Certificate>(fileutils::loadFile(dir/"client.crt")));
  peer=std::make_shared<dht::crypto::Certificate>(fileutils::loadFile(dir/"server.crt"));
  store=std::make_shared<tls::CertificateStore>(dir/"certStore",nullptr);ice=std::make_shared<IceTransportFactory>(nullptr);
  auto config=connectionManagerConfig(identity,bootstrap,nullptr,store,io,ice,turn,user,pass,realm,false);
  config->upnpEnabled=false;config->stunEnabled=stun && *stun;config->stunServer=stun?stun:"";config->dht->setOnStatusChanged([](auto a,auto b){status4=static_cast<int>(a);status6=static_cast<int>(b);});config->legacyMode=LegacyMode::Enabled;manager=std::make_shared<ConnectionManager>(std::move(config));manager->dhtStarted();
  manager->onICERequest([this](const DeviceId& id){return id==peer->getLongId();});
  manager->onChannelRequest([](const std::shared_ptr<dht::crypto::Certificate>&,const std::string&){return false;});
  listener=std::make_unique<asio::ip::tcp::acceptor>(*io,asio::ip::tcp::endpoint(asio::ip::make_address("127.0.0.1"),port));accept();thread=std::thread([this]{try{io->run();}catch(const std::exception& e){lastError=e.what();}});thread.detach();
 }
};
Engine* engine=nullptr;
}
extern "C" __attribute__((visibility("default"))) int yoxy_dht_start(const char* root,const char* bootstrap,int port){try{if(engine)return -2;engine=new Engine;engine->start(root,bootstrap,"","","","","",port);return 0;}catch(const std::exception& e){lastError=e.what();return -1;}}
extern "C" __attribute__((visibility("default"))) const char* yoxy_dht_error(){return lastError.c_str();}
extern "C" __attribute__((visibility("default"))) int yoxy_dht_channels(){return channels;}
extern "C" __attribute__((visibility("default"))) unsigned long long yoxy_dht_rx(){return received;}
extern "C" __attribute__((visibility("default"))) unsigned long long yoxy_dht_tx(){return sent;}

extern "C" __attribute__((visibility("default"))) void yoxy_dht_network_changed(){if(engine && engine->manager)engine->manager->connectivityChanged();}

extern "C" __attribute__((visibility("default"))) int yoxy_dht_start_v2(const char* root,const char* bootstrap,const char* stun,const char* turn,const char* user,const char* pass,const char* realm,int port){try{if(engine)return -2;engine=new Engine;engine->start(root,bootstrap,stun,turn,user,pass,realm,port);return 0;}catch(const std::exception& e){lastError=e.what();return -1;}}
extern "C" __attribute__((visibility("default"))) const char* yoxy_dht_status(){thread_local std::string text;text="phase="+std::to_string(phase.load())+"; DHT4="+std::to_string(status4.load())+"; DHT6="+std::to_string(status6.load())+"; channels="+std::to_string(channels.load());return text.c_str();}
