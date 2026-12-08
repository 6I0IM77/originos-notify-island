# 1.0.0 改动说明

## 相对 0.1.35

### 名称与版本

- 应用正式更名“原子岛通知”，桌面名称、首页标题、开关文案、二维码相册目录同步更新。
- 版本名固定为 `1.0.0`，本次发布包 `versionCode = 51`，沿用原模块签名，可覆盖安装。

### 取件码岛

- 取件码改为常驻主岛，不再几秒后自动消失；默认保留 48 小时，收到“已取出 / 已失效”文案自动撤岛。
- 有取件码时来普通消息，取件码缩成左侧圆形小岛，普通消息占主位；普通消息按设定时长消失，或左滑关闭后，取件码自动回到主位。
- 修复“消息常驻”开启时普通消息被取件码永久压住、不会自动消失的问题。
- 新增无取件码到达通知：短信只写“包裹已到”“请凭手机号或运单号取件”时，右侧显示“待取件”。
- 无取件码通知按驿站名区分，不同代收点的“待取件”不会互相覆盖。

### 快递图标与站点

- 快递图标全部使用官方素材，统一裁成原生岛圆角矩形，共 13 家：京东、顺丰、菜鸟、丰巢、中通、圆通、申通、韵达、极兔、德邦、EMS、中国邮政、兔喜。
- 中国邮政与 EMS 拆分：普通邮政使用绿色几何标志，EMS 保留蓝橙特快图标。
- 快递公司图标优先于菜鸟驿站、丰巢、兔喜等站点图标，也优先于来源软件图标。
- 代收点名称识别扩展：内置菜鸟驿站、多多驿站、兔喜、妈妈驿站、韵达快递超市、中邮驿站、极兔邻里、驿收发、喵站、快宝驿站、熊猫快收、小兵驿站，并支持超市、便利店、小卖部、快递柜、服务站等常见叫法。

### 界面

- 应用内标题、图标、开关、检测更新页统一接入莫奈取色，跟随系统主色调；不改图标形状。
- 修正首页“检测更新”图标与文字对齐，图标和文字适当放大，与左侧“重要消息，一眼即达”保持视觉平衡。
- “扩展显示”正式更名为“固定原子岛长度”。

# 0.1.35 改动说明

## 图标圆角与首页入口尺寸（2026-12-08 修订）

- 快递品牌图标统一按原生岛 34% 的圆角比例裁切，视觉上比原先的 30% 更明显。
- 申通官方图标的白色外框先裁掉约 4%，再裁圆角，避免白框内侧出现直角色块；其余品牌保留官方原始配色与构图。
- 首页“检测更新”入口加大：图标 33dp、文字 11sp、点击区 82×70dp；入口整体与左侧“通知上岛 / 重要消息，一眼即达”垂直居中。
- 版本升为 `versionCode = 41`、`versionName = "0.1.35"`，沿用原模块签名，可覆盖安装。

# 0.1.34 改动说明

## 官方快递图标与取件码岛（2026-12-08 修订）

- 取件码岛按识别到的快递品牌显示对应官方 App 图标：京东、顺丰、菜鸟、丰巢、中通、圆通、申通、韵达、极兔、德邦、中国邮政、EMS、兔喜共 13 家。
- 岛上图标统一按原生原子岛图标的圆角比例裁成圆角矩形；品牌图标保留官方配色，识别不到品牌时回退白色线稿快递箱。
- 软件内“取件码”入口图标同步使用该白色线稿快递箱，适配深色与浅色界面。
- 通知取件码识别覆盖购物/快递应用通知、短信，以及微信、QQ 等聊天中转发的代取消息；识别文案包含“取件码”“驿站”“快递柜”等关键词。
- 消息岛“扩展显示”更名为“固定原子岛长度”，开关行为和说明文案不变。
- 首页“通知上岛”右侧改为“检测更新”入口，点击进入二级页查看当前版本与 GitHub 仓库；二级页仅在“当前版本”卡片内保留一个纯文字检测按钮，去掉按钮图标并调整文字间距。
- 版本升为 `versionCode = 40`、`versionName = "0.1.34"`，沿用原模块签名，可覆盖安装。

# 0.1.33 改动说明

## 取件码常驻岛（2026-12-08 修订）

新增“取件码岛”开关，自动从购物/快递应用通知和短信通知中识别取件码：

