#!/usr/bin/env bash
set -euo pipefail
if [[ ! -f app/libs/Ngoc_Rong_Offline_Yanii_v1.0.jar ]]; then
  echo 'ERROR: Copy Ngoc_Rong_Offline_Yanii_v1.0.jar to app/libs/Ngoc_Rong_Offline_Yanii_v1.0.jar first.' >&2
  exit 1
fi
./gradlew :app:assembleMidletDebug
echo 'APK output: app/build/outputs/apk/midlet/debug/'
