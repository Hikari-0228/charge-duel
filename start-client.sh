#!/usr/bin/env sh
# Charge//Duel：開一個遊戲視窗。同一台電腦兩人對打就執行兩次。
cd "$(dirname "$0")" || exit 1
[ -f target/charge-duel.jar ] || ./build.sh || exit 1
nohup java -jar target/charge-duel.jar >/dev/null 2>&1 &
