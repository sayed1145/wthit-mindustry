#!/usr/bin/env bash
# 构建桌面 + Android 通用 jar。
# 用法: MINDUSTRY_JAR=Mindustry.jar D8_JAR=d8.jar ANDROID_JAR=android.jar ./build.sh
set -euo pipefail
cd "$(dirname "$0")"
: "${MINDUSTRY_JAR:?请指定 v160.5 的 Mindustry.jar}"
: "${D8_JAR:?请指定 Android build-tools 的 lib/d8.jar}"
: "${ANDROID_JAR:?请指定 Android SDK 的 android.jar}"
rm -rf build && mkdir -p build/classes build/dex dist
javac -encoding utf-8 --release 17 -cp "$MINDUSTRY_JAR" -d build/classes $(find src -name '*.java')
(cd build/classes && jar cf ../classes.jar .)
java -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 14 --lib "$ANDROID_JAR" --classpath "$MINDUSTRY_JAR" --output build/dex build/classes.jar
cp -r assets/. build/classes/
cp build/dex/classes.dex LICENSE build/classes/
(cd build/classes && jar cf ../../dist/WTHIT-Mindustry-1.0.0.jar .)
echo "OK -> dist/WTHIT-Mindustry-1.0.0.jar"
