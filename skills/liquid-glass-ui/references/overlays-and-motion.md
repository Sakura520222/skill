# 弹层、通知、转场与底层原语

> 覆盖下拉选择、命令/上下文菜单、气泡浮层、对话框、手风琴、堆叠通知、页面波浪转场，以及 `GlassLayer`、`GlassPopup`、`gatherPage` 等底层构建块。

## 导入路径总览

以下组件均**未从 `@/components/liquid-glass`（`index.ts`）重导出**，必须直接从对应模块路径导入（底层原语 `GlassLayer`、`GlassPopup*`、`GlassLens`、`setGlassTempo` 可从主入口导出）：

| 组件 / 原语 | 精确导入路径 | 核心配套导出 |
| --- | --- | --- |
| `GlassSelect` | `@/components/liquid-glass/glass-select` | `GlassSelectOption` |
| `GlassDropdownMenu*` | `@/components/liquid-glass/glass-dropdown-menu` | `Trigger`、`Content`、`Item`、`Separator` |
| `GlassPopover*` | `@/components/liquid-glass/glass-popover` | `Trigger`、`Content`、`Title`、`Description`、`Close` |
| `GlassMenu*` | `@/components/liquid-glass/glass-menu` | `Trigger`、`Content`、`Item`、`CheckboxItem`、`Radio*`、`Sub*` 等 |
| `GlassDialog*` | `@/components/liquid-glass/glass-dialog` | `Trigger`、`Content`、`Icon`、`Title`、`Description`、`Footer`、`Close`、`createDialogController`、`createAlertDialogController`、`createConfirm` |
| `GlassAccordion*` | `@/components/liquid-glass/glass-accordion` | `List`、`Item`、`Trigger`、`Content`、`Previous`、`Next`、`Close`、`createAccordionController` |
| `GlassToaster` / `toast` | `@/components/liquid-glass/glass-toast` | `GlassToast*`、`createToaster`、`GlassToastData`、`HAZE`、`ARRIVE`、`LEAVE` |
| `sweepPage` | `@/components/liquid-glass/glass-sweep` | `sweepFrom`、`warmSweep`、`pullPage`、`SWEEP`、`SWEEP_CSS` |
| `gatherPage` / `leanPage` | `@/components/liquid-glass/glass-gather` | `warmLean`、`canGather`、`GATHER` |
| `GlassLayer` / `GlassPopup` | `@/components/liquid-glass` | `GlassStyles`、`GlassSwap`、`GlassReveal`、`followGlass`、`useGlassPopup` |

---

## 下拉、菜单与气泡浮层

四个浮层组件均由 `GlassPopup` 引擎把触发器与面板融合成统一玻璃体（支持 `morph`、`stretch`、`grow` 动画，底层由 `@ui-sdk/react` 管理焦点与键盘导航）。

### GlassSelect（Stretch）

- **导入**：`@/components/liquid-glass/glass-select`
- **Props**：`label: ReactNode`（必填）、`options: GlassSelectOption[]`（`{ value, label, disabled? }`）、`value` / `defaultValue`、`onValueChange`、`placeholder`、`disabled`、`name`、`tempo`、`className`。
- 控件固定行高为 `48px`，触发后从原位置拉出选项清单并保持一致宽度或自动适配；`3.4.25` 起较长的选项列表会更早进入滚动，不再无限撑高。

### GlassDropdownMenu（Open）与按钮组挂载

- **导入**：`@/components/liquid-glass/glass-dropdown-menu`
- **根 Props**：`over?: 'center' | 'edge'`、`from?: 'top' | 'bottom'`（默认 `'top'`）、`tempo?: GlassTempo`，外加 UI SDK `MenuProps`。
- **子组件**：`GlassDropdownMenuTrigger`（`asChild = false`）、`GlassDropdownMenuContent`（`align = 'center'`、`sideOffset`）、`GlassDropdownMenuItem`、`GlassDropdownMenuSeparator`。
- **从按钮组伸出整个菜单**：将 `GlassButtonGroup` 放在 `GlassDropdownMenu` 内部，并在其中一个 `GlassButtonGroupItem` 上使用 `<GlassDropdownMenuTrigger asChild>`；`GlassPopupContext` 会自动识别整组为锚点，使菜单从整个工具栏长出。

