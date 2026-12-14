#!/usr/bin/env sh
# Charge//Duel：本機測試，一次開伺服器和兩個遊戲視窗。按 Ctrl+C 會一起關掉伺服器。
cd "$(dirname "$0")" || exit 1
[ -f target/charge-duel.jar ] || ./build.sh || exit 1
java -Dstdout.encoding=UTF-8 -jar target/charge-duel.jar server &
SERVER_PID=$!
trap 'kill $SERVER_PID 2>/dev/null' EXIT INT TERM
sleep 2
java -jar target/charge-duel.jar &
java -jar target/charge-duel.jar &
echo "伺服器和兩個遊戲視窗已開啟，按 Ctrl+C 關閉伺服器"
wait $SERVER_PID