- 识别强提示词（取件码、取货码、提货码等）附近的 4–8 位数字、分段码和带字母前缀的取件码，排除手机号、运单号、订单号和验证码。
- 识别成功后以独立常驻原子岛展示，码和驿站名同时可见，不依赖原通知继续存在。
- 点开卡片可打开应用或标记“已取件”；默认保留 48 小时，超时或收到已取件/已失效文案后自动撤岛。
- 原消息卡片的“关闭”和“小窗回复”按钮均已移除，只保留下拉打开小窗手势，卡片高度随内容收紧。

## 双岛右侧限宽（2026-11-30 修订）

修复“岛上已有实时活动时，右侧新通知过长会挤压左侧活动并盖住状态栏图标”的问题：

- 双岛状态下不再改写主岛左边界，也不再重算侧岛 `xOffset`，左侧时钟和实时活动保持原生位置。
- 右侧消息行在双岛时按官方半宽收窄；主岛只收右边界，总宽上限约 `864px`（1440 屏宽的 `756/1260`），不覆盖右侧 5G/信号图标。
- 单岛保持原生对称布局，最大宽度仍约 `896px`（与官方单岛最宽形态一致）。
- 左侧消息行不参与限宽，避免影响单岛和双岛下的左侧展示。
- 版本仍为 `versionCode = 39`、`versionName = "0.1.33"`，仅替换安装包与源码包。

## 自定义原子岛背景开关（2026-11-30 修订）

新增“消息岛 · 外观 → 自定义原子岛背景”开关，用来选择原子岛背景由模块绘制还是交还系统：

- **开启**：收起胶囊按发送人头像 / 应用图标的环境色压成深色底，展开卡片继续使用原有的头像 / 图标取色渐变；胶囊形状、阴影和描边仍沿用原生路径。
- **关闭**：不覆盖原生背景，收起胶囊与展开卡片全部使用系统原生原子岛背景。
- 只作用于模块自己的消息岛与通话岛；系统音乐岛、导航岛等不受影响。
- 切换开关后通过 `reload` 广播立即重绘当前岛，并把开关值随广播一并写回模块进程，避免 `RemotePreferences` 旧缓存导致不生效。
- 绘制侧复用原生 `ContainerAnimatorCommon.mStrokePathMain`，按当前 `DynamicCapsuleContainer` 的环境色填充；颜色在构建胶囊内容时采样一次并缓存，不在每帧读取远程偏好。

版本保持 `versionCode = 39`、`versionName = "0.1.33"`，沿用原模块相同签名，可覆盖安装。

## 未接通文案统一为“正在呼叫中”（2026-11-29 修订）

- 通话岛未接通状态改为“正在呼叫中”，与免 Root 版保持一致；仅调整展示文案，通话识别与计时逻辑不变。
- 版本仍为 `versionCode = 39`、`versionName = "0.1.33"`，沿用原模块签名覆盖安装。

## 胶囊宽度按内容自适应，单岛居中、双岛贴合（2026-11-29 修订）

问题一：单岛时消息胶囊整体右偏，头像和文字偏离挖孔中心。根因是模块把单岛（`islandBaseState == 2`）的左右半宽改成各按自身内容取值；原生 `ContainerAnimatorCommon.calculateBounds` 在 state 2 用 `cutout/2 + max(左, 右)` 给两半等宽，保证胶囊以挖孔为轴对称。按各自内容取值后较窄的一半被拉回中心，整簇向宽的一侧滑过去。修订版把 state 2 交回原生对称取值，胶囊重新居中。

问题二：左侧已有其他正在进行的实时活动时，右侧消息岛 / 电话岛被撑到接近半屏宽，且侧圆标与胶囊之间出现异常大的空白。根因有两层：

- 边界钩子此前从未生效：反射时把 `calculateBounds`（方法）当成字段查找，`getDeclaredField` 抛异常被静默吞掉。改为按方法签名 `getDeclaredMethod("calculateBounds", CapsuleBoundary, CapsuleBoundary, int)` 挂载。
- 双岛（state 3）原生边界里，侧圆标停靠位置依赖按 `fMax2` 预留后的主岛边界。只收紧主岛而不重算圆标偏移，圆标会留在原位、与收紧后的胶囊拉开距离。修订版在主岛边界按内容收紧后，用与原生相同的公式重算侧圆标 `xOffset`，圆标紧贴胶囊、只保留固定 padding 间距。

同批做的清理与健壮性修复：

