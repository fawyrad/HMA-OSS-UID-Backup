# 增强更新记录

## HMA-OSS-179 UID 6.5.4

- 为系统端 package_native 与 IPackageManager 增加 `getAllPackages` 目标调用者过滤，阻止 HMA Detector 通过原生包枚举拿到被隐藏包名，再反查 UID。
- 继续对 HMA Detector 关闭进程内 UID 优先级过滤；文件视图、系统端 UID/名称 hook 和 app-zygote 回退识别保留。
- 其他应用保持 5.2 兼容路径；每应用 FuseFixer、setpriority/ioprio 一致性保留。
- versionCode 7306504。


## HMA-OSS-179 UID 6.5.3

- 对 HMA Detector 目标进程关闭 UID 优先级过滤规则，只保留文件视图与系统端包/UID 名称 hook，避免检测器通过进程内 getpriority/setpriority/ioprio 行为列出被隐藏 UID。
- HMA Detector 的文件视图继续有效，仍覆盖 `/data/app`、`/data/user/0`、`/data/data` 和 Android/media 路径。
- 其他目标 HMAL 和普通应用保持原有行为；每应用 FuseFixer、setpriority/ioprio 一致性保留。
- versionCode 7306503。


## HMA-OSS-179 UID 6.5.2

- 撤回 6.5.1 对 HMA Detector 目标进程的 HMA 后端 Java 注入及包查询时序 hook，修复打开 HMA Detector 时闪退。
- 保留 6.5.1 的 `/data/media/0/Android/media` 等媒体目录文件视图隐藏，以及 app-zygote 识别回退。
- 其他应用继续使用 5.2 兼容路径；保留每应用 FuseFixer 和 setpriority/ioprio 一致性。
- versionCode 7306502。


## HMA-OSS-179 UID 6.5.1

- HMA Detector 1.3 目标包补充 `/data/media/0/Android/media`、`/storage/emulated/0/Android/media`、`/storage/self/primary/Android/media` 的文件视图隐藏，覆盖其外部媒体目录扫描。
- Detector 的 app-zygote/隔离进程在取不到包名时，用目标包专属视图策略回退识别 HMA Detector/HMAL，保证 UID hook、文件视图和直接 seccomp 覆盖其隔离探针。
- 将 HMA 后端 Java 仅注入 HMA Detector 进程（模块 `packages` 增加目标包），在目标进程内 hook 其包查询时序辅助方法 `o0O.oOOI00II1.LoOLL1I1`，返回固定步进时钟；其他应用不注入、保持原始时序和 5.2 兼容过滤路径。
- 保留每应用 FuseFixer、setpriority/ioprio 一致性和 6.5.0 的目标限定策略。
- versionCode 7306501。


## HMA-OSS-179 UID 6.5.0

- 文件视图、系统端 UID/名称查询 hook、app-zygote/隔离进程直装仅对 `com.wuying.hmadetector` 和 `wu.hmal.detector` 生效。
- 其他应用回到 5.2 兼容的 prctl 路径，不加载文件视图，也不获得新的系统端 UID/名称过滤，避免 Duck Detector 的时序误报和网络副作用。
- 保留每应用 FuseFixer、setpriority/ioprio 一致性和原有的应用列表/UID 隐藏。
- versionCode 7306500。

## HMA-OSS-179 UID 6.0.4

- 正常应用、app-zygote 和隔离进程继续使用直接 seccomp 安装（不走 prctl）。
- Duck Detector（`com.eltavine.duckdetector`）的主进程仍保留 HMA 隐藏，但其 app-zygote / 隔离服务不再安装 HMA 通知过滤器，避免其 KernelSU timing 探针被 HMA 时序干扰。
- HMA Detector 和 HMAL 的隔离覆盖保持不变。
- 版本号为 6.0.4，versionCode 7306004。

## HMA-OSS-179 UID 6.0.3

- 全部 HMA 作用域应用改为在 preAppSpecialize 阶段直接安装 seccomp 过滤器，不再注册或使用 prctl 安装路径。
- app-zygote 和隔离进程继续继承该过滤器；正常应用、app-zygote、隔离服务统一走直接安装。
- 保留 UID/包名查询过滤、隔离调用者解析、setpriority/ioprio 一致性和文件视图功能。
- 版本号为 6.0.3，versionCode 7306003。

## HMA-OSS-179 UID 6.0.2