### GlassPopover（Unfold）

- **导入**：`@/components/liquid-glass/glass-popover`
- **特性与规则**：
  - 打开浮层时**原触发按钮会隐藏并变形为浮层面板**。
  - **必须提供显式关闭途径**：在 `GlassPopoverContent` 内放置 `<GlassPopoverClose>`，或允许按压外部关闭，不要把用户困在无关闭入口的浮层中。
  - `GlassPopoverContent` 默认 `over = 'center'`、`side = 'bottom'`、`align = 'center'`；除非需要手动微调，不要传自定义 `sideOffset` 以免破坏定位覆盖。
  - `GlassPopoverClose` 支持 `variant?: 'quiet' | 'solid'`（默认 `'quiet'`）。

### GlassMenu（Grow）

- **导入**：`@/components/liquid-glass/glass-menu`
- 触发钮同样在打开后融为菜单主体。`GlassMenuContent` 默认 `side = 'bottom'`、`align = 'start'`、`sideOffset = 8`；子菜单 `GlassMenuSubContent` 默认 `sideOffset = 14`、`alignOffset = -6`。`3.4.6` 起打开动画按 iOS 26 菜单的方式带速度感：面板朝其方位掷出、略微越过再落回。
- 同样支持放入 `GlassButtonGroup` 内以 `<GlassMenuTrigger asChild>` 挂载在 `GlassButtonGroupItem` 上。
- 完整支持：`GlassMenuCheckboxItem`、`GlassMenuRadioGroup` + `GlassMenuRadioItem`、`GlassMenuGroup` + `GlassMenuLabel`、`GlassMenuShortcut`、`GlassMenuSeparator`、`GlassMenuSub` + `GlassMenuSubTrigger` + `GlassMenuSubContent`。

---

## GlassDialog（Rise）

导入自 `@/components/liquid-glass/glass-dialog`。支持一般对话框（默认）与严格确认型 Alert（`alert={true}`）。

| 组件 / 函数 | 关键 Props 与默认 | 说明 |
| --- | --- | --- |
| `GlassDialog` | `alert?: boolean` | 设为 `true` 时切为 `@ui-sdk/react/alert-dialog`（默认宽度 `20rem`、焦点落在首关闭按钮、点击遮罩不自动关闭） |
| `GlassDialogTrigger` | `asChild = false`、`material`、`size`、`icon`、`tint`、`pull` | 自带玻璃按钮样式或透过 `asChild` 绑定自定义触发器 |
| `GlassDialogContent` | `dim = 0.3`、`tint = 0.6`、`blur = 10.25`、`optics`、`inline = false` | 玻璃主体容器；**不要把 `GlassDialogContent` 本身设为滚动容器** |
| `GlassDialogIcon` / `Title` / `Description` | `className` | 居中图标、标题与描述文本 |
| `GlassDialogFooter` | `stack?: boolean` | 操作按钮栏，窄幅警告或三按钮可配合 `stack` 纵向排布 |
| `GlassDialogClose` | `variant = 'quiet'` (`'quiet' \| 'solid' \| 'destructive'`) | 关闭/确认操作按钮 |
| 控制器 | `createDialogController`、`createAlertDialogController`、`createConfirm` | 重导出自 `@ui-sdk/react`，支持命令式打开/确认弹窗 |

### Apple HIG 弹窗内容与滚动规则

- **按钮顺序与语义**：取消类按钮（默认 `variant="quiet"`）放第一位或最左，主确认按钮放最后一位并设 `variant="solid"`。
- **`destructive` 的准确用途**：`variant="destructive"`（柔光胶囊上的红字样式）仅在“用户未主动请求销毁的数据损失”（例如关闭未保存窗口时的“不保存 / Discard Changes”）中使用；用户自己明确发起的“清空废纸篓 / 删除项目”确认，确认按钮依然使用 `variant="solid"`。
- **滚动容器放置**：弹窗内容较多需要滚动时，切勿直接给 `GlassDialogContent` 加 `overflow-y-auto`（会破坏外框透镜裁剪与阴影），而是在内部包裹一个带 `min-h-0 overflow-y-auto` 的子盒子。