- 删除 `relaxDualFloor` 模板地板方案：原生 `generateLeftIslandView` / `generateRightIslandView` 对我方 bean 直接 `setContentView(我方行)` 并 `return null`，模板视图根本不会 inflate，挂在模板类上的钩子从不触发，属无效路径。
- 行内测量：供应商估宽大于实际所需时收缩到 `max(高度, 实际所需)`，去掉胶囊内部的死黑空白；文字超出时在胶囊内滚动，不再把胶囊撑过状态栏。
- `EntryStore.post` 的 fingerprint 比较改用 `Objects.equals`，修复合成 / 第三方通知缺 fingerprint 时的空指针。
- 新增 `dump_tree`、`dump_prefs` 诊断广播，便于现场核对布局与偏好。

版本保持 `versionCode = 39`、`versionName = "0.1.33"`，沿用原模块相同签名，可覆盖安装。

## 横屏跟随状态栏，不再常驻应用中央

原生两道显示门控：数据层 `AtomIslandsDataController.handleAtomIslandReceiversData`（bean 进入待显示列表需 `mStatusBarShowing || forceShowIsland() || ...`），窗口层 `IslandWindowControllerImpl.applyVisible`（窗口显示需 `(mForceIslandVisible || mStatusBarVisible || mPortrait) && 数据存在 && 非 AOD`）。本版把自有岛屿也按这两道门控处理：

- **数据层**：hook 过滤与 bean `forceShowIsland()` getter；横屏时只有原生状态栏已出现（优先读 `isStatusBarShowing()`，该接口缺失的配置回退通知面板 / QS 展开标志）才放行自有 bean；栏收起时不再强制把消息胶囊或中央卡片塞进待显示列表。
- **窗口层**：hook `applyVisible`；栏出现才在本次调用内临时抬高 `mForceIslandVisible`，调用结束恢复原值；栏收起时清掉残留 force，避免自有岛压在横屏应用上。原生的数据存在、AOD 判断、动画与窗口 / 输入清理仍然执行，force 标志不跨岛泄漏。
- 两层 hook 均包 try/catch：插件签名或字段不匹配时回退原生调用，模块安全停用而不是崩溃；OS5 缺失的 `mStatusBarVisible` 字段按可选反射处理。
- 消息内容、卡片样式、点击 / 长按 / 滑动手势、通话岛、计时与应用选择逻辑均未改动。

## 补齐仓库源码中缺失、0.1.32 已发布包内包含的改动

- **显示样式拆成左右两个独立选项**：左侧 = 联系人头像 / 应用图标，右侧 = 联系人名字 / 消息详细内容；右侧选“消息内容”时，联系人名字自动回到左侧，左侧同时显示头像或图标。设置改完随 RELOAD 广播原地重绘当前岛，无需重启。
- **通话通知识别补强**：QQ 等不带“通话”字样的呼叫文案（正在呼叫我 / 呼叫你 / 等待对方接听 / 正在等待对方等）按通话形态判定（ongoing 事件、全屏意图、或带接听 / 拒绝 / 挂断按钮）；读取 Android 12 通话通知 `callType` 区分来电与接通；通话通知只保留对方名字供点击路由，不计未读、不占主岛。
- 支持赞赏 / 咖啡两张二维码分别保存到相册。

版本 `versionCode = 37`、`versionName = "0.1.33"`，沿用原模块相同签名，可覆盖安装。

构建：`JAVA_HOME=<JDK21> ANDROID_HOME=<Android SDK> bash ./gradlew :app:assembleRelease`，再 `zipalign -p -f 4` 后用 V3 签名。横屏门控契约由 `tests/LandscapeContractCheck` 覆盖（OS5/6/7 栏显 / 栏隐放行、嵌套与异常清理、原生 force 保留）。

# 0.1.32 改动说明

