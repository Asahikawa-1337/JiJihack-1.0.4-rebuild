# 安全审计报告

**结论：未发现后门、木马、C2、窃密、挖矿、自动更新。判定为干净。**

审计对象：本仓库 `src/main/java`（452 文件）、`src/main/resources`（169 文件）、`META-INF/jars`（9 个 JAR）、`TsfImeFix.dll`。

---

## 1. 进程执行

全工程仅 1 处：

```java
// me/alpha432/oyvey/features/commands/impl/ConfigCommand.java:47
Runtime.getRuntime().exec(new String[]{"explorer", path.toAbsolutePath().toString()});
```

设置界面"打开配置文件夹"按钮，良性。全工程无 `cmd` / `powershell` / `ProcessBuilder` / `/bin/sh` / `curl` / `wget`。

---

## 2. 网络端点（去重后完整清单）

| 目标 | 用途 |
|---|---|
| `api.mojang.com/users/profiles/minecraft/` | 正版皮肤 UUID 查询 |
| `sessionserver.mojang.com/session/minecraft/profile/` | 皮肤属性拉取 |
| `music.163.com` × 25 条接口 | 网易云登录 / 搜索 / 歌词 / 歌单 / 电台 / 推荐 |
| `music.gdstudio.org`、`music-api.gdstudio.xyz` | 第三方音乐源回退 |

**无** Discord webhook、**无** Telegram Bot API、**无** 未知域名、**无** DGA。

动态拼 URL 仅 5 个文件：`SkinFetcher`(7)、`NeteaseApiClient`(29)、`NeteaseLoginManager`(6)、`MusicPlayerService`(2)、`AlbumArtManager`(1)，拼出的地址全部落在上表白名单内。

---

## 3. Native DLL `TsfImeFix.dll`（15,360 B）

**导出**：`TSF_Init`、`TSF_Cleanup`、`TSF_GetCandidate`、`TSF_GetCandidateCount`、`TSF_GetComposition`

**导入 DLL**：`ole32`、`IMM32`、`USER32`、`KERNEL32`、`VCRUNTIME140`、`OLEAUT32`

**符号**：`UITfUIElementSink`、`TSFUIElementSink`、`IUnknown`、`GCTL`、`lstrcpynW`、`lstrlenW`

**零命中**：`CreateProcess`、`WinExec`、`ShellExecute`、`URLDownloadToFile`、`InternetOpen`、`WinHttp`、`socket`/`connect`/`send`/`recv`、`RegSetValue`、`WriteProcessMemory`、`CreateRemoteThread`、`SetWindowsHookEx`、`GetAsyncKeyState`、`CreateFile`/`WriteFile`、`CryptEncrypt`、`GetComputerName`/`GetUserName`

判定：纯 TSF/IME 候选窗读取，用于中文输入法候选框渲染修复。UTF-16 字符串段为空。

加载方式（`me/alpha432/oyvey/util/input/ImeUtils.java:136-157`）为标准 JNA 模式：

```
classpath assets/lalahack/win/TsfImeFix.dll
  → %TEMP%/lalahack-native/TsfImeFix-<sha256 前 8 字节>.dll
  → 先写 .tmp 再 ATOMIC_MOVE
  → Native.load(absPath, TsfNative.class)
```

哈希命名是为了版本共存，不是规避检测。

---

## 4. 凭据与隐私

**不碰**：Minecraft 的 `accessToken` / `sessionId` / `launcher_accounts.json`；无 HWID、无网卡 MAC、无 hostname、无 `user.name`、无 `getenv`、无 `ManagementFactory` 硬件指纹；无读取 `.ssh` / `.aws` / 钱包 / Desktop / AppData。

**会**：明文保存网易云 cookie 到配置目录。

```java
// me/alpha432/oyvey/util/music/NeteaseLoginManager.java:106-118
saveCookiesToDisk()   // 含 MUSIC_U、__csrf
```

仅发给 `music.163.com`，无外泄路径。但**谁拿到配置文件夹，谁就能接管你的网易云账号**。设计粗糙，非恶意。

`NeteaseApiClient.java:44` 硬编码 PC 端 UA：`os=pc; appver=2.9.7; osver=Microsoft-Windows-10-Professional-build-19044-64bit; channel=netease`。

---

## 5. 无自动更新器

grep `autoUpdate|selfUpdate|downloadAndInstall|replaceJar|updater` 仅命中 `RotationManager` 的 `rotationUpdater` 变量名。没有"下载新 jar 覆盖自己"这类后门标配。

---

## 6. 文件写入白名单