---

## GlassAccordion（Expand / Part）

导入自 `@/components/liquid-glass/glass-accordion`。提供两种物理形态：`pills`（逐条展开成卡片）与 `tiles`（物理分裂砖块，受控高度与上下间距由 `engine.drive` 在每帧同步驱动）。

| Props / 子组件 | 默认与签名 | 说明 |
| --- | --- | --- |
| `GlassAccordion` | `variant = 'pills'` (`'pills' \| 'tiles'`)、`bounce = true`、`tint = 0.6`、`blur = 10.25`、`optics`、`tempo`、`controller` | `value` 与 `defaultValue` 为 `string[]`（来自 UI SDK Accordion）；`tempo="quick"` 切换至约 250–300ms 紧凑节奏 |
| `GlassAccordionList` | — | **`pills` 变体专用容器** |
| `GlassAccordionItem` | `value: string` | **绝对禁止在 `GlassAccordionItem` 上手写高度、margin 或圆角类名**（动画帧会实时覆写这些属性以驱动物理分离） |
| `GlassAccordionTrigger` / `Content` | — | 折叠标题栏与展开区面板 |
| `Previous` / `Next` / `Close` | — | **仅供 `pills` 变体使用** |

> **`tiles` 变体结构铁律**：不要套 `GlassAccordionList`，也不要在面板内放 `GlassAccordionPrevious` / `Next` / `Close` 按钮；将 `GlassAccordionItem` 作为 `GlassAccordion` 的直接子元素排列即可。

---

## GlassToaster 与 toast（Arrive）

导入自 `@/components/liquid-glass/glass-toast`。全应用**只需在根节点附近挂载一次 `<GlassToaster />`**，之后在任意业务模块或事件处理中调用 `toast()` 即可：

- **主要 Props**：`gather = true`（新通知到达时轻微向通知角牵引页面玻璃透镜，基于 `gatherPage` DOM 快照）、`offset = 16`、`side = 'top'`（`'top' | 'bottom'`）、`align = 'end'`、`title`、`labels?: { less?: string; clear?: string }`（多条叠放展开成列表时头部标签与折叠/清除文案）、`expanded = false`、`tint = 0.6`、`blur = 10.25`、`optics`、`toaster`。
- **单点通知约定（`useOneStand`）**：页面多个位置存在不同 `Toaster` 实例且位于不同方位时，一旦新通知出现在某处，其余位置的现有队列会自动收起。
- 默认可直接渲染内置 `GlassToast`，也可通过 `children={(toast, item) => ...}` 组合 `GlassToast`、`GlassToastTitle`、`GlassToastDescription`、`GlassToastAction`、`GlassToastClose`。

---

## sweepPage 与全屏转场（Turn）

导入自 `@/components/liquid-glass/glass-sweep`（或经 `GlassActionButton` 的 `sweep` prop 触发）。利用 View Transitions API 与极光波浪 WebGL2 着色器切分新旧页面，在极光浪峰后完成界面过渡。`3.4.9` 起波浪对浅色页面自动使用更亮的着色（深色页仍为偏暗的调子）；`3.4.10` 起离开的光带会先聚拢再扫出，等待动作完成期间页面不再保持前倾，只在成功时短暂向波浪出发侧倾入。

```tsx
import { sweepPage, sweepFrom } from '@/components/liquid-glass/glass-sweep'

const ran = sweepPage({
  ...sweepFrom(buttonEl, 'top'), // 读取按钮位置、避让参考 keep/under、span 等几何参数
  work: saveChanges(),
  change: () => setPage('done'),
})
// WebGL2 / View Transitions 不支持或开启系统减动效时 sweepPage 返回 false
if (!ran) {
  await saveChanges()
  setPage('done')
}
```