本仓库为 [joelau0503/originos-notify-island](https://github.com/joelau0503/originos-notify-island) 的第三方修改分支，基于原作者 0.1.31 源码继续开发，版本号保持 `versionCode = 33`、`versionName = "0.1.32"`。

改动集中在五个方面：多岛共存与挤压、单岛宽度自适应、卡片环境色渐变、第三方通话岛、设置页重排与即时生效。每一节先给出行为变化，再给出实现位置，便于对照源码。

---

## 1. 多岛共存与挤压

**行为**：原作者的消息岛是独占型（`AtomIslandsType = 1`），上岛时会顶掉官方音乐岛、导航岛、通话岛。修改后消息岛可以与其他实时岛同屏：新消息占主位，旧的实时内容被压成左侧小球，两者互相挤压而非互踢。

**实现**：
- `NativeIsland.show()` 中 `buildAtomIslandsType(2)`，`buildScene("MMS")`，与官方分岛规则对齐。
- 依赖官方 `AtomIslandsInfo.updateInfoFromToShowList()`：只有当两个 bean 的 type 均不为 1 时才保留第二个岛。

**已废弃的方向**：反射改写主/侧岛槽位字段实现挤压，会导致通知无法销毁、官方音乐岛不关闭、微信通话手势失效，已彻底删除，请勿再试。

---

## 2. 单岛宽度自适应

**行为**：原作者在单岛状态（state 2）用 `cutout/2 + max(左宽, 右宽)` 决定边界，左右对称，内容少的一侧留大片死黑。修改后左右两侧按各自实测内容宽度收紧。

**实现**：
- `MessageViews.adaptiveHalfWidth()` 增加 `left` 参数，按侧计算所需宽度。
- `NativeIsland` 内 hook `ContainerAnimatorCommon.calculateBounds()`：state == 2 时把 `mMainBounds.left/right` 改为 `cutout/2 + 对应侧实测宽`，镜像官方 state 1/3 的非对称边界。
- 字段 `mMainBounds`、`mCenterCutout`、`mCapContentLeft/Right` 实际声明在父类 `AbsContainerAnimator`，因此用 `fieldOwner()` / `fieldIn()` 沿继承链查找，并加外层 try/catch：接口不匹配时模块安全停用而不是直接崩溃。

---

## 3. 卡片环境色渐变

**行为**：卡片背景不再是固定色，左半取发送人头像主色、右半取应用图标主色，两色沿弧线插值过渡，叠加多层柔光，并对边缘高光做逐像素压制。

**实现**：
- 新增 `IslandTint.java`（约 390 行）：`buildSurface()` 生成渐变位图，`GLARE_LIMIT = 0.185` 控制眩光压制强度。
- 头像取色失败或没有头像时，退回应用图标主色。

---

## 4. 播放类通知过滤

**行为**：音乐、视频、直播等“正在播放”的通知不再上岛，交给系统官方媒体岛；下载、安装、导出等带进度条的任务通知照常上岛。

**实现**（`SourceBridge.playback()`）：
- 判定为播放的条件：`MediaStyle` 模板、带媒体会话令牌（`EXTRA_MEDIA_SESSION` / `android.mediaSession`）、`CATEGORY_TRANSPORT`、视频类应用（抖音/极速版/直播/快手/快手极速/B站/YouTube）播放期间的常驻通知。
- 单独一个进度条**不构成**过滤条件；早期版本曾把“常驻 + 带进度”一并当作播放，导致下载被误伤，现已收窄。

---

## 5. 第三方通话岛

**行为**：
- 微信、QQ、TIM 及其他占用语音通话通道的应用通话时上岛；系统自带电话不接管，仍由官方通话岛显示。
- 左侧联系人头像与名字，右侧通话时长；点击胶囊打开对应应用，长按不触发小窗。
- 未接通时右侧显示“正在呼叫中”；对方接听后从 0 开始计时。
- 计时起点有 0–800ms 的可配置延迟（默认 300ms），用于对齐应用自身的计时。
- 通话结束约 1 秒撤岛；左滑撤岛后本次通话不再出现。
- 消息与通话同时发生：消息占主岛，通话压成左侧小球。

**实现**：
- 新增 `CallWatcher.java`（约 340 行）：轮询 `AudioManager.getActivePlaybackConfigurations()` / `getActiveRecordingConfigurations()`，识别 `USAGE_VOICE_COMMUNICATION` 与 `AudioSource = VOICE_COMMUNICATION`；归属包名用反射调用隐藏 API `getClientUid()`，失败回退 `getClientPid()` 读 `/proc/<pid>/cmdline`。
- 接听判定：麦克风采集开始，或通话通知文案由“等待对方接听”变为“通话中 / 正在语音通话”；通知仍写“等待对方接受邀请”时强制停留在呼叫中，避免拨号即计时。
- 岛屿本体在 `NativeIsland`：id `Wire.PREFIX + "call"`、type 2、priority 3、scene `INCALL`、leftTemplate 1、rightTemplate 4、templateCard 6、permanent、showTime MAX；右侧时长由岛内 `TextView` 每 250ms 自刷，不重复推送，避免重播入场动画。
- 采集侧配套改动（`SourceBridge`）：
  - 通话通知（`CATEGORY_CALL` 或文案含“通话/邀请/来电”）一律放行，不受消息范围与播放过滤限制；
  - 写入时带 `call=1` 标记，`IslandHost` 只入库不上岛，避免出现第二个胶囊；
  - 新增 `alt` 字段汇总 `EXTRA_TITLE`、`EXTRA_SUB_TEXT`、`EXTRA_INFO_TEXT`、`EXTRA_TEXT_LINES`，用于取对方昵称；
  - 新增 `Wire.PEER` / `PEER_REPLY` 实时回查通道：SystemUI 侧请求后，采集侧用 `getActiveNotifications()` 直读原始通知回传名字与头像，模块侧原地替换胶囊内容。

---

## 6. 设置页重排与即时生效

**行为**：设置页由平铺开关改为四组；显示样式合并为四选一；新增“计时延迟”滑杆；任何设置改完立即生效，无需重启手机。

**分组**：
| 分组 | 内容 |
| --- | --- |
| 运行状态 | 模块 / 采集 / 显示状态灯与刷新 |
| 消息岛 · 内容 | 选择应用、显示样式、未读数量、扩展显示 |
| 通话岛 · 实时状态 | 通话上岛、显示联系人头像、所有应用通话上岛、计时延迟 |
| 停留与消失 | 消息常驻、停留时间 |

**实现**：
- `MessageDisplay` 枚举统一承载显示样式（`CONTENT` / `AVATAR` / `SENDER_ONLY` / `APP_ONLY`），一个偏好值即保证互斥；子开关按所选模式条件显示。
- 新增偏好 `call_settle_ms`（0–800，50 一档，默认 300），`NativeIsland.callSettle()` 与 `CallWatcher.begin()` 均从此读取。
- 新增广播 `Wire.RELOAD`：应用侧任何写入（勾选应用、所有开关、滑杆、样式选择器、总开关）后通知 SystemUI 重绘。
- `NativeIsland` 引入单调递增 node token，确保原生控制器把重绘当作新内容而非重复内容忽略。

偏好键清单（均有读取方）：`enabled`、`scope_packages`、`show_count`、`wide`、`message_display`、`sender_only_avatar`、`app_only_avatar`、`permanent`、`show_seconds`、`call_island`、`call_contact_avatar`、`call_island_all`、`call_settle_ms`、`bridge_token`。

---

## 7. 文件级清单

| 文件 | 状态 | 说明 |
| --- | --- | --- |
| `app/src/main/java/com/joelau/notifyisland/CallWatcher.java` | 新增 | 通话状态机与轮询 |
| `app/src/main/java/com/joelau/notifyisland/IslandTint.java` | 新增 | 环境色渐变 |
| `NativeIsland.java` | 修改 | 通话岛、宽度 hook、node token、重绘 |
| `SourceBridge.java` | 修改 | 播放过滤收窄、通话放行、`alt`、PEER 回查 |
| `MessageViews.java` | 修改 | 按侧宽度计算、单行滚动文本 |
| `IslandHost.java` | 修改 | 通话入口、RELOAD 监听、只入库不上岛 |
| `MainActivity.java` | 修改 | 设置页四组、样式四选一、计时延迟 |
| `Wire.java` | 修改 | `PEER` / `PEER_REPLY` / `RELOAD` |
| `MessageDisplay.java` | 修改 | 显示模式枚举与互斥 |
| `EntryStore.java` / `CardMotion.java` / `IslandIcons.java` | 修改 | 存储去重、卡片手势、图标取色 |
| `build.gradle.kts` / `proguard-rules.pro` / `scope.list` / `java_init.list` | 修改 | 编译、混淆与 LSPosed 作用域 |

---

## 8. 构建

```bash
export JAVA_HOME=<jdk21>
export ANDROID_HOME=<android-sdk>   # build-tools 37.0.0, platform android-37.0
./gradlew :app:assembleRelease
# zipalign -p -f 4 后续用 apksigner 签名
```

`minSdk 35`、`targetSdk 36`、`compileSdk 37`。

## 9. 已知限制

1. 通话联系人的名字与头像取自应用自身的通话通知；通知不带对方信息时退回显示应用名与应用图标，属于数据源限制。
2. 不走语音通话通道的应用（普通录音、K 歌、语音消息）不会被识别为通话，避免误判。
3. 宽度与边界 hook 依赖 SystemUI 插件内部字段，系统大版本更新后可能失效；已有“接口不匹配即安全停用”保护。
4. 版本号沿用原作者节奏，未提升 `versionCode`，覆盖安装时系统不会提示版本升级。
