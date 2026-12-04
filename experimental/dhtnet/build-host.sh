set -eu
ROOT_DIR=$(cd "$(dirname "$0")/../.." && pwd)
BUILD_DIR="${RUNNER_TEMP:-/tmp}/yoxy-dht-host"
mkdir -p "$BUILD_DIR"
cd "$BUILD_DIR"
if [ ! -d jami-daemon-556656b39b31e225ca010ce16daa3ae3bc16e415 ]; then
 curl -fsSL --retry 3 https://codeload.github.com/savoirfairelinux/jami-daemon/tar.gz/556656b39b31e225ca010ce16daa3ae3bc16e415 -o jami.tar.gz
 tar xf jami.tar.gz
fi
export CMAKE_BUILD_PARALLEL_LEVEL=2
export CFLAGS="-fPIC" CXXFLAGS="-fPIC"
export CC=gcc CXX=g++ AR=ar RANLIB=ranlib STRIP=strip LD=ld
cd jami-daemon-556656b39b31e225ca010ce16daa3ae3bc16e415
mkdir -p contrib/build-host
cd contrib/build-host
../bootstrap --build=x86_64-linux-gnu --host=x86_64-linux-gnu --disable-all --enable-dhtnet --ignore-system-libs
make -j1 .dhtnet DHTNET_URL=https://codeload.github.com/savoirfairelinux/dhtnet/tar.gz/1f1e277ef4af292d660e5c2e45be8ce5a9f3ef49
PREFIX="$(cd ../x86_64-linux-gnu && pwd)"
export PKG_CONFIG_LIBDIR="$PREFIX/lib/pkgconfig" PKG_CONFIG_PATH="$PREFIX/lib/pkgconfig"
mkdir -p "$BUILD_DIR/bridge" "$ROOT_DIR/dht-host/lib/linux-x86_64"
LIBS=$(pkg-config --libs --static opendht libpjproject | sed 's/-lstdc++//g')
# Diagnostic host build; same DHTNet bridge code as Android.
"$CXX" -std=c++20 -O2 -fPIC -shared -pthread -DASIO_STANDALONE -DMSGPACK_NO_BOOST -DPJ_AUTOCONF=1 \
 -I"$PWD/dhtnet/include" -I"$PWD/dhtnet/tools" -I"$PREFIX/include" \
 "$ROOT_DIR/experimental/dhtnet/yoxy_dht.cpp" "$PWD/dhtnet/tools/common.cpp" \
 -L"$PREFIX/lib" -Wl,--start-group -ldhtnet $LIBS -lfmt -lnatpmp -lupnp -lixml -Wl,--end-group \
 -Wl,-z,max-page-size=16384 -Wl,--no-undefined \
 -o "$BUILD_DIR/bridge/libyoxydht.so"
"$STRIP" --strip-unneeded "$BUILD_DIR/bridge/libyoxydht.so"
cp "$BUILD_DIR/bridge/libyoxydht.so" "$ROOT_DIR/dht-host/lib/linux-x86_64/"
cd "$ROOT_DIR"
tar czf dht-host/upstream-sources.tar.gz -C "$BUILD_DIR/jami-daemon-556656b39b31e225ca010ce16daa3ae3bc16e415" contrib/src contrib/tarballs
sha256sum dht-host/lib/linux-x86_64/* > dht-host/SHA256SUMS

