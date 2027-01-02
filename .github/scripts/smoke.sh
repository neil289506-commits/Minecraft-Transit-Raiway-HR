#!/usr/bin/env bash
set -euo pipefail

jar="build/release/MTR-fabric-4.0.5+26.2.jar"
run_log="build/production-client.log"
game_log="build/production-client/logs/latest.log"
screen="build/production-client.png"

test -f "$jar"
mkdir -p build/production-client
gradle_cmd="${GRADLE_CMD:-./gradlew}"
timeout --signal=TERM --kill-after=20s 900s "$gradle_cmd" :fabric:productionClient --no-daemon -PminecraftVersion=26.2 > "$run_log" 2>&1 &
game_pid=$!
cleanup() {
	if kill -0 "$game_pid" 2>/dev/null; then
		kill -TERM "$game_pid"
	fi
}
trap cleanup EXIT
initialized=false

for _ in $(seq 1 180); do
	if [[ -f "$game_log" ]] && grep -Fq "Registering Minecraft Transit Railway blocks" "$game_log"; then
		initialized=true
		break
	fi
	if ! kill -0 "$game_pid" 2>/dev/null; then
		break
	fi
	sleep 5
done

if [[ "$initialized" == true ]] && kill -0 "$game_pid" 2>/dev/null; then
	sleep 60
fi

import -window root "$screen"
printf 'SCREEN:'
base64 -w0 "$screen"
printf '\n'
cat "$run_log"
if [[ -f "$game_log" ]]; then
	cat "$game_log"
fi

game_alive=false
if [[ "$initialized" == true ]] && kill -0 "$game_pid" 2>/dev/null; then
	game_java_pid=$(jps -l | awk '$2 == "net.fabricmc.loader.impl.launch.knot.KnotClient" {print $1; exit}')
	if [[ -n "$game_java_pid" ]] && kill -0 "$game_java_pid" 2>/dev/null; then
		game_alive=true
	fi
fi

if [[ "$game_alive" != true ]] || grep -Eq 'NoClassDefFoundError|ClassNotFoundException|NoSuchMethodError|NoSuchFieldError|MixinApplyError|InvalidInjectionException|Game crashed|removing all selected resourcepacks|Missing textures in model mtr:|Missing model for' "$run_log" "$game_log"; then
	exit 1
fi
