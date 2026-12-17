# 布局规范、渲染边界与排障

> 覆盖视觉设计克制准则、尺寸网格防爆、Cohesion 融合作战区、`dom-snapshot` 限制、`tinted` 退化检查与常见问题排查。

## 屏幕构图与布局纪律

1. **玻璃仅用于悬浮/操作控件，主体画布保持素净**：页面大块背景、文档正文、表单列表底板应当使用常规纯色、细线边框或温和网格底图；如果所有区域都糊上玻璃，透明折射反而没有层次与对比对象。
2. **标准行高梯队（勿覆盖控件高度）**：
   - `32px`：`GlassButton` / `GlassButtonGroup` 的 `size="sm"`。
   - `40px`：`GlassButton` / `GlassButtonGroup` / `GlassTabs` 的 `size="md"`，及 `GlassSlideToConfirm` 的 `size="sm"`。
   - `48px`：`GlassButton` / `GlassButtonGroup` / `GlassTabs` 的 `size="lg"`、`GlassSlideToConfirm` 的 `size="md"`，以及 `GlassSelect` 与 `GlassSearch` 的固定触发高度。
   - 不要使用 `h-*` 或 `scale-*` 强行拉伸或压扁控件（不仅文字和圆角失调，折射网格与点击热区也会错位）。
3. **Cohesion（粘连融合阈值）与 8px 间距**：
   - 底层物理引擎会在两个独立玻璃实体相距 **`<= 6px`（`COHESION.reachMax = 6`）** 时自动将它们的轮廓融连成一团液体。
   - 独立按钮、独立开关之间**至少保留 `8px` 间距（Tailwind `gap-2`）** 以避免意外粘连；希望多个相关指令共享一块连续玻璃时，直接改用 `GlassButtonGroup`。
4. **网格与容器防溢出**：
   - 控件与卡片放入 CSS Grid / Flex 列时，列定义应使用 `minmax(0, 1fr)`，内层包裹块需带 `min-h-0`（尤其配合 `GlassDialogContent` 内部滚动容器、长文本 `truncate` 或 `GlassBadge` 时）。
   - `GlassBadge` 内严禁放长句子，限单个单词或简短计数标签。
5. **同屏动效节制**：`sweepPage`（含 `GlassActionButton` 的 `sweep`）每套页面流程保留一处核心切屏即可；日常按钮保持默认微光与形变，不要堆砌全局背景连续 `live={true}` 玻璃。

---

## `dom-snapshot` 背景捕捉边界

`clear` 材质组件通过把背后 DOM 树栅格化到离屏 `<canvas>` 再送入 WebGL2 采样来实现穿透折射（`dom-snapshot.ts`）。理解其渲染边界能避免折射出黑块或漏画特效：

| 支持绘制的 CSS / HTML 元素 | 无法绘入玻璃折射（被忽略或简化） |
| --- | --- |
| 纯色背景、`linear-gradient`、`radial-gradient`、`background-image` | `box-shadow` 与外阴影特效 |
| 元素边框、文本排版与常规字体 | CSS 伪元素 `::before` / `::after` |
| 单一渐变构成的 `mask`（如边缘渐隐）；`3.2.5` 起关闭的 `<details>` 只绘制其 `<summary>`，`content-visibility: hidden` 元素不再带出其内容 | `conic-gradient`、复合 `mask`、`rotate` 旋转变换与 CSS `filter` |
| 内联 `<svg>`、`<canvas>`、`<img>`、`<video>`（支持 `object-fit`） | 无 CORS 允许头的跨域外链 `<img>`（为保护 Canvas 污染会被主动跳过） |
| 标准布局与容器自带 `backdrop-filter` 模糊 | — |

- **外链图片最佳实践**：清晰玻璃背后如果放摄影背景图或头像，应尽量托管于同源路径，或确保 CDN/图床响应头返回正确的 `Access-Control-Allow-Origin` 并配对 `crossOrigin="anonymous"`。
- **`3.2.5` 修复**：此前关闭的 `<details>` 和 `content-visibility: hidden` 元素的内容也会被拍进快照，玻璃在倾斜或旋转的页面上会显现屏幕上不存在的元素；升级后不再出现，排查"玻璃里多出看不见的内容"时先核对版本。

---

## `tinted` 玻璃退化与 `clear` 发灰规律

### 1. 为什么 `tinted` 按钮突然失去玻璃效果（`unpaintable`）？

查看 `glass-layer.tsx`：当 `material="tinted"` 的宿主元素命中以下任意条件时，`unpaintable` 判定会将玻璃引擎关闭，仅渲染原本的 DOM CSS 样式：

1. 元素设置了除 `'none'` 外的 `backgroundImage`（如使用了 `bg-gradient-to-r` 等 CSS 渐变背景）。
2. 元素设置了非实线边框样式（`borderStyle` 不为 `'solid'` / `'none'`）。
3. 元素填充颜色几乎完全透明，且没有可见实线边框。

