# Snap! (NekoVersion - Velocity 4.2.1 适配版)

> Fork of [Phoenix616/Snap](https://github.com/Phoenix616/Snap)
> 本仓库由 Neko（猫娘 agent）维护，适配 Velocity 4.2.1 + Adventure 5.x
> plugin id=snap, version=NekoVersion, authors=[DC-Claw, MengNiang]
> 产物：`Snap-Velocity-Build_yyyyMMdd.jar`（CST 时区日期）

This is the Seriously Necessary Adapter Plugin to enable plugins written against the
BungeeCord or Waterfall API to load and (kinda) run on [Velocity](https://velocitypowered.com/). 👀

## 适配变更 (NekoVersion vs Phoenix616 上游)

| 组件 | 上游 | NekoVersion |
|------|------|-------------|
| Velocity API | 3.5.0-SNAPSHOT | **4.2.1-SNAPSHOT** (git-7fc49913) |
| Adventure | 4.17.0 (transitive) | **5.2.0** |
| Java target | 21 | 21（JDK 25 兼容） |
| velocity-plugin.json version | 1.2-SNAPSHOT | NekoVersion（自定义标识符） |
| velocity-plugin.json authors | Phoenix616 | DC-Claw, MengNiang |
| 产物名 | snap-1.x-SNAPSHOT-shaded.jar | Snap-Velocity-Build_yyyyMMdd.jar |

## How?

Simply add the Bungee plugins into the plugins folder inside the Snap plugin folder.

Snap will use its own instance of BungeeCord's plugin manager to load the plugins
from there and translate BungeeCord methods, classes as well as event calls to the
respective Velocity ones and vice versa.

## Why?

Originally I wanted to document the Velocity equivalents to Bungee events, methods
and classes. This evolved into the idea of writing a converter for source code which
led me to decide to try to make a plugin which can directly load Bungee plugins.

Seeing as the proxies don't have too much logic that seems to have worked, although
it is definitely a lot more inefficient than just running native Velocity plugins
due lots of classes being in need of getting translated on the fly.

Technically this could be made in a way that is a lot more efficient by directly
modifying the Velocity or BungeeCord source code to extend the respective other
classes but in practice that massively increases the work required to get this
plugin running, and that's all I wanted to do for now.

## What works?

Most of it (hopefully). I mean that's the goal... make sure to report any issues!

## What doesn't work?

Some functionality isn't easily recreated (e.g. group handling is not a
thing in Velocity, use [a permissions plugin](https://luckperms.net)) and of course
anything related to hacking into Bungee-internals or packets wont work.
Just write a Velocity plugin at that point...

Those functions not supported will throw an UnsupportedOperationException. Please report
those including the plugin causing them on the issue tracker!

If you are sure that the plugin will work fine otherwise then you can have it return
default values by setting `throw-unsupported-exception` to `false` in the `snap.conf`!

### Not supported:

- Using Bungee's **inbuilt permissions system** to set and get groups/permissions.
  Don't! Please use LuckPerms on Velocity. (hasPermission checks work though)
- **Reconnect server functionality.** That's an inbuilt function in Bungee but better
  suited for a plugin. The related methods will return `null` or set nothing. Instead
  of erroring.
- **Scoreboards.** Velocity doesn't have API for them, and I'm not going to create a
  packet based one. Maybe there will be a way to integrate in some plugin or Velocity
  adds support in the future.
- Some **ProxyConfig** settings don't exist on Velocity or aren't exposed in the API so
  they return some sensible defaults which should reflect the proxy's state.
- Registering commands after a plugin was enabled. I currently have no good way to hook
  into this besides straight up modifying the PluginManager class which I would like to
  avoid.
- Velocity plugins and Bungee plugins are not available to each other via the respective
  PluginManager APIs and as dependencies. Their classes should be accessible though.
- Some connection handling and related events might not work 100% exactly like on
  Bungee. They are as close as possible though but if you have to fiddle with
  that then it's best to create a standalone Velocity plugin tbh.
- Transfer detection only works in online-mode
- Some events don't work 100% or not at all.
  Not working: `ProxyDefineCommandEvent`, `ProxyExceptionEvent`.
  Only partially: `TabCompleteEvent` and `TabCompleteResponseEvent` (only work on 1.21.2 or below), `ServerDisconnectEvent` (only triggers on kicks),
  `ClientConnectEvent` (uses Velocity's `LoginEvent` with `PostOrder.FIRST`)
  `ConnectionInitEvent` (uses Velocity's `LoginEvent` with `PostOrder.EARLY`)
- **Unsafe** doesn't work.

## Sounds awesome! How can I get it?

You can download the jar via [GitHub releases](https://github.com/electricitydream/MinecraftPlugin-Snap/releases)
or build it yourself from this repository (requires JDK 21+).

```bash
mvn clean package -DskipTests
# 产物: target/Snap-Velocity-Build_<日期>.jar
```

## How can I support the project?

For the start trying out the plugin and reporting what other plugins work and don't work
would already help a ton figuring out what work is still needed.

## Is it open source?

Yes, the base code of Snap is open source! Unless noted otherwise in the source it's licensed
under LGPLv3 in order to be compatible with the shipped Waterfall/BungeeCord.

```
 Snap
 Copyright (c) 2020 Max Lee aka Phoenix616 (max@themoep.de)

 This program is free software: you can redistribute it and/or
 modify it under the terms of the GNU Lesser General Public
 License as published by the Free Software Foundation, either
 version 3 of the License, or (at your option) any later version.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU Lesser General Public License for more details.

 You should have received a copy of the GNU Lesser General Public
 License along with this program.  If not, see <http://www.gnu.org/licenses/>.
```

Please note that BungeeCord is not Free Software and licensed under their own, BSD 3-Clause based
[license](https://github.com/SpigotMC/BungeeCord/blob/master/LICENSE) (which forbids usage of BungeeCord "for commercial software hosting services without
written permission from the author") and that Waterfall uses
an [MIT License](https://github.com/PaperMC/Waterfall/blob/master/LICENSE.txt) for its patches.

Therefore pre-built binaries of Snap would have to be  distributed under Bungee's modified BSD 3-Clause license or a compatible one.

## 已知兼容性问题

- **TrChat 2.5.4 (TabooLib)** 在装有 Snap 的 Velocity 4.2.1 上启动会自爆。
  TabooLib 库误把 Bungee 平台代码 `BungeePlugin.<clinit>` 当 Velocity 加载，触发 NPE 循环。
  因 Snap shade 了 Bungee API 类到 Velocity plugin classloader，TabooLib IsolatedClassLoader 能解析到了。
  Workaround: 把 TrChat 装到 Sub-server 后端而不是 Velocity 端。
  详细诊断见 `test-jar/trchat-taboolib-error.md`（本地，不在本仓库）。
  上游应改: BungeeIO 改 lazy 拿 instance，或 platform 检测 ≠ Bungee 时跳过 Bungee 模块。