# JiJihack 1.0.4 · Rebuild

[![build](https://github.com/Asahikawa-1337/JiJihack-1.0.4-rebuild/actions/workflows/build.yml/badge.svg)](https://github.com/Asahikawa-1337/JiJihack-1.0.4-rebuild/actions/workflows/build.yml)

把一份 **CFR 反编译**出来的 Minecraft 1.21.11 Fabric 客户端，修回成能 `gradlew build` 的完整工程。

> **English**: A decompiled Minecraft 1.21.11 Fabric client (JiJihack / LaLaHack) restored into a buildable Gradle project. Verified: `BUILD SUCCESSFUL`, 792/792 classes pass `-Xverify:all`, 18/18 self-tests, 208/208 artifact checks. **Not verified**: in-game runtime behavior.

| 项目 | 值 |
|---|---|
| Minecraft | 1.21.11 |
| Fabric Loader | ≥ 0.18.4 |
| Fabric API | 0.141.6+1.21.11 |
| Java | 21（`--release 21`，major 65，非 preview） |
| Gradle | 9.4.1（wrapper） |
| Fabric Loom | 1.14.10 |
| 主源码 | 452 个 `.java`，64,567 行 |
| 发行 JAR | `JiJihack-1.0.4-rebuild.jar`，63,129,814 B |

---

## ⚠️ 先读这段：这不是原作者的源码仓库

这是**反编译产物 + 手术修复**，不是原始工程。三件事必须知道：

**1. 452 个主源码文件全部是 CFR 0.152 反编译输出**

每个文件开头都是：

```java
/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  ...
 */
```

原始输入是 `JiJihack-1.0.4源码.7z`，54,581,177 字节，SHA-256 `dc607ed3af16cc43a823be13a6548b248c996effd23db1aef5b7add2df3b57a5`。

**2. 其中 93 个文件被改过**

改动都是编译必需的修复：泛型推断、Brigadier 参数类型、三元/`switch` 赋值目标丢失、lambda 捕获可变循环变量、`extends Record` + `ObjectMethods.bootstrap` 残留、被拆散的 try-with-resources、CFR 的 `lambda$...` 与 javac 合成方法撞名。

逐行差异在 `docs/source-fixes.patch`（134,824 B），逐文件哈希在 `docs/source-inventory.json`。

**3. 有 2 个方法是"外借重建"的**

CFR 在这两处彻底失败，原附件里只剩 `throw new IllegalStateException("Decompilation failed")`。工程从上游公开仓库取实现补回：

- `IrisSkyRenderer.renderCube`
- `MusicPlayerService` 播放 worker（原附件有 GOTO 伪语法和缺失变量）

参考快照存在 `docs/reference/*.java.txt`（`.txt` 后缀，不会被当源码编译）。

**结论：能编译，不等于等于原二进制。逐方法行为等价性没有证据。**

上游项目：<https://github.com/HoPRC/LaLaHack-OpenSource> · MIT

---

## 快速开始

**只需要能用的 JAR？** 去 [Releases](../../releases) 下载，不要下载 `-sources.jar`。

**想自己编译：**

```bash
# 前置：JDK 21
git clone <this-repo>
cd JiJihack-1.0.4-rebuild

# Windows
.\gradlew.bat clean build

# Linux / macOS
bash ./gradlew clean build
```

成功的标志：

```
SELFTEST CHECKS=18 PASS
BYTECODE TOTAL=792 OK=792 FAIL=0
BUILD SUCCESSFUL
```

产物在 `build/libs/JiJihack-1.0.4-rebuild.jar`。

> `gradle.properties` 里设了 `org.gradle.java.installations.auto-download=false`，不会自动下载 JDK，请确保 `JAVA_HOME` 指向 JDK 21。

**跑结构验收**（可选，需 Python 3）：

```bash
python tools/verify_artifact.py
# 期望：CHECKS 208 PASS
```

---

## 关键工程手法：identity named mappings

这是整个工程能成立的核心。

CFR 反编译 Minecraft mod 出来用的是 **intermediary** 名（`field_1724`、`method_1551`），而 Loom 默认给 **yarn/named**（`player`、`tick`）。名字对不上，几万个符号全报错；正常做法是全项目改名，工作量巨大且必然引入新错。

这里绕开了：

```gradle
// build.gradle
mappings files('mappings/intermediary-named.jar')
// Identity named namespace preserves the decompiled intermediary symbols.
```

`mappings/intermediary-named.jar` 里只有 `mappings/mappings.tiny`（5,055,032 B，tiny v2），表头：

```
tiny	2	0	official	intermediary	named
c	a	net/minecraft/class_7833	net/minecraft/class_7833
f	La;	a	field_40713	field_40713
m	(F)Lorg/joml/Quaternionf;	a	method_46349	method_46349
```

第 4、5 列**完全相同** —— 一份 `named → named` 恒等映射。于是 `field_40713` 在 named 空间里还叫 `field_40713`，源码一个字不用改就对得上。

配套两处：
- `lalahack.accesswidener` 表头改为 `accessWidener v2 named`
- 发行时 `remapJar` 把 named 再 remap 回 intermediary

---

## 验收状态

| 检查项 | 结果 | 证据 |
|---|---|---|
| 全量主源码编译 | PASS，452 文件，0 错误 | `docs/logs/build-final-clean.log` |
| 完整 Gradle 构建 | **BUILD SUCCESSFUL in 1m 46s** | 同上 |
| 发行 JAR remap | PASS，namespace = intermediary | MANIFEST / Access Widener 头 |
| JVM 字节码验证 `-Xverify:all` | **792/792 OK，FAIL=0** | `docs/logs/bytecode-verify.log` |
| 本地确定性自测 | **18/18 PASS**，连跑 3 次一致 | `docs/logs/selftest-repeat-{1,2,3}.log` |
| 结构 / 资源独立验收 | **208 项 PASS** | `docs/logs/artifact-verify.log` |
| 主源码路径保留 | 452/452，无删除无新增 | `docs/source-inventory.json` |
| 资源路径保留 | 169/169 | `docs/resource-inventory.json` |
| 内嵌依赖 | 原 9 个全部保留，SHA/CRC 通过 | `docs/logs/artifact-verify.log` |
| **游戏内运行** | **未验证** | 无 Minecraft GUI 环境 |
| **与原 JAR 功能等价** | **未验证** | 未提供原始 JAR |

18 项自测针对反编译最易坏的地方：Brigadier 的 `Double`/`Integer`/`Float`/`Long` 泛型解析、泛型贪婪参数返回 `Integer[]`、枚举匿名子类大小写不敏感解析、私有监听器 `LambdaMetafactory` 派发、LRC 歌词多标签排序与时间轴、4 个真实 shader 的采样 uniform 还原。

---

## 目录结构

```
├── build.gradle                    # Loom 1.14.10 / Java 21 / identity mappings
├── settings.gradle
├── gradle.properties               # 单 worker、禁 daemon、禁自动下 JDK
├── gradle/wrapper/                 # Gradle 9.4.1
├── mappings/
│   └── intermediary-named.jar      # identity named 映射（tiny v2）
├── src/main/java/                  # 452 个 CFR 反编译文件
│   ├── me/alpha432/oyvey/          # 主体：modules / manager / features / util
│   ├── bichi/bootstrap/            # 入口 OyVeyEntrypoint
│   ├── mixin/                      # Mixin
│   └── tech/, ducks/               # 辅助
├── src/main/resources/
│   ├── fabric.mod.json             # id=lalahack, license=MIT
│   ├── lalahack.accesswidener      # named namespace
│   ├── assets/lalahack/            # 字体、纹理、shader、音效
│   └── META-INF/jars/              # 9 个内嵌依赖
├── src/test/java/rebuild/          # RebuildSelfTest / VerifyBytecode（不进发行 JAR）
├── tools/verify_artifact.py        # 208 项离线结构验收
└── docs/                           # 验收记录、修复 patch、清单、日志、上游参考
```

---

## 内嵌依赖

`src/main/resources/META-INF/jars/` 下 9 个，全部为上游正品：

| JAR | 大小 | 真实身份 |
|---|---|---|
| `catformat-core-2.1.0.jar` | 34 KB | `dev.cattyn.catformat.*` 文本格式化 |
| `catformat-fabric-2.1.0.jar` | 51 KB | 同上 fabric 适配 |
| `core-3.5.2.jar` | 614 KB | **`com.google.zxing.*`** — 二维码扫码登录用的 ZXing（名字唬人） |
| `jlayer-1.0.1.4.jar` | 141 KB | `javazoom.jl.*` MP3 解码 |
| `jna-5.17.0.jar` | 2.0 MB | `com.sun.jna.*` |
| `jna-platform-5.17.0.jar` | 1.4 MB | `com.sun.jna.platform.*` |
| `skija-shared-0.116.5.jar` | 332 KB | `io.github.humbleui.skija.*` |
| `skija-windows-x64-0.116.5.jar` | 9.3 MB | 内含 `skija.dll`（10.5 MB） |
| `types-0.2.0.jar` | 16 KB | `io.github.humbleui.types.*` |

> `skija-windows-x64` 意味着**渲染依赖 Windows x64**。Linux/macOS 上能编译，但不代表能运行。

---

## 已知限制

1. **从未进过游戏。** 编译、字节码、结构三层都过了，但没有一个人真正启动它进世界。KillAura、AntiCheat 绕过、加密坐标广播、TSF 输入法、Skija 渲染、网易云播放，全部零运行验证。
2. **93 个文件被改。** 改动是编译修复，但反编译修复天然可能改变语义。`docs/source-fixes.patch` 可逐行审计。
3. **2 个方法外借重建。** 见上文，行为等价性无证据。
4. **Native 层只做了静态审计**（`TsfImeFix.dll` 导入/导出/符号表），未做完整反汇编。
5. **网易云登录 Cookie 明文落盘**（`NeteaseLoginManager.java:106-118`，含 `MUSIC_U` / `__csrf`）。别把配置文件夹发给别人。
6. **`PunctuationModule` 是一条加密外发通道**（聊天框里 Base64 + XOR 广播坐标，默认密钥硬编码 `IDKWTFTHIS`）。设计如此，非恶意，但同版本客户端都能解密。

完整安全审计见 [`SECURITY-AUDIT.md`](SECURITY-AUDIT.md)。

---

## 致谢与许可

- 上游：**LaLaHack / JiJihack** by `Zongzi_AWA`, `LaLa` — <https://github.com/HoPRC/LaLaHack-OpenSource>
- 反编译：**CFR 0.152**
- 内嵌库：Cattyn (catformat)、ZXing、JLayer、JNA、Skija、humbleui

**MIT License**，原始版权声明 `Copyright (c) 2023 3arthqu4ke, alpha432, cattyn`，见 [`LICENSE`](LICENSE) 与 `src/main/resources/LICENSE_LaLaHack`。

本项目按"反编译研究与工程修复"目的发布，保留全部原始版权与许可声明。它不包含任何原作者未公开的私有代码，也不声称与原始二进制行为等价。
