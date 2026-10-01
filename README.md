# Snap (NekoVersion - Velocity 最新适配版)

> Fork of [Phoenix616/Snap](https://github.com/Phoenix616/Snap)

## 适配变更 (NekoVersion vs Phoenix616 上游)

| 组件 | 上游 | NekoVersion |
|------|------|-------------|
| Velocity API | 3.5.0-SNAPSHOT | **4.2.1-SNAPSHOT** (git-7fc49913) |
| Adventure | 4.17.0 (transitive) | **5.2.0** |
| Java target | 21 | 21（JDK 25 兼容） |
| velocity-plugin.json version | 1.2-SNAPSHOT | NekoVersion（自定义标识符） |
| velocity-plugin.json authors | Phoenix616 | DC-Claw, MengNiang |
| 产物名 | snap-1.x-SNAPSHOT-shaded.jar | Snap-Velocity-Build_yyyyMMdd.jar |

## 已知兼容性问题

- **TrChat 2.5.4 (TabooLib)** 在装有 Snap 的 Velocity 4.2.1 上启动会自爆。
  TabooLib 库误把 Bungee 平台代码 `BungeePlugin.<clinit>` 当 Velocity 加载，触发 NPE 循环。
  因 Snap shade 了 Bungee API 类到 Velocity plugin classloader，TabooLib IsolatedClassLoader 能解析到了。
  Workaround: 把 TrChat 装到 Sub-server 后端而不是 Velocity 端。
  详细诊断见 `test-jar/trchat-taboolib-error.md`（本地，不在本仓库）。
  上游应改: BungeeIO 改 lazy 拿 instance，或 platform 检测 ≠ Bungee 时跳过 Bungee 模块。