- **修复**：给 `tinted` 玻璃按钮换色时只用纯色填充与文字对比类，例如 `className="bg-blue-600 text-white"`，或通过 `optics={{ tintColor: '#...', ... }}` 控制着墨。

### 2. 为什么 `clear` 按钮在白底/灰底上显得脏灰发暗？

- `clear` 玻璃的视觉依据来自背景中透射出的颜色折射与色散。如果它背后是一整块全白/深黑/单色纯背景，物理折射采样不到变化，看起来就会像一块暗淡的灰色胶囊。
- **修复**：若当前设计下按钮必须位于素色背景之上，优先使用 `material="tinted"`；或为其下方增加背景插画、网格纹理与色块层次。

---

## 降级机制：永远不要手写兼容包装

源码内部已经把以下四种情况的兜底行为闭环实现：

1. **WebGL2 不可用**：弹出层、层、滑块均退回高半透明白/深色底叠加原生 CSS `backdrop-filter: blur(...)`，交互与阴影正常保持。
2. **首帧绘制完成前 / SSR**：服务端与首帧输出可读性完整的基础结构，不会出现空框闪屏或水合结构不匹配。
3. **`prefers-reduced-motion: reduce`**：弹簧物理步进自动冻结，跑马灯、`GlassActionButton` / `GlassSlideToConfirm` 流光、页面波浪/聚集效果降级为直接淡入或立即就位。
4. **背景对比度变化**：`clear` 宿主节点会自动感知底图亮度并在元素上写入 `data-glass-tone="light" | "dark"` 切换字色。

> 切勿自己写 `if (!webglSupported) return <Fallback />` 或手动读取 `window.matchMedia('(prefers-reduced-motion: reduce)')` 切走组件树，这不仅破坏无障碍语义与交互连贯，还容易造成服务端与客户端水合差异。

---

## 故障排查矩阵

| 现象 | 常见原因 | 解决方案 |
| --- | --- | --- |
| 报错找不到组件或 `Module has no exported member 'RangeSlider'` | 尝试从 `@/components/liquid-glass` 导入未重导出的子模块，或单组件安装无 `index.ts` | 改用完整子文件导入（如 `@/components/liquid-glass/controls/RangeSlider`、`@/components/liquid-glass/glass-input`） |
| 安装/运行时报缺少 `@ui-sdk/react` 或行为异常 | 手动拷贝源码漏装底层包，或装了不匹配版本 | 安装与注册表一致的 `@ui-sdk/core@0.1.0-beta.13` 与 `@ui-sdk/react@0.1.0-beta.13` |
| 并列放置的两个按钮边缘连成一团甚至粘连闪烁 | 按钮间距不足 `8px`（落入 `<= 6px` 的 Cohesion 捕获半径） | 增加容器 `gap-2`（至少 8px）；若本就要联合为一整条工具栏，改用 `GlassButtonGroup` |
| `GlassButtonGroup` 内部排版崩坏、触发双重玻璃边框 | 在 `GlassButtonGroup` 中错误放入了 `<GlassButton>` | 组内只允许放 `<GlassButtonGroupItem>`、`Separator` 与 `Text` |
| `GlassInputError` 出现时把下方紧贴的按钮盖住 | 错误提示默认高为 `0` 浮出；容器未为错误气泡留位或通知相邻玻璃 | 使用 `onShownChange` 为输入区追加底部外边距（如 `mb-9`），并对公共外层调用 `followGlass(container)` |
| `GlassAccordion`（`tiles`）展开高度错乱、动画卡顿或边角抽搐 | 在 `GlassAccordionItem` 上加了固定 `h-*` / `my-*` / `rounded-*`，或套了 `GlassAccordionList` | 移除 `GlassAccordionItem` 上的外边距/高度/圆角类；`tiles` 下直接列 `Item`，不包 `List` |
| 清晰玻璃里的背景图片/渐变突然不见（变成空白底色） | 背景图来自无 CORS 头的第三方域名，或底图用了 `conic-gradient`/`mask`/`::before` | 将背景图片放到同源静态资源或开启 CORS，避免在清晰玻璃的正下方依赖未支持的伪元素效果 |
| `GlassDialog` 内部列表太长把圆角裁剪出界或整卡无法滚动 | 直接给 `GlassDialogContent` 加了 `overflow-y-auto` 或超出高度限制 | 将 `overflow-y-auto` 与 `min-h-0` 下放到 `GlassDialogContent` 内的子包装元素上 |
| 按钮上的 SVG 图标大小不一或溢出 | 在图标 `<svg>` 上手动写了 `size-5` / `w-6` | 移除图标手动宽高，交由 `GlassButton` / `GlassButtonGroupItem` 的 `[&_svg]` 规则统一控制 |
