set -eu
ROOT_DIR=$(cd "$(dirname "$0")/../.." && pwd)
BUILD_DIR="${RUNNER_TEMP:-/tmp}/yoxy-dht-native"
mkdir -p "$BUILD_DIR"
cd "$BUILD_DIR"
if [ ! -d jami-daemon-556656b39b31e225ca010ce16daa3ae3bc16e415 ]; then
 curl -fsSL --retry 3 https://codeload.github.com/savoirfairelinux/jami-daemon/tar.gz/556656b39b31e225ca010ce16daa3ae3bc16e415 -o jami.tar.gz
 tar xf jami.tar.gz
fi
export ANDROID_NDK="${ANDROID_NDK:-${ANDROID_HOME:-/opt/android-sdk}/ndk/27.2.12479018}"
export ANDROID_ABI=arm64-v8a ANDROID_API=26
export CMAKE_BUILD_PARALLEL_LEVEL=2
export PATH="$ANDROID_NDK/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH"
export CC=aarch64-linux-android26-clang CXX=aarch64-linux-android26-clang++
export AR=llvm-ar RANLIB=llvm-ranlib STRIP=llvm-strip LD=ld.lld
cd jami-daemon-556656b39b31e225ca010ce16daa3ae3bc16e415
mkdir -p contrib/build-android
cd contrib/build-android
../bootstrap --build=x86_64-linux-gnu --host=aarch64-linux-android --disable-all --enable-dhtnet --ignore-system-libs
make -j1 .dhtnet DHTNET_URL=https://codeload.github.com/savoirfairelinux/dhtnet/tar.gz/1f1e277ef4af292d660e5c2e45be8ce5a9f3ef49
PREFIX="$(cd ../aarch64-linux-android && pwd)"
export PKG_CONFIG_LIBDIR="$PREFIX/lib/pkgconfig" PKG_CONFIG_PATH="$PREFIX/lib/pkgconfig"
mkdir -p "$BUILD_DIR/bridge" "$ROOT_DIR/dht-native/lib/arm64-v8a"
LIBS=$(pkg-config --libs --static opendht libpjproject | sed 's/-lstdc++//g')
# Use the NDK target wrapper directly; do not allow host-architecture linking.
"$CXX" -std=c++20 -O2 -fPIC -shared -pthread -DASIO_STANDALONE -DMSGPACK_NO_BOOST -DPJ_AUTOCONF=1 \
 -I"$PWD/dhtnet/include" -I"$PWD/dhtnet/tools" -I"$PREFIX/include" \
 "$ROOT_DIR/experimental/dhtnet/yoxy_dht.cpp" "$PWD/dhtnet/tools/common.cpp" \
 -L"$PREFIX/lib" -Wl,--start-group -ldhtnet $LIBS -lfmt -lnatpmp -lupnp -lixml -Wl,--end-group \
 -Wl,-z,max-page-size=16384 -Wl,--no-undefined -lc++_shared -llog -landroid \
 -o "$BUILD_DIR/bridge/libyoxydht.so"
"$STRIP" --strip-unneeded "$BUILD_DIR/bridge/libyoxydht.so"
cp "$BUILD_DIR/bridge/libyoxydht.so" "$ROOT_DIR/dht-native/lib/arm64-v8a/"
cp "$ANDROID_NDK/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so" "$ROOT_DIR/dht-native/lib/arm64-v8a/"
"$ANDROID_NDK/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-readelf" -d "$BUILD_DIR/bridge/libyoxydht.so"
cd "$ROOT_DIR"
tar czf dht-native/upstream-sources.tar.gz -C "$BUILD_DIR/jami-daemon-556656b39b31e225ca010ce16daa3ae3bc16e415" contrib/src contrib/tarballs
sha256sum dht-native/lib/arm64-v8a/* > dht-native/SHA256SUMS
