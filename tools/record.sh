#!/usr/bin/env bash
# 重新录制演示视频（Linux，需要 Xvfb / xdotool / ffmpeg / JDK17）。
# 用法: MINDUSTRY_JAR=/path/Mindustry.jar ./tools/record.sh   （先运行 ./build.sh）
set -euo pipefail
cd "$(dirname "$0")/.."
: "${MINDUSTRY_JAR:?}"
W=$(mktemp -d)
mkdir -p "$W/cls" "$W/data/mods" "$W/shots"
javac -encoding utf-8 --release 17 -cp "$MINDUSTRY_JAR" -d "$W/cls" tools/director/src/director/*.java
cp tools/director/mod.hjson "$W/cls/"
(cd "$W/cls" && jar cf "$W/data/mods/director.jar" .)
cp dist/WTHIT-Mindustry-1.0.0.jar "$W/data/mods/"
pgrep -x Xvfb >/dev/null || { Xvfb :99 -screen 0 1280x720x24 >/dev/null 2>&1 & sleep 2; }
DISPLAY=:99 MINDUSTRY_DATA_DIR="$W/data" WTHIT_OUT="$W/raw.mp4" WTHIT_SHOTS="$W/shots" \
  java -Xmx600m -Duser.language=zh -Duser.country=CN -Dfile.encoding=UTF-8 -jar "$MINDUSTRY_JAR" -width 1280 -height 720 > "$W/game.log" 2>&1
ffmpeg -y -loglevel error -i "$W/raw.mp4" -c:v libx264 -preset slow -crf 27 -pix_fmt yuv420p -movflags +faststart dist/WTHIT-demo.mp4
echo "OK -> dist/WTHIT-demo.mp4   (日志与截图: $W)"
