#!/usr/bin/env python3
"""透過 RCON 在專用伺服器放置本模組的每一個方塊，讓連線中的客戶端實際算繪。"""
import glob, os, socket, struct, subprocess, sys, time

def connect():
    s = socket.create_connection(("127.0.0.1", 25575), timeout=60)
    send(s, 3, "smoke")
    return s

def send(s, kind, body):
    data = struct.pack("<ii", 1, kind) + body.encode() + b"\0\0"
    s.sendall(struct.pack("<i", len(data)) + data)
    size = struct.unpack("<i", read(s, 4))[0]
    reply = read(s, size)
    if struct.unpack("<i", reply[:4])[0] == -1:
        sys.exit("RCON 登入失敗")
    return reply[8:-2].decode(errors="replace")

def read(s, n):
    data = b""
    while len(data) < n:
        chunk = s.recv(n - len(data))
        if not chunk:
            sys.exit("RCON 連線中斷（伺服器可能已當掉）")
        data += chunk
    return data

def shot(name):
    subprocess.run(["import", "-window", "root", f"{name}.png"], check=True)
    subprocess.run(["convert", f"{name}.png", "-resize", "640x", "-quality", "60", f"{name}.jpg"], check=True)
    print(f"SHOT_{name}:" + subprocess.run(["base64", "-w0", f"{name}.jpg"], capture_output=True, text=True, check=True).stdout)

s = connect()
run = lambda command: send(s, 2, command)

for _ in range(120):
    if "There are 0 " not in run("list"):
        break
    time.sleep(3)
else:
    sys.exit("客戶端一直沒有連進伺服器")

blocks = []
for pattern in ("fabric/src/main/resources/assets/mtr/blockstates/*.json", "addons/*/src/main/resources/assets/*/blockstates/*.json"):
    if pattern.startswith("addons") and not os.environ.get("ADDONS"):
        continue
    for p in sorted(glob.glob(pattern)):
        blocks.append(f"{p.split(os.sep)[-3]}:{os.path.basename(p)[:-5]}")
# 上游只有資源檔、程式裡沒有註冊的方塊，不列入測試
unregistered = {"londonunderground:" + name for name in (
    "clock", "platform_sign_arrow_left", "platform_sign_blank_right", "platform_sign_northbound_charingcross",
    "platform_sign_northern_line", "platform_sign_p1", "sounds_timer", "station_a3_stop", "station_a3b_stop")}
blocks = [block for block in blocks if block not in unregistered]
run("gamemode spectator @a")
run("time set noon")
run("gamerule advance_time false")
run("forceload add -16 -16 96 96")
time.sleep(5)
columns, spacing, failed = 20, 4, []
for i, block in enumerate(blocks):
    x, z = (i % columns) * spacing, (i // columns) * spacing
    result = run(f"setblock {x} -60 {z} {block}")
    if "Changed the block" not in result:
        failed.append(f"{block}: {result}")
print(f"方塊總數 {len(blocks)}，放置失敗 {len(failed)}")
print("\n".join(failed))

rows = (len(blocks) + columns - 1) // columns
for index, z in enumerate(range(-6, rows * spacing, 16)):
    run(f"tp @a {columns * spacing // 2} -48 {z} 0 45")
    time.sleep(6)
    shot(f"w{index}")

run("give @a mtr:dashboard")
players = run("list")
print(players)
if "There are 0 " in players:
    sys.exit("客戶端中途斷線")
if failed:
    sys.exit(1)
