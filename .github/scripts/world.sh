#!/usr/bin/env bash
# 進世界測試：打包後的 jar 同時跑專用伺服器與客戶端
set -u
# ADDONS=1 時連同附加模組一起測
A=${ADDONS:+-PwithAddons}
mkdir -p fabric/run-server fabric/run
echo 'eula=true' > fabric/run-server/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\ngamemode=creative\nenable-rcon=true\nrcon.password=smoke\nspawn-protection=0\nspawn-monsters=false\n' > fabric/run-server/server.properties
printf 'onboardAccessibility:false\nskipMultiplayerWarning:true\ntutorialStep:none\npauseOnLostFocus:false\n' > fabric/run/options.txt

Xvfb :99 -screen 0 1280x720x24 >/dev/null 2>&1 &
export DISPLAY=:99 LIBGL_ALWAYS_SOFTWARE=1

./gradlew :fabric:productionServer $A --no-daemon > server.log 2>&1 &
server=$!
for _ in $(seq 1 90); do
	sleep 5
	kill -0 $server 2>/dev/null || break
	grep -q 'RCON running' server.log && break
done
./gradlew :fabric:productionClient $A --no-daemon -PquickPlay=localhost:25565 > client.log 2>&1 &
client=$!

python3 .github/scripts/world.py
result=$?
sleep 10

for file in server.log client.log; do
	echo "=== $file 錯誤（去重）"
	grep -E 'ERROR|FATAL|Exception|Caused by|at org\.mtr|[Mm]issing|Failed to' $file | sed -E 's/^\[[0-9:]+\] //' | grep -vE 'realms|Realms|flite|narrator|Narrator|OpenAL|SoundSystem|authlib|SignedJWT|user properties|cursor shape' | sort | uniq -c | head -150
	echo "=== $file 結尾"
	tail -40 $file
done
if grep -qE 'NoClassDefFoundError|NoSuchMethodError|NoSuchFieldError|AbstractMethodError|MixinApplyError|InvalidInjectionException|Game crashed|Missing textures in model mtr:|Reported exception|Exception in server tick|Failed to handle packet' server.log client.log; then
	result=1
fi
kill $server $client 2>/dev/null
pkill -f Xvfb
exit $result
