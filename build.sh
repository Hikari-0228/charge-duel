#!/usr/bin/env sh
# Charge//Duel：重新編譯 target/charge-duel.jar（改過程式碼後執行）
cd "$(dirname "$0")" || exit 1
if ! command -v java >/dev/null 2>&1; then
  echo "[錯誤] 找不到 Java，請先安裝 JDK 17 以上" >&2
  exit 1
fi
echo "編譯中…（第一次會自動下載 Maven，請稍等）"
./mvnw -q package -DskipTests || { echo "[錯誤] 編譯失敗" >&2; exit 1; }
echo "完成：target/charge-duel.jar"
