# 验收记录

## 交付目标

恢复可编译工程并真实构建客户端 JAR。**不把“可编译/字节码通过”说成“已进游戏验证所有功能”。**

原始附件：`JiJihack-1.0.4源码.7z`

- 大小：54,581,177 bytes
- MD5：`2a470b9c836fc85f2303d3de67ca9a20`
- SHA-256：`dc607ed3af16cc43a823be13a6548b248c996effd23db1aef5b7add2df3b57a5`
- 原始包未修改。

## 构建环境

- Ubuntu / ARM64，OpenJDK 21.0.13.0.3
- Gradle Wrapper 9.4.1 / Fabric Loom 1.14.10
- Minecraft 1.21.11 / Fabric Loader 0.18.4 / Fabric API 0.141.6+1.21.11
- `options.release = 21`，所有主 class 版本均为 major 65，非 preview。

## 实测结果

| 检查项 | 结果 | 证据 |
|---|---|---|
| 全量主源码编译 | PASS，452 个 Java 文件，0 编译错误 | clean build 日志 |
| 完整 Gradle 构建 | **BUILD SUCCESSFUL**，非仅拼装已有 class | `logs/build-final-clean.log` |
| 发行 JAR remap | PASS，namespace = intermediary | MANIFEST / Access Widener 头 |
| JVM 字节码验证 | **792/792 OK，FAIL=0**，`-Xverify:all` | `logs/bytecode-verify.log` |
| 本地确定性自测 | **18/18 PASS** | clean build 日志 |
| 自测重复运行 | 连续 3 次 18/18 PASS | `logs/selftest-repeat-1.log` ～ `3.log` |
| 结构/资源独立验收 | **208 项 PASS** | `logs/artifact-verify.log` |
| 主源码保留 | 452/452 路径保留，无删除，无新增主源码文件 | `source-inventory.json` |
| 资源保留 | 169/169 路径保留；除工程 Access Widener 头外内容与附件一致 | `resource-inventory.json` |
| 内嵌依赖 | 原 9 个依赖全部保留，SHA/CRC 检查通过 | artifact 验收日志 |
| Plus 模块与注册 | AutoSpearPlus / ElytraFlyPlus 保留 | artifact 验收日志 |
| 声明的 Mixins / 入口 | 全部对应类均进入发行 JAR | artifact 验收日志 |
| Native 与游戏行为 | **未验证** | 无 Minecraft GUI / Windows 真机环境 |
| 与原始 JAR 功能等价 | **未验证** | 未提供原始 JAR，无法二进制或动态对照 |

clean build 实际命令：

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-arm64 ./gradlew --no-daemon --offline --console=plain clean dumpCompileClasspath build
```

结果：`BUILD SUCCESSFUL in 1m 46s`，14 项任务中 12 项执行、2 项 up-to-date；主源码 `compileJava` 本次实际重新执行。

这里使用 `--offline` 是本机已有基础依赖缓存。用户首次构建使用 README 的不带 `--offline` 命令。

## 发行 JAR

`JiJihack-1.0.4-rebuild.jar`

- 大小：**63,129,814 bytes**
- MD5：`2f4659b81099f7f6487852d788da8589`
- SHA-256：`f0ce5339949c851891e09aa07b9742b45dcc8de46bdac2d092ae1255d0e3299e`

工程 ZIP 的校验码见同目录外部 `checksums.txt`，以避免在 ZIP 内嵌自身哈希的循环。

## 可复现步骤

1. 解压完整工程，安装 JDK 21。
2. Windows 执行 `.\gradlew.bat clean build`；Linux/macOS 执行 `bash ./gradlew clean build`。
3. 确认构建输出 `BUILD SUCCESSFUL`，日志含 `SELFTEST CHECKS=18 PASS` 与 `BYTECODE TOTAL=792 OK=792 FAIL=0`。
4. 有 Python 3 时运行 `python3 tools/verify_artifact.py`，确认 `CHECKS 208 PASS`。
5. JAR 需要另行游戏测试：单独的 Minecraft 1.21.11 + Fabric Loader >=0.18.4 + 对应 Fabric API；不要安装 `-sources.jar`。
6. 先测试启动、GUI、单人世界，再在自有/获准环境逐项测试模块；如崩溃保留 `latest.log` 和 crash report。

## 解释边界

- L1 构建和 JVM 加载检查：通过。
- 针对修复过的纯 Java 逻辑与附件内真实着色器资源的局部测试：通过，且 3 次结果一致。
- 原二进制逐方法行为等价、Minecraft 运行效果、Iris 光影、Native 兼容与所有模块实战回归：没有证据，不声称通过。
- 原 Windows x64 依赖、明文音乐登录 Cookie 和联网功能保留；本次不是后门排查/跨平台移植任务。