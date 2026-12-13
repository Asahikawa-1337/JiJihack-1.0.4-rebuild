# 修改记录

## 目标与约束

把用户提供的 CFR 反编译包恢复为可编译 Fabric 工程。保留 Minecraft 1.21.11、模组 ID、原有模块注册、资源和第三方内嵌依赖，不采用删模块、空实现、排除源码或将旧 class 混入输出的方式绕过编译。

## 工程恢复

- 补齐 `settings.gradle`、`build.gradle`、`gradle.properties`、Gradle 9.4.1 Wrapper。
- 建立 `src/main/java` / `src/main/resources` 标准布局。
- 固定 Java release 21、Minecraft 1.21.11、Loom 1.14.10、Fabric Loader 0.18.4、Fabric API 0.141.6+1.21.11。
- 使用附件内的 9 个内嵌 JAR 作为编译依赖，不新增不必要的 JitPack / 不明预编译核心。
- 将官方→intermediary 映射扩展为官方→intermediary→identity named，避免全项目改名。工程 Access Widener namespace 改为 named；发行产物由 Loom remap 回 intermediary。
- 归档输出取消原文件时间戳，并使用固定文件顺序。

## 反编译代码修复类别

### 类型与泛型

- 修复 `SettingFactory`、`Setting`、`ModuleCommand`、GUI 设置按钮的错误泛型推断和不正确 `String` / `Boolean` 固定化。
- 修复 Brigadier 命令来源类型、泛型数组、Number / Enum 参数和带匿名子类的枚举解析。
- 修复对象集合和 Iterator 的错误元素类型、CrystalData 混合列表、Comparator 的元素推断。
- 删除导致方法类型错误的 CFR `(Object)` 实参转换；Mixin 目标转换反而补上必要 `(Object)this` 桥接。
- 修复 GPU texture/device 共享错误局部变量、网络包多类型错误共用同一局部变量。

### 控制流与初始化

- 恢复三元表达式和 switch 结果的实际赋值目标，覆盖自动矛移动目标、offhand、sprint、pearl clip、teleport、ESP、放置判断等位置。
- 修复音乐界面坐标/状态、歌曲元数据和 TPS 统计中的先读后赋值。
- 修复 lambda 捕获的可变循环变量、匿名类外层 `this` 引用、与 javac 合成方法撞名的 CFR `lambda$...` 方法。
- 把两个 `extends Record` / `ObjectMethods.bootstrap` 残留恢复为标准 Java record，让 javac 正确生成 equals/hashCode/toString。
- 把损坏的 LambdaMetafactory / SwitchBootstraps 伪 Java 表达式恢复为等价 Java lambda / instanceof 分支。

### 资源管理

恢复被 CFR 拆散的 try-with-resources 及其异常捕获范围：shader 读取、语言资源、kit 列表/加载、专辑封面下载、XCarry kit 读取。保持成功返回值、失败回退和数据结构，不新增空方法。

## 两处损坏方法的恢复依据

公开参考地址：

- https://raw.githubusercontent.com/HoPRC/LaLaHack-OpenSource/main/src/main/java/me/alpha432/oyvey/util/render/sky/IrisSkyRenderer.java
- https://raw.githubusercontent.com/HoPRC/LaLaHack-OpenSource/main/src/main/java/me/alpha432/oyvey/util/music/MusicPlayerService.java

参考快照位于 `docs/reference/`，以 `.txt` 保存，不会被当成工程源码编译。

1. `IrisSkyRenderer.renderCube`：原附件只剩 `throw new IllegalStateException("Decompilation failed")`。恢复公开实现对应方法并映射回附件使用的 intermediary API，保留原类其他方法。
2. `MusicPlayerService` 播放 worker：原附件有 GOTO 伪语法和缺失变量。依据公开实现恢复线程 worker，保留附件原类其他方法、队列与会话机制。

参考版本不是已验证的原始二进制逐字还原。没有原始 JAR，不能声称这两处方法与原二进制逐指令或全部运行效果一致。

## 变更规模与原包保留

- 原包 **452 个主 Java 文件路径全部保留**，没有新增或删除主源码类文件。
- **93 个主 Java 文件**有编译修复，其余主源码保持原文件内容。
- 原包 **169 个资源文件路径全部保留**；唯一工程输入资源变动是 Access Widener namespace。其余资源与原包逐文件 SHA-256 一致。
- 9 个内嵌依赖、`TsfImeFix.dll`、字体、着色器、图片与声音全部保留。
- `AutoSpearPlus` / `ElytraFlyPlus` 及其注册保留。
- `docs/source-fixes.patch` 为相对原 CFR Java 文件的统一差异；`docs/source-inventory.json` / `docs/resource-inventory.json` 提供逐文件哈希。

## 自动测试与交付

新增 `RebuildSelfTest` 和 `VerifyBytecode` 两个测试类，接入 Gradle `check`；新增 `tools/verify_artifact.py` 做离线结构验收。测试与工具类不会进入客户端发行 JAR。

## 未完成的运行验证

没有做 Minecraft GUI/进世界/联机功能回归、Native DLL 审计或 Windows 真机测试；没有原始 JAR 做运行行为对照。此交付目标是**真实可编译工程 + 构建产物 + 本地验收证据**，不是“所有模块运行无 bug”的承诺。