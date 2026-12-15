#!/usr/bin/env sh
# Charge//Duel：編譯 target/charge-duel.jar
#   ./build.sh            一定重新編譯
#   ./build.sh ifneeded   只有 jar 不存在、或程式碼比 jar 新時才編譯
cd "$(dirname "$0")" || exit 1
if ! command -v java >/dev/null 2>&1; then
  echo "[錯誤] 找不到 Java，請先安裝 JDK 17 以上" >&2
  exit 1
fi
if [ "$1" = "ifneeded" ]; then
  if [ -f target/charge-duel.jar ] && [ -z "$(find src pom.xml -newer target/charge-duel.jar -type f | head -n 1)" ]; then
    exit 0
  fi
  echo "程式碼有更新，重新編譯…"
fi
echo "編譯中…（第一次會自動下載 Maven，請稍等）"
./mvnw -q package -DskipTests || { echo "[錯誤] 編譯失敗" >&2; exit 1; }
echo "完成：target/charge-duel.jar"
