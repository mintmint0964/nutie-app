#!/usr/bin/env bash
# 가상 폰에서 누티 앱을 열고 닫으며 ① 다른 주소로 열린 뒤 아이콘을 누르면 홈이 나오는지 ② 로딩 화면에서 멈추지 않는지 본다.
# 사용: emulator-relaunch-test.sh <apk> <결과 폴더>
set -u
APK="$1"; OUT="$2"; PKG=kr.nutie.app; COMP="$PKG/com.google.androidbrowserhelper.trusted.LauncherActivity"
mkdir -p "$OUT"; FAIL=0
top() { adb shell dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity|ResumedActivity:' | tr -d '\r' | sed 's/^ *//'; }
urls() { curl -s -m 5 http://127.0.0.1:9222/json/list | python3 -c 'import sys,json
try: print(" ".join(p["url"] for p in json.load(sys.stdin) if p.get("type")=="page") or "-")
except Exception as e: print("devtools-error")'; }
shot() { adb exec-out screencap -p > "$OUT/$1.png"; }
icon() { adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n "$COMP" -f 0x10200000 >/dev/null 2>&1; }
view() { adb shell am start -a android.intent.action.VIEW -d "$1" -n "$COMP" -f 0x10000000 >/dev/null 2>&1; }
home() { adb shell input keyevent HOME; }
back() { adb shell input keyevent BACK; }
reset() { home; adb shell am force-stop $PKG; adb shell am force-stop com.android.chrome; sleep 2; }
report() { echo "RESULT $1 | $2"; }
onchrome() { top | grep -q 'com.android.chrome'; }

adb install -r "$APK" >/dev/null || { echo "install failed"; exit 1; }
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS 2>/dev/null
adb shell 'echo "chrome --disable-fre --no-default-browser-check --no-first-run" > /data/local/tmp/chrome-command-line'
adb shell am set-debug-app --persistent com.android.chrome
adb shell dumpsys package com.android.chrome | grep -m1 versionName
adb forward tcp:9222 localabstract:chrome_devtools_remote >/dev/null
reset; icon; sleep 25; shot 00-first; echo "first: $(top) | $(urls)"

echo "== A. 위젯(성장현황) → 홈 → 앱 아이콘"
reset; view "https://nutie.kr/admin/growth/"; sleep 15; shot A1-growth; echo "growth: $(top) | $(urls)"
home; sleep 3; icon; sleep 12; shot A2-icon; U="$(urls)"; echo "icon: $(top) | $U"
case "$U" in *admin/growth*) report A "FAIL 아이콘을 눌러도 성장현황이 그대로: $U"; FAIL=1;; *nutie.kr*) report A "PASS $U";; *) report A "FAIL 확인 불가: $U"; FAIL=1;; esac

echo "== B. 아이콘으로 연 뒤 홈에 갔다 와도 보던 화면 유지"
reset; icon; sleep 12; curl -s http://127.0.0.1:9222/json/list > "$OUT/b1.json"; home; sleep 3; icon; sleep 6; shot B-resume
echo "resume: $(top) | $(urls)"; if onchrome; then report B PASS; else report B "FAIL $(top)"; FAIL=1; fi

echo "== C. 뒤로가기로 나갔다가 다시 열기"
for d in 0 0.3 1 3 0 0.3 1 3; do
  reset; icon; sleep 9; back; sleep 0.4; onchrome && back; sleep "$d"; icon; sleep 11
  if onchrome; then report "C($d)" PASS; else report "C($d)" "FAIL $(top)"; shot "C-$d-$RANDOM"; FAIL=1; fi
done

echo "== D. 로딩 중에 나갔다가 다시 열기"
for d in 0.1 0.3 0.6 1 1.5 0.1 0.3 0.6 1 1.5; do
  reset; icon; sleep "$d"; home; sleep 3; icon; sleep 12
  if onchrome; then report "D($d)" PASS; else report "D($d)" "FAIL $(top)"; shot "D-$d-$RANDOM"; FAIL=1; fi
done
adb logcat -d | grep -E 'NutieLauncher|TWALauncher|TwaLauncher|AndroidRuntime.*(nutie|FATAL)' | tail -40
[ $FAIL = 0 ] && echo "ALL PASS" || echo "SOME FAILED"
exit $FAIL
