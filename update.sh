#!/usr/bin/env sh
# Charge//Duel：從 GitHub 抓最新程式碼（git pull）並重新編譯
cd "$(dirname "$0")" || exit 1
command -v git >/dev/null 2>&1 || { echo "[錯誤] 找不到 git，請先安裝，或重新從 GitHub 下載 ZIP" >&2; exit 1; }
[ -d .git ] || { echo "[錯誤] 這個資料夾不是 git clone 下來的，請用 git clone 或重新下載 ZIP" >&2; exit 1; }
echo "下載最新程式碼…"
git pull --ff-only || { echo "[錯誤] git pull 失敗；如果你自己改過檔案，請先 commit 或還原" >&2; exit 1; }
./build.sh || exit 1
echo "更新完成，接著執行 ./start-local.sh（或 start-server / start-client）"