| 位置 | 用途 |
|---|---|
| `ConfigManager.java:84/125/213/229/272` | 配置 JSON |
| `ConfigManager.java:190/193` | legacy 配置迁移 move/copy |
| `ImeUtils.java:151/152` | DLL 落地 |
| `MusicPlayerConfig.java:78` | 音乐配置 |
| `NeteaseLoginManager.java:114` | 网易云 cookie |

**无** 写 exe / dll（除自有 native）/ bat / 启动项 / 注册表。

---

## 7. 内嵌 JAR 身份核验

9 个 JAR 全部与上游发布物身份一致（entry 清单 + 类路径 + 常量池扫描），明细见 README「内嵌依赖」表。

`core-3.5.2.jar` 名字最易误判为"核心混淆载荷"，实为 `com.google.zxing.*`（扫码登录用的二维码库）。

常量池扫描出的 `Runtime` 命中全部为误报（JNA `Native.class`、zxing 等本就引用 `java.lang.Runtime`）。无 `discord.com/api/webhooks`、无 `api.telegram`、无 `/bin/sh`。

---

## 8. 资源目录

可执行 / 脚本类**只有** `TsfImeFix.dll` + 9 个 JAR。**无** `.exe` / `.bat` / `.ps1` / `.sh` / `.vbs` / `.js` / `.scr`。

其余为 `.fsh` 29、`.png` 28、`.frag` 27、`.ttf` 22、`.glsl` 18、`.json` 8、`.otf` 7、`.ogg` 5、`.vsh` 5、`.vert` 4、`.jpg` 2。

---

## 9. Access Widener

`lalahack.accesswidener` 只放开 Minecraft 自身字段可见性（`class_310.field_1752`、`class_746.field_3923` 等），未触及 JVM / 文件系统。

---

## 10. 反射与类加载

| 位置 | 用途 | 判定 |
|---|---|---|
| `EventBus.java:48` | `method.setAccessible(true)`，LambdaMetafactory 生成 Consumer | 良性 |
| `IrisHandShaderCompat.java:72-82` | 可选 Mod 兼容 `Class.forName` | 良性，失败即降级 |
| `IrisLanguageCompat.java:60-67` | 同上 | 良性 |
| `EntityCullingCompat.java:63` | 同上 | 良性 |
| `InteractionUtil.java:542` | `className` 取自 `Thread.currentThread().getStackTrace()`，再用 `Module.class.isAssignableFrom()` 过滤 | 良性，按调用栈反查 SwingMode，不接外部输入 |
| `UnsafeUtil.java:7/30` | 仅取 `sun.misc.Unsafe.theUnsafe` | 良性 |

---

## 11. 值得点名的设计：`PunctuationModule` 加密聊天信道

```
Encrypt(): 15 字节 payload（[0]=1 MARK_ENEMY，offset 1/5/7/11 存坐标与颜色）
  → 前置 8 字节 SecureRandom nonce
  → xorStream(payload, encryptKey, toHex(nonce))   // SHA-256 派生密钥流
  → Base64 → 作为聊天消息发出
Decrypt(): 反向还原成 EnemyHere{x,y,z,color} → 地图/准星标点
```

"用聊天框加密广播敌人坐标"的团队协作功能，同类设计在 hack 客户端常见。**但它确实构成一条对服务端不可见的加密外发通道，且默认密钥硬编码 `IDKWTFTHIS`** —— 任何人拿到同版本客户端即可解密所有用户的坐标广播。

风险等级：**低**（只泄露坐标，不泄露账号）。

附带瑕疵：`getKey(String)` 返回 `SecretKeySpec`（AES 类型）却从未用于加密，实际跑的是 XOR，命名误导维护者。

---

## 审计覆盖边界

| 已做 | 方法 |
|---|---|
| 源码全量静态扫描 | 高危 API grep + 逐文件读 |
| JAR 身份核验 | 解包 → entry 清单 + 类路径 + 常量池字符串 |
| DLL 能力分析 | PE 导出表 / 导入表 / 符号表 / UTF-16 字符串段 |
| 资源清单 | 全量文件类型统计 |

| 未做 | 影响 |
|---|---|
| Skija 的 10 MB `skija.dll` 未反汇编 | 仅核验其存在于 `io.github.humbleui.skija:skija-windows-x64:0.116.5` 上游产物中，理论上可替换 |
| `TsfImeFix.dll` 未完整反汇编 | 导入表干净已可排除后门，但未逐指令验证"只读候选窗" |
| JAR 未逐类反编译 | 可排除明文字符串型后门；纯字节码混淆载荷理论上排除不了（但 9 个 JAR 的 entry 清单与上游完全一致） |

**收口建议**：`skija-windows-x64-0.116.5.jar` 可与 Maven Central 原始发布物做 SHA-256 比对。`TsfImeFix.dll` 无官方发布物，只能依赖上述导入表分析。