- eager app-zygote / 隔离进程 seccomp 安装收窄为仅对 HMA Detector（`com.wuying.hmadetector`）和 HMAL检测（`wu.hmal.detector`）生效，其他应用恢复原 prctl 路径。
- 修复 Duck Detector 等检测器因隔离进程被加入 HMA seccomp 而出现的 prctl/faccessat 时序误报，同时保留 HMA Detector/HMAL 的隔离覆盖。
- 版本号为 6.0.2，versionCode 7306002。

## HMA-OSS-179 UID 6.0.1（网络问题测试版）

- 暂时禁用 app-zygote / 隔离进程的 eager seccomp 直接安装，恢复原有 prctl 路径，用于定位部分机型的网络异常。
- 保留系统端 UID/包名查询过滤、隔离调用者解析和 setpriority/ioprio 一致性修复。
- 管理器与模块 versionCode 为 7306001。

## HMA-OSS-179 UID 6.0

- 版本号从 5.2 提升到 6.0：管理器版本名、模块版本名、模块 versionCode 和发行 ZIP 名称统一更新。
- 管理器与模块 versionCode 为 7306000。

## app-zygote 与隔离服务覆盖

- 原生层在 child zygote / 隔离进程的 preAppSpecialize 阶段直接安装 HMA 的 seccomp 通知过滤器，不再依赖后续的 `prctl(PR_SET_SECCOMP)` 调用；隔离服务继承该过滤器。
- 系统服务端解析隔离调用者时增加父进程 UID 回退，覆盖 `useAppZygote` 隔离服务在 cmdline/maps 不可用时无法映射到所属应用的情况。
- UID 过滤新增 `setpriority`、`ioprio_get`、`ioprio_set` 拦截，并对隐藏 UID 返回与 `getpriority` 一致的内核语义（`setpriority` 返回 `-ESRCH`，`ioprio_*` 返回 `-EINVAL`），避免 getpriority/setpriority 交叉核验检出。

## 检测器 UID 关联查询补全

- 新增 `PmsHookUid`，在系统服务端过滤 `getNameForUid`、`getPackagesForUid`、`getPackageUid`、`getPackageGids` 和 `getNamesForUids`，覆盖原生代码通过原始 Binder 事务按 UID 反查包名、按包名查 UID 的路径。
- 同步覆盖 `package_native` 服务的 `getPackageUid`；此前这里只过滤了 `getNamesForUids`。
- HMA 内部解析调用者包名时增加防重入保护，避免新增的 `getPackagesForUid` hook 影响自身包名/UID 解析。
- 上述 hook 使用类名回退，兼容 Android 10 到 Android 17 及不同 OEM 的包管理服务实现。

## 通用应用文件视图（实验）

