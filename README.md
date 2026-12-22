# Snap (NekoVersion - Velocity 最新适配版)

> Fork of [Phoenix616/Snap](https://github.com/Phoenix616/Snap)

## 适配变更 (NekoVersion vs Phoenix616 上游)

| 组件 | 上游 | NekoVersion |
|------|------|-------------|
| Velocity API | 3.5.0-SNAPSHOT | **4.2.1-SNAPSHOT** (git-7fc49913) |
| Adventure | 4.17.0 (transitive) | **5.2.0** |
| Java target | 21 | 21（JDK 25 兼容） |
| Velocity-Plugin version | 1.2-SNAPSHOT | NekoVersion |
| Velocity-Plugin authors | Phoenix616 | DC-Claw, MengNiang |
| 产物名 | snap-1.x-SNAPSHOT-shaded.jar | Snap-Velocity-Build_yyyyMMdd.jar |

## 已知兼容性问题

- **TrChat 2.5.4 (TabooLib)** 在装有 Snap 的 Velocity 4.2.1 上启动会自爆