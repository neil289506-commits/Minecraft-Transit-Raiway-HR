# Minecraft 26.2 Fabric 移植說明

基底：MTR 4.0.5。授權：本分支整體以 GPL-3.0 發布（見 `LICENSE`），上游 MIT 聲明保留於 `LICENSE-UPSTREAM-MIT`。

## 取用的外部程式

| 來源 | commit | 取用範圍 |
|---|---|---|
| [OpenRongMC/Minecraft-Transit-Railway](https://github.com/OpenRongMC/Minecraft-Transit-Railway) | 20bcf49b34b6801acba3ac9b45649d0738667fd7 | `fabric/src`（不含 gametest）、`buildSrc`、`website`、`LICENSE` |
| [OpenRongMC/Minecraft-Mappings](https://github.com/OpenRongMC/Minecraft-Mappings) | 99a1b4611a479c0204bedba5d1db42ca49ad2579 | `platform/src` → `mapping/src` 與 `org/mtr/mixin` |

## 與原版 4.0.5 的差異

- OpenRongMC 版本加入了原版沒有的功能（實體軌道、伺服器端車輛實體、列車模型庫畫面等），目前一併保留。
- `mtr.mixins.json` 移除 `LiftFloorDistancesMixin`、`OpenTransportCollisionMixin`：它們的原始碼沒有公開。
- 未取用只用於除錯的 `PerspectiveProjectionMatrixBufferMixin`、`LevelRendererRenderMatricesMixin`（上游移植版的 MTR 建置也排除它們），以及平台層中上游建置排除的 `ShaderManager`、`BatchManager`。
- Jade、WTHIT 整合尚未移植。
- 只建置 Fabric 26.2；舊版本與 Forge 在本分支不建置。
- 移植版之上另改：映射層改回 26.2 的 API 與 GLFW 輸入（`LegacyInput` 為原值轉換，相關測試一併改寫），移除 26.2 不存在的 `setUv3`。

## 已驗證與未驗證

CI 驗證：建置、單元測試、打包 jar 啟動到主畫面、專用伺服器加客戶端放置 194 個方塊（無放置失敗與例外）。

未驗證：鋪軌道、建月台車廠路線、列車行駛、電梯、各設定畫面、實際操作手感。

## 附加模組：Joban Client Mod（`addons/jcm/`）

- 來源：[OpenRongMC/Joban-Client-Mod](https://github.com/OpenRongMC/Joban-Client-Mod) `15b3427`（v2.0.0-port.1+26.3），上游為 DistrictOfJoban/Joban-Client-Mod。
- 授權：GPL-3.0（`addons/jcm/LICENSE`），原上游 MIT 聲明保留於 `addons/jcm/LICENSE-UPSTREAM-MIT`。
- 對本 repo 的 26.2 MTR 編譯，成品為 `build/release/jcm-fabric-2.0.0+26.2.jar`，需與 MTR 一起放進 mods。
- 相對來源的改動：模組 ID 由 `rongmc_jsblock` 改回 `jsblock`，相依的 `rongmc_mtr` 改為 `mtr`；Java 25；`ConfirmLinkScreen` 改傳字串網址；建置設定重寫。

已驗證（GitHub Actions）：編譯、MTR＋JCM 專用伺服器與客戶端進世界、放置兩個模組的全部方塊（267 個，失敗 0）、內建 PIDS 腳本載入。

尚未驗證：各方塊的設定畫面、PIDS 實際到站顯示、車輛腳本、票務（`MixinTicketSystem` 只比對過方法簽名，沒有實際執行）。

## 附加模組：London Underground Addon / The Tube（`addons/tube/`）

- 來源：[OpenRongMC/London-Underground](https://github.com/OpenRongMC/London-Underground) `f1bcd45`。
- 授權：GPL-3.0（`addons/tube/LICENSE`），原上游 MIT 聲明保留於 `addons/tube/LICENSE-UPSTREAM-MIT`。
- 成品：`build/release/londonunderground-fabric-2.2.4+26.2.jar`。
- 改動：模組 ID 改為 `londonunderground`，相依改為 `mtr`，Java 25，建置設定重寫；Java 原始碼未改。

已驗證（GitHub Actions）：編譯、MTR＋JCM＋The Tube 進世界放置全部方塊（400 個，失敗 0）。
另有 9 個只有資源檔、來源就沒有註冊的方塊名稱，不列入測試（清單見 `.github/scripts/world.py`）。
尚未驗證：告示牌與 PIDS 的顯示內容、隧道號誌、音效方塊、指令。

## 附加模組：MTR Station Decoration Addon / MSD（`addons/msd/`）

- 來源：[OpenRongMC/MSD](https://github.com/OpenRongMC/MSD) `837dbb0`，上游為 AIDA64S/MTR-Station-Decoration-Addon。
- 授權：GPL-3.0（`addons/msd/LICENSE`），原上游 MIT 聲明保留於 `addons/msd/LICENSE-UPSTREAM-MIT`。
- 成品：`build/release/msd-fabric-1.4.4+26.2.jar`。
- 改動：`fabric.mod.json` 由樣板改寫（相依改為 `fabric-api`、Java 25）；mixin 相容性 JAVA_25；
  `occlusionculling` 的 import 改用 MTR 成品內重新打包的套件名稱。

已驗證（GitHub Actions）：編譯、MTR＋JCM＋The Tube＋MSD 進世界放置全部方塊（496 個，失敗 0）。
尚未驗證：架空線（接觸網）的架設與算繪、各物品工具與設定畫面。