- **克制原则**：整套应用建议仅在**唯一一个核心转场动作**上启用 `sweepPage`（如向导完成、主题切换或主确认页转场），不可滥用。
- **关键辅助函数与常量**：
  - `sweepFrom(control, from = 'top')`：从触发 DOM 节点自动提取 `at`、`keep`、`under`、`span`、`above`、`from`；`from` 支持 `'top' | 'bottom' | 'left' | 'right' | 'center'`。
  - `warmSweep(control?, from?)`：提前预热桌面快照，悬停或按压前即可调用，返回清理函数。
  - `pullPage(slider, from?)`：绑定在滑动条/手势控件上的跟手牵引预览与释放切屏，返回清理函数。
  - `SWEEP`：公开常量配置（含默认 `look: 'wave'`、`from: 'top'`、`gather: 1500`、`warm: 3000`、`palette` 等），可通过 `tune: Partial<typeof SWEEP>` 对单次转场微调。

---

## 底层光学与交互原语

用于基于现有业务 DOM 或第三方无障碍组件（如 Radix Tabs）自建液体玻璃容器：

### GlassLayer 与 GlassOptics

从 `@/components/liquid-glass` 导入。必须置于具有 `position: relative`（或非 `static`）的宿主元素第一子元素位置；父节点圆角由 `GlassLayer` 自动读取测量。

- **`GlassLayerProps`**：`material = 'clear' | 'tinted'`、`droplet = 'none' | 'apart' | 'merged'`、`tint = 0.6`、`blur = 0`、`backdrop`（背景采集器选择器，通常省略默认 `document.body`）、`live = false`（仅背景是视频/持续动效时设为 `true`）、`slack`（`0` 或 `{ x, y, fixedWidth }`，控制内容变换随动松弛度）、`except`、`trigger`、`disabled = false`、`swell = true`、`pulse`、`pulseHold`、`pull = true`、`restHeight`、`optics?: GlassOptics`。
- **`GlassOptics` 常见光学项**：
  - 色彩与边框：`tintColor`、`borderColor`、`borderAlpha`、`borderWidth`、`outlineColor`、`outlineAlpha`、`outlineWidth`、`dark?: { tint?, tintColor?, borderColor?, borderAlpha?, outlineColor?, outlineAlpha? }`。`3.2.12` 起玻璃边框按页面实际的绘制方式一次只显示一侧，与 DOM 边框渲染一致
  - 折射与边缘：`bendMode?: 'edge' | 'radial' | 'bezel'`、`bendDepth`、`bendCurve`、`refraction`、`dispersion`、`magnify`、`zoom`
  - 磨砂与反射：`frostMix`、`frostEdge`、`saturation`、`clearBlur`、`clearBlurEdge`、`rimShine`、`light`、`rim`、`rimWidth`、`bevel`、`fresnel`、`inner`、`reflection`、`caustic`、`mirror`、`cursorLight`
  - 阴影：`shadow`、`shadowSoftness`、`shadowOffset`、`shadowFlush`

### 其余同步与辅助导出

- `lightGlass(host)`：手动在无指针按压时点亮指定宿主节点的玻璃脉冲（例如键盘或程序触发变更完成后）。
- `GlassSwap` / `GlassReveal`（与 `GLASS_REVEAL` 缓动类）：文字与图标原地虚化柔和交替而不硬跳尺寸；配合 `--glass-open: 1` 使用。
- `followGlass(root)`：当外部动画、校验提示或折叠布局移动了同屏相邻玻璃控件，对其公共父容器调用 `followGlass(container)` 让其他玻璃重新定位折射区域。
- `GlassStyles`：单独使用底层逻辑或自定义容器时手动注入全局核心 CSS 规则（高频使用高层组件时已自动挂载）。
- `GlassPopup` 原语：`useGlassPopup({ matchWidth, opening, from, tempo })` 返回 `popup` 句柄，触发器内部首位放 `<GlassPopupAnchor popup={popup} />`，浮层内部首位放 `<GlassPopupSurface popup={popup} />`；定位辅助常量 `OVER_CENTER` 与 `OVER_EDGE` 通过 CSS `transform` 对齐锚点，文字逐字回归可用 `<GlassPopupText>`。
- `gatherPage` / `leanPage` / `warmLean`（`glass-gather.ts`）：按向指定视口坐标聚集与波纹形变页面的底层快照工具，`canGather()` 检测当前 WebGL2 支持。
