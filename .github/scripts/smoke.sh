#!/usr/bin/env bash
# 冒煙測試：在虛擬螢幕啟動打包後的客戶端，輸出紀錄、執行緒堆疊與截圖
set -u

mkdir -p fabric/run
printf 'onboardAccessibility:false\nskipMultiplayerWarning:true\ntutorialStep:none\n' > fabric/run/options.txt

Xvfb :99 -screen 0 1280x720x24 >/dev/null 2>&1 &
export DISPLAY=:99 LIBGL_ALWAYS_SOFTWARE=1

./gradlew :fabric:productionClient --no-daemon > run.log 2>&1 &
gradle=$!

# 等到資源載入完成（或程式結束），再多等一段時間讓標題畫面出現
for _ in $(seq 1 90); do
	sleep 5
	kill -0 $gradle 2>/dev/null || break
	grep -qE 'Created: .*textures/atlas|Sound engine started' run.log && break
done
sleep 60

echo "=== 遊戲行程是否仍在執行"
kill -0 $gradle 2>/dev/null && alive=是 || alive=否
echo "$alive"

echo "=== 紀錄（開頭 700 行）"
head -700 run.log
echo "=== 紀錄（結尾 200 行）"
tail -200 run.log
echo "=== 錯誤與缺少的資源（去重）"
grep -E 'ERROR|FATAL|Exception|Caused by|[Mm]issing|Unable to|Failed to' run.log | sed -E 's/^\[[0-9:]+\] //' | sort | uniq -c | head -300

echo "=== 渲染執行緒堆疊"
for pid in $(jps -l | grep -vE 'Gradle|Jps' | cut -d' ' -f1); do
	jstack "$pid" 2>/dev/null | grep -A40 -E '^"(Render thread|main)"'
done

echo "=== 截圖"
import -window root screen.png && convert screen.png -resize 640x -quality 60 screen.jpg && echo "SCREEN:$(base64 -w0 screen.jpg)"

echo "=== jar 內容"
jar=$(ls build/release/*.jar | grep -v sources | head -1)
ls -la build/release
echo "類別 $(unzip -Z1 "$jar" | grep -c '\.class$')，貼圖 $(unzip -Z1 "$jar" | grep -c '^assets/mtr/textures/.*\.png$')，物品定義 $(unzip -Z1 "$jar" | grep -c '^assets/mtr/items/')，模型 $(unzip -Z1 "$jar" | grep -c '^assets/mtr/models/')"
unzip -Z1 "$jar" | grep -E '^META-INF/jars|fabric.mod.json|mixins|accesswidener'
echo "--- 套件分布"
unzip -Z1 "$jar" | grep '\.class$' | cut -d/ -f1-3 | sort | uniq -c | sort -rn | head -25
# 成品不得包含 Minecraft 本體
bundled=$(unzip -Z1 "$jar" | grep -cE '^(net/minecraft|com/mojang|net/fabricmc)/')
echo "內含 Minecraft／Fabric 類別：$bundled"
pkill -f Xvfb; kill $gradle 2>/dev/null

if [ "$bundled" != 0 ] || [ "$alive" != 是 ] || grep -qE 'NoClassDefFoundError|removing all selected resourcepacks|Game crashed|Missing textures in model mtr:|MixinApplyError|InvalidInjectionException|NoSuchMethodError|NoSuchFieldError' run.log; then
	echo "冒煙測試失敗"
	exit 1
fi
