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
