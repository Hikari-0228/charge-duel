#!/usr/bin/env sh
# Charge//Duel：開伺服器。用法：./start-server.sh [port]（預設 5000）
cd "$(dirname "$0")" || exit 1
[ -f target/charge-duel.jar ] || ./build.sh || exit 1
PORT="${1:-5000}"
echo
echo " 其他電腦請輸入這台的 IP："
(hostname -I 2>/dev/null || ipconfig getifaddr en0 2>/dev/null) | tr ' ' '\n' | grep -v '^$' | sed 's/^/   /'
echo
echo " 伺服器啟動中（port $PORT），按 Ctrl+C 關閉"
echo
exec java -Dstdout.encoding=UTF-8 -jar target/charge-duel.jar server "$PORT"