- 为 HMA 作用域内调用者发布独立的原生文件视图策略（`/data/app` 目录与隐藏包名），普通 App 进程通过原生 companion 和 seccomp 过滤 `getdents64`、`newfstatat`、`statx`、`faccessat`、`faccessat2`、`readlinkat`，让 `/data/app`、`/data/user`、`/data/data` 等文件观察与 HMA 包列表一致。
- 该适配独立于 UID 过滤开关；关闭 UID 过滤、只保留应用列表隐藏时仍生效。隔离/app-zygote 进程按所属应用的策略处理。
- 已验证 HMA Detector 1.3（`com.wuying.hmadetector`）和 HMAL检测 1.2.3（`wu.hmal.detector`）不再通过文件系统观察检出隐藏应用。
- 管理器状态兼容 `READY_VIEW`：关闭 UID 过滤后仍可看到文件视图覆盖的应用数量。
- 原生文件视图实现参考并移植自 [qq2070006042-create/HMA-OSS-UID-Stealth](https://github.com/qq2070006042-create/HMA-OSS-UID-Stealth)（AGPL-3.0）。

## FuseFixer 独立开关

- 管理器“设置”中新增 FuseFixer 开关，对应配置字段 `fuseFixerEnabled`，默认开启以保持原有行为。
- 模块把开关状态同步到原生标志文件，MediaProvider 进程启动时读取；关闭后不加载 FuseFixer hook，开启后恢复。
- 切换开关后会自动重启 MediaProvider，让新的开关状态在下一个 MediaProvider 进程生效。
- 每个作用应用新增独立的 `fuseFixerForApp` 开关，位于应用设置的 UID 过滤下方；默认开启，全局 FuseFixer 开关仍为总开关。
- 模块会发布禁用 FuseFixer 的目标 UID 列表，原生层按 FUSE 请求的调用方 UID 决定是否执行零宽路径修复；切换单个应用后会重启 MediaProvider，新安装的默认开启应用无需额外处理。
- 应用管理列表在隐藏状态、UID 过滤状态后追加显示 FuseFixer 是否启用。

## ZygiskNext 默认设置

- 刷入 HMA 模块时，如果已安装 Zygisk Next 且相关设置文件不存在或为空，自动写入 `memory_type=1`（内存隐藏方式开启，匿名内存）和 `denylist_enforce=2`（排除列表策略：仅还原挂载）。
- 新增 `post-fs-data.sh` 兜底：先刷 HMA、后刷 Zygisk Next 时，下一次开机补写缺失项。
- 只写入缺失或为空的设置项，不覆盖用户已经手动选择的配置；不改动 Zygisk Next 本体。

## 内置默认配置

- 新增 `BuiltinDefaultConfig`（`common`），管理器与 Zygisk 模块共用同一份内置默认配置；刷入并重启后，模块在还没有任何配置时直接使用它，不必先打开管理器。
- 模块首次启动会把这份配置写入 `/data/misc/hide_my_applist_*/config.json` 并刷新 UID 规则。
- 已有配置不会被覆盖；用户手动清空全部规则后也不会再次自动套用。设置中的“重置默认设置”会恢复为这份内置配置。
- 配置新增 `builtinDefaultApplied` 标记字段，旧配置缺少该字段时按“未应用内置默认”处理，旧版本忽略该字段。

## HMA-OSS-179 UID 5.2

- 模块名改为 `HMA-OSS-179 UID 5.2`，作者加入 `xiaoman`。
- 管理器、后端与模块版本统一为 `HMA-OSS-179 UID 5.2` / `HMA-OSS-179-UID-5.2`，versionCode 7304802。
- 功能沿用 5.1 + 输入法预设 + FuseFixer r38 合并版。

## HMA-OSS-oss-179-UID-5.1-FuseFixer

基于 `HMA-OSS-oss-179-UID-5.1`（含输入法预设二改）合并 FuseFixer r38。

- 把 FuseFixer 的 MediaProvider FUSE hook 编入 HMA 的 ARM64 Zygisk 原生加载器，仍只保留一个模块和一个 `zygisk/arm64-v8a.so`。
- 仅对 MediaProvider 进程启动 FuseFixer watcher；其它进程仍按 HMA 原有流程工作。为保证 hook 线程存活，MediaProvider 进程不再卸载本模块库。
- FuseFixer 使用 Dobby 做 inline hook，并保留按 `DT_SONAME` 识别 APK 内嵌 `libfuse_jni.so` 的修复；Android 12 以下跳过 FuseFixer。
- 管理器内嵌的 UID 后端同步换成合并后的原生库，避免从管理器“安装/更新集成后端”时把 FuseFixer 覆盖掉。
- 模块名、管理器版本和 module.prop 统一更新为 `HMA-OSS-oss-179-UID-5.1-FuseFixer` / `versionCode 7304801`。

## 输入法伪装值可选

- 在“设置预设 → 输入法”中新增伪装值选择：点击 `DEFAULT_INPUT_METHOD` 一项，可从本机已安装的输入法中选择厂商预置输入法作为返回值，也可保持“自动（推荐）”。
- 自动模式不再固定返回 Gboard：优先选择对目标应用可见、真实存在的系统/厂商输入法，修复隐藏第三方输入法后 Duck Detector / Mapl 报告“Gboard 在系统内不存在”的问题。
- 若所选输入法对目标应用隐藏，运行时会自动改用其他可见输入法；选择第三方输入法时提示仍可能被检测为风险，建议改用厂商预置输入法。
- 配置版本升级至 96，新增 `inputMethodPresetPackage` 字段；旧配置和备份缺少该字段时仍按自动模式处理。

## HMA-OSS-oss-179-UID-5.1

基于 HMA-OSS 官方 `future` 分支提交 `5ccb9a7d72e8c9b92eab2fdb107d9b5ef4b1d736`（含正式版 `oss-179`）构建。

- 同步上游 72 个提交，涵盖 ContentProvider 查询/调用钩子重写、广播入队与事件移除优化、设备管理/使用统计/应用待机钩子修复、输入法 `_id` 与 subtype 修正、PSP 包装类拆分（A17Q3/A18）、AndroidVMTools 更新、SDK 37 Vold 数据隔离移植，以及 UID 校验 IPC 缓存与异常处理。
- 适配上游 `getPackagesForUidLocal(callingUid)` 新签名，`IPackageManagerBase.checkUidPermission` 钩子改走基类 API；保留 `checkUidPermission` 的 Android 15+ 一致性处理。
- 沿用 UID 5.0 的每应用/默认配置独立开关、三段排序与真实状态、原因诊断弹窗、开机恢复和管理器配置迁移。
- 管理器、后端与模块统一显示 `HMA-OSS-oss-179-UID-5.1`，`versionCode` 提升至 7304800。

## HMA-OSS-future-cffe9e36-UID-5.0

基于 HMA-OSS 官方 `future` 分支最新提交 `cffe9e3691fd03f85158a86ba209b59a1dd4d004` 构建。

- 应用管理页在 UID 过滤总开关开启时展示每个已启用隐藏应用的真实生效状态（`✅✅隐藏已启用，UID过滤也已启用` / `✅❌隐藏已启用，UID过滤并未启用`），关闭总开关时保持原版样式不变；且开启总开关时列表按 `✅❌`（顶部）→ `✅✅`（中间）→ 未启用隐藏（底部）分组并按应用名称排序。
- 每个应用二级详情页及“默认隐藏配置”页在“伪装安装来源”下方新增独立 `UID过滤` 开关；支持目标应用重开即生效（不驻留进程、不需重启手机），并严格反映真实生效状态（受系统限制无法开启时弹窗 3 秒提示具体原因且不残留虚假勾选）。
- 首次从 4.0/原版升级刷入时自动同步打开已开启应用与默认隐藏配置的 UID 过滤；“启用隐藏”从关切开时同步激活，手动关闭则永久保留独立控制权（含“默认隐藏配置”）。
- 修复共享 UID 下未开启隐藏的伴生包误伤问题、修复 Android 15+ `checkUidPermission` 与每应用开关联动、修复新装/批量套用配置共享引用问题。
- 设置页统计计数同步调整为真实已生成规则的应用数，与列表完全一致；应用名改为 `HMA-OSS UID`，模块激活标识更新为 `HMA-OSS-future-cffe9e36-UID-5.0`。

## HMA-OSS-UID4.0-arm64

- 同步 HMA-OSS 官方 future 分支 `cffe9e3691fd03f85158a86ba209b59a1dd4d004`，并更新 AndroidVMTools 子模块。
- 保留 UID 过滤与 HMA 隐藏规则联动，补充 UID 权限查询的可见性一致性处理。
- UID 过滤开关直接放在设置页，状态使用简短提示并显示已配置应用数。
- 保留管理器配置迁移及刷入时的权限处理。
- 用户已在自己的设备上实测通过。

## 177-UID3.1

同步上游 oss-177，保留 UID3.1、管理器迁移及刷入权限优化。

## 175-UID3.1

基于上游正式版 `oss-175`（`fe7a36799f040a79c666fb05b8479e69854656df`）。

- 同步正式版 175 的希腊语、法语和印度尼西亚语翻译。
- 承接此前 future 底包的运行代码，沿用 UID3.1 规则联动、默认开关与开机恢复。
- 保留原管理器签名、配置迁移及限定当前配置路径的刷入权限提速处理。
- 管理器、后端和 SukiSU 模块列表统一显示 `175-UID3.1`。

## 5398de45-UID3.1

基于上游 `5398de452582353467235fc27dadee845e5d8e13`。

- 同步配置版本写回修复，保存完成后沿用当前配置版本。
- 同步已配置系统应用的列表展示和系统服务 Hook 参数整理。
- 适配上游隐藏规则接口，沿用 UID3.1 的规则联动、开关和开机恢复。
- 保留原管理器签名、配置迁移及刷入权限提速处理。

## 8d8116e3-UID3.1

基于上游 `8d8116e300d9c89370fa2091201edc56778eef32`。

### 刷入脚本优化

- 权限修复集中处理配置和日志文件，刷入耗时与 UID 历史快照数量解耦。
- 增加逐目录进度与完成提示，沿用已验证的管理器、后端和 UID3.1 引擎。

- 同步官方配置目录权限修复与服务初始化处理。
- 同步 WebView 保护残留配置清理，配置版本升级为 94。
- 沿用 UID3.1 的规则联动、默认开启、独立开关和开机恢复。
- 沿用管理器签名与配置迁移，提供配套 ARM64 完整刷入包。

## 1eda3ef1-UID3.1

基于上游 `1eda3ef11235da88eeca21860d04e8e2e18fee17`。

- 将 ARM64 UID 过滤接入 HMA 作用应用与隐藏规则。
- 增加默认开启的独立开关和开机规则恢复。
- 封装管理器与后端刷入 ZIP，加入管理器配置备份、迁移和恢复。
- 继承上游 1eda3ef1 的权限与应用启动兼容改动。

增强维护：Moderate-Qi，2026-11-03。
