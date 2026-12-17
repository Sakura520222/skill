# 交互控件、表单与输入组件

> 覆盖按钮、状态操作、选项卡、微章、滑块解锁、卡片、按钮组、WebGL2 原生画布表单控件、输入框、全局搜索、轮播浏览与数字滚轮。

## 目录与导入路径速查

| 组件 | 从 `@/components/liquid-glass` 导出？ | 推荐单独文件路径（单装可用） |
| --- | --- | --- |
| `GlassButton` | 是 | `@/components/liquid-glass/glass-button` |
| `GlassActionButton` | 是 | `@/components/liquid-glass/glass-action-button` |
| `GlassTabs`、`GlassLens` | 是 | `@/components/liquid-glass/glass-tabs`、`glass-lens` |
| `GlassBadge` | 是 | `@/components/liquid-glass/glass-badge` |
| `GlassSlideToConfirm` | 是 | `@/components/liquid-glass/glass-slide-to-confirm` |
| `GlassCard` | 是 | `@/components/liquid-glass/glass-card` |
| `GlassButtonGroup*` | 是 | `@/components/liquid-glass/glass-button-group` |
| `GlassCounter` | 是 | `@/components/liquid-glass/glass-counter` |
| `RangeSlider` | **否** | `@/components/liquid-glass/controls/RangeSlider` |
| `Switch` | **否** | `@/components/liquid-glass/controls/Switch` |
| `Checkbox`、`useGlassCap` | **否** | `@/components/liquid-glass/controls/Checkbox` |
| `GlassInput`、`GlassInputError` | **否** | `@/components/liquid-glass/glass-input` |
| `GlassSearch` | **否** | `@/components/liquid-glass/glass-search` |
| `GlassCarousel*` | **否** | `@/components/liquid-glass/glass-carousel` |

---

## GlassButton（Press）

普通玻璃按压按钮，支持仅图标、图文混排以及通过 `asChild` 渲染为 `<a>` 或路由 `<Link>`。

| Prop | 类型与可选项 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `material` | `'clear' \| 'tinted'` | `'clear'` | 清晰透镜适合多彩/纹理背景；纯色画布或彩色主按钮用 `'tinted'` |
| `size` | `'sm' \| 'md' \| 'lg' \| 'xl'` | `'md'` | 高度与内边距，常见工具栏配 `'sm'` (32px) 或 `'md'` (40px) |
| `icon` | `ReactNode` | — | 按钮图标；传 `'icon'` 时切勿手动设定 SVG 宽高 |
| `iconPosition` | `'start' \| 'end'` | `'end'` | 图标位于文字前还是后 |
| `tint` | `number` | 见材质默认 | 表面着墨强度（`0`–`1`） |
| `pull` | `boolean` | `true` | 是否启用指针粘滞与拖拽变形 |
| `asChild` | `boolean` | `false` | 组合到唯一子元素（如 `<a href="...">`）上 |
| `tempo` | `'default' \| 'quick'` | 跟随全局 | 覆盖按压发光/回弹速度 |

> 仅传 `icon` 不传文字时可配合 `aria-label` 构建正方形图标钮；`tinted` 按钮设背景色请使用纯色 Tailwind 类（例如 `bg-blue-600 text-white`），不要使用 `bg-gradient-*`。

---

## GlassActionButton（Merge）

右侧附带独立玻璃水滴的提交按钮；按下时水滴合入主体进入 `pending`，动作完成后显示结果，可选自动分离复位或触发全屏波浪切屏（`sweep`）。

| Prop | 类型与可选项 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `children` | `ReactNode` | **必填** | 空闲态文案（同时作为可访问名称） |
| `onAction` | `() => unknown` | **必填** | 点击回调；返回 Promise 时按钮维持加载态直至完成 |
| `onActionError` | `(error: unknown) => void` | — | 抛出或 reject 时的错误钩子；按钮自动退回空闲态 |
| `pendingLabel` | `ReactNode` | 同 `children` | 等待态显示文本 |
| `successLabel` | `ReactNode` | 同 `children` | 成功态显示文本 |
| `errorLabel` | `ReactNode` | 同 `children` | 失败后暂留提示，直至下次按压重置 |
| `resetAfter` | `number` | `0` | 成功后自动拆开水滴并复位的毫秒数；`0` 表示保持融合 |
| `resetKey` | `unknown` | — | 数值变化时立即复位，且丢弃进行中异步结果 |
| `icon` | `ReactNode` | 右箭头 | 独立水滴内部图标 |
| `sweep` | `boolean \| GlassActionSweep` | `false` | 成功后跨屏光带/波浪切屏；传 `{ change, from, colors, tune }` 可在波浪扫过时切换路由或状态。`3.4.10` 起等待期间页面不再持续前倾，成功时才向波浪出发侧轻微倾入，光带先聚拢再扫过 |
| `material` / `size` / `tint` | 同按钮（`size` 含 `'sm' \| 'md' \| 'lg'`） | `'clear'` / `'md'` | 不含 `'xl'` |

- `GlassActionSweep.change` 会在浏览器 View Transition 中执行：若为同步状态变更或路由跳转，需保证 `change()` 返回或 resolve 时新视图已经渲染完毕。

---

## GlassTabs（Travel）与 GlassLens

带实时折射/高亮透镜移动的分段选项卡，基于 `@ui-sdk/react/segmented-control`。

| Prop | 类型与可选项 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `options` | `readonly GlassTabOption<T>[]` | **必填** | 每项含 `{ value, label, icon?, 'aria-label'? }` |
| `value` | `T \| null` | **必填** | 受控选中项 |
| `onValueChange` | `(value: T) => void` | **必填** | 变更回调 |
| `aria-label` | `string` | **必填** | 选项卡组无障碍名称 |
| `name` | `string` | — | 表单提交字段名 |
| `size` | `'sm' \| 'md' \| 'lg'` | `'md'` | 高度规格，标准工具行使用 `'md'` (40px) 或 `'lg'` (48px) |
| `highlightClassName` | `string` | `'bg-white dark:bg-neutral-700'` | 选中态静态胶囊样式（仅在透镜未拖拽/静态停留时衬底） |

- 若需自定义 Tab 结构（如结合第三方 Tabs / Radiogroup），只需单独挂载 `<GlassLens value={activeValue} disabled={disabled} />` 作为移动透镜层，并为其子项标注相同的 `data-glass-lens` 匹配值即可。

---

## GlassBadge（Flow）与 GlassCard（Hold）

- **`GlassBadge`**：胶囊微章，仅接受 **`children: string`**，**严格只放单个词或简短数字标签**（文本长过槽宽时会启用跑马灯流速 `speed`，默认 `0.4`；过长会截断/循环破坏辨识）。支持 `dotColor?: string`（前导小圆点色）、`tint?: number`（默认 `0.82`）。
- **`GlassCard`**：纯玻璃容器组件，可配 `material`（默认 `'clear'`）、`tint`（默认模块内 `0.85`）、`blur`（默认 `3`）、`live`（`false`；下方若持续有视频/动画流动再开 `live` 以实时采样）、`optics?: GlassOptics`。

---

## GlassSlideToConfirm（Drag）

向右拖拽玻璃滑块触发不可逆确认（解锁、支付、危险提交），松手阈值未达时弹性回弹。

| Prop | 类型与可选项 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `children` | `string` | **必填** | 空闲提示文本（仅纯字符串，受流光动画裁剪） |
| `onConfirm` | `() => unknown` | **必填** | 拖过阈值触发，返回 Promise 自动保持加载态 |
| `onConfirmError` | `(error: unknown) => void` | — | 失败钩子；自动回到初始位与可重试提示 |
| `pendingLabel` / `successLabel` / `errorLabel` | `string` | — | 各阶段状态文案 |
| `threshold` | `number` | `0.9` | 触发确认所需滑动比例（`0`–`1`） |
| `resetAfter` | `number` | `0` | 成功后自动回弹复位的毫秒数；`0` 表示停留完成态 |
| `hint` / `shimmer` | `boolean` / `boolean` | `true` / `true` | `hint` 在未滑动时轻晃提示；`shimmer` 为轨道光波流扫 |
| `size` | `'sm' \| 'md' \| 'lg' \| 'xl'` | `'md'` | `'sm'` 为 40px 高，`'md'` 为 48px 高 |
| `fill` / `fillClassName` | `boolean` / `string` | `true` / `'bg-[#3291FF] text-white'` | 随滑块展开的轨道染色填充层 |
| `mirror` | `boolean` | `false` | 启用玻璃滑块内强镜面反射高亮 |

---

## GlassButtonGroup（Share）

多个关联操作共享同一整块液体玻璃，内部包含分隔线与文字说明槽位，且可包裹 `GlassDropdownMenu` 或 `GlassMenu` 使其浮层从整个按钮组长出。

| 导出组件 | 关键 Props 与默认 | 说明 |
| --- | --- | --- |
| `GlassButtonGroup` | `orientation = 'horizontal'`、`size = 'md'`（`'sm' \| 'md' \| 'lg'`）、`material = 'tinted'`、`tint`、`disabled`、`loop`、`tempo` | 主容器；按钮组默认 `'tinted'` |
| `GlassButtonGroupItem` | `asChild = false`、`reveal?: string`、`className` | **每个可点击项必须是它**；**严禁在组内嵌套 `<GlassButton>`** |
| `GlassButtonGroupSeparator` | `className` | 组内纵向或横向分割细线 |
| `GlassButtonGroupText` | `children`、`className` | 静态信息槽，支持作为提示文本或计数标签 |

- **`reveal` 自适应收展词**：给纯图标 `GlassButtonGroupItem` 传入 `reveal="Filter"` 后，默认仅显示图标，悬停/聚焦或设置 `style={{ '--glass-open': 1 }}`（如搭配 `sm:[--glass-open:1]` 响应断点）时丝滑展开单词，组宽与玻璃光圈同步自适应平滑扩展。

---

## WebGL2 原生画布表单控件（`controls/*`）

`RangeSlider`、`Switch`、`Checkbox` 直接运行于独立 WebGL2 画布引擎，各自内部由 `@ui-sdk/react` 驱动键盘、表单 `name`、标签与 `aria-*`，**未从 `index.ts` 重导出**。

### RangeSlider

| Prop | 默认值 | 说明 |
| --- | --- | --- |
| `value` / `onChange` | `50` / — | 数值与变更回调（传 `value` 时受控同步，省略时支持局部状态演示） |
| `min` / `max` / `step` | `0` / `100` / `1` | 数值区间与步进；`3.4.19` 起拖动拇指与方向键走同一套步进 |
| `label` / `name` | `'Volume'` / — | 可见及无障碍标签与表单字段名 |
| `size` | `'md'` (`'sm' \| 'md' \| 'lg' \| 'xl'`) | 尺寸等级 |
| `startIcon` / `endIcon` | `'none'` / `'none'` | `IconName`（见 `setup.md` 内置 13 图标） |
| `showValue` | `true` | 是否展示当前值读数；读数由 `GlassCounter`（`follow` 模式）按数字滚轮方式滚动到新值 |
| `lensScale` | `1` | 按住时放大透镜的缩放倍率，有下限（透镜不会矮于静止拇指）；调小可让持有的透镜更收敛 |
| `theme` / `color` | 跟随页面 / 主题 accent | `'light' \| 'dark'` 局部覆盖与高亮强调色 |
| 光学参数 | `restFrost = 1`、`refraction = 37`、`dispersion = 0.12`、`rimIntensity = 0.55`、`magnification = 0` | 物理玻璃精细参数，通常保持默认 |
| 动效参数 | `motionStretch = 3`、`motionSmoothing = 30`、`pressSpeed = PRESS.omega`、`pressBounce = 1 - PRESS.zeta` | 形变伸展与按压弹簧阻尼参数 |

### Switch & Checkbox

- **`Switch`**：`checked`（默认 `false`）、`onChange`、`label`（默认 `'Notifications'`）、`description`、`size`（`'sm' | 'md' | 'lg'`，默认 `'md'`）、`labelSide`（`'left' | 'right'`，默认 `'right'`）、`disabled`、`name`、`theme`、`color`、`lensScale`（`1.55`）、`refraction`（`26`）、`knobBounce`（`0.3`）。
- **`Checkbox`**：`checked`（默认 `true`）、`onChange`、`label`（默认 `'Remember this device'`）、`description`、`shape`（`'rounded' | 'circle'`，默认 `'rounded'`）、`size`（`'sm' | 'md' | 'lg'`，默认 `'md'`）、`disabled`、`name`、`theme`、`color`、`swell`（`1.18`）。另有底层 hook `useGlassCap` 可用于自绘勾形玻璃开关盖帽。

---

## GlassInput & GlassInputError（Type，v3.1.0+）

导入自 `@/components/liquid-glass/glass-input`。与表单校验配合时，**使用 `@ui-sdk/react/field` 的 `Field` 与 `FieldLabel` 包裹**，`GlassInputError` 挂载在同一个 `Field` 内实现玻璃气泡错误提示：

```tsx
import { Field, FieldLabel } from '@ui-sdk/react/field'
import { GlassInput, GlassInputError } from '@/components/liquid-glass/glass-input'

<Field className="w-72">
  <FieldLabel className="mb-1.5 block text-sm font-medium">邮箱</FieldLabel>
  <GlassInput type="email" name="email" placeholder="you@example.com" required />
  <GlassInputError match="valueMissing">请输入邮箱地址</GlassInputError>
  <GlassInputError match="typeMismatch">邮箱格式不正确</GlassInputError>
</Field>
```

| 组件 | 关键 Props 与默认 | 说明 |
| --- | --- | --- |
| `GlassInput` | `size = 'md'` (`'sm' \| 'md' \| 'lg'`)、`start`、`end`、`clearable = true`、`clearLabel = 'Clear'`、`shake = true`、`material = 'clear'`、`tint = 0.74`、`blur = 3.5`、`optics`、`inputClassName` | 输入时带聚焦光晕；内置清除钮；支持受控 `value`/`onValueChange` 或 `defaultValue`；校验失败默认触发 `INPUT_SHAKE`（200ms 轻抖） |
| `GlassInputError` | `match`（透传 UI SDK `FieldError` 规则）、`hideAfter = 2000`（来自 `INPUT_ERROR.hideAfter`，设为 `0` 常驻）、`onShownChange` | 默认以 `h-0` 悬浮气泡方式展示，不把下方表单推开；若相邻按钮会在窄屏被遮挡，可用 `onShownChange` 动态加 `mb-9` 并对父容器调用 `followGlass` 让相邻玻璃同步让位 |

---

## GlassSearch（Find）

导入自 `@/components/liquid-glass/glass-search`。内建多层命令检索（`Command`）：聚焦或输入时顶部弹出玻璃列表，支持分类水滴切换、异步请求中断（`AbortSignal`）、字首补全与自定义点击处理。

| Prop / 类型 | 默认值 / 结构 | 说明 |
| --- | --- | --- |
| `layers` | `GlassSearchLayer[]` (**必填**) | 每层：`{ value, label, icon, items?, search?: (query, signal) => Promise<GlassSearchItem[]> }`；每项：`{ value, label, description?, icon?, keywords?, disabled? }` |
| `label` / `placeholder` | `string` (**必填**) / — | `label` 为无障碍名称；超宽长占位符会在闲置时平滑跑马灯滚动 |
| `onAction` | `(item, layer) => unknown` | 选中回车或点击触发 |
| `defaultLayer` / `onLayerChange` | `null` / — | 初始聚焦的图层名与切换回调 |
| `layersAfter` | `2000` | 闲置多长时间（ms）后在右侧拆出层水滴按钮 |
| `arrive` | `false` | 控制图标入场缩放效果开关 |
| `empty` / `limit` | `'No results'` / `50` | 无结果文案与最多渲染结果条数 |
| `material` / `tint` / `blur` / `tempo` | `'clear'` / `0.74` / `3.5` / 跟随全局 | 同 `GlassLayer`；支持 `optics` 覆盖 |

- 若要缩短打开/收回速度，设 `tempo="quick"` 会自动切到预设常量 `SEARCH_QUICK`（打开 row 250ms、关闭 200ms），标准模式采用 `SEARCH`。`3.4.22` 起一次较慢的异步搜索结果不会污染随后发起的新搜索；`3.4.24` 调整了输入框下划线跟随最后一个字符的表现。

## GlassCounter（Roll）

`3.4.7` 新增，从根 `index.ts` 或 `@/components/liquid-glass/glass-counter` 导入。数字的每一位在 0–9 竖鼓上滚动到新值；它不是玻璃组件，无 npm 依赖，替代此前演示里 `@number-flow/react` 的角色（上游依赖已移除 number-flow）。

```tsx
import { GlassCounter } from '@/components/liquid-glass'

<GlassCounter value={distance[range]} locales="en-US" />
```

| Prop | 类型 / 默认 | 说明 |
| --- | --- | --- |
| `value` | `number`（**必填**） | 展示的数值；格式化用 `Intl.NumberFormat` |
| `follow` | `boolean` / `false` | `true` 时鼓轮按数值增减方向转动（滑块读数场景）；默认始终向前滚 |
| `locales` / `format` | `Intl.LocalesArgument` / `Intl.NumberFormatOptions` | 数字格式与语言区域 |
| `className` | `string` | 布局与排版样式；建议配合 `tabular-nums` |

数字在页面上先静态渲染再接管，SSR 首屏无闪烁；系统开启减弱动效时直接跳到新值。`RangeSlider` 的 `showValue` 读数内部就是 `GlassCounter`（`follow` 模式）。

## GlassCarousel（Browse）

`3.4.0` 新增，从 `@/components/liquid-glass/glass-carousel` 子路径导入，**不在根 `index.ts` 导出，也不在 Registry `liquid-glass.json` 条目内**——只有整目录拷贝源码的安装方式可用。当前滑片居中，两侧邻片依远近缩小变暗；下方是圆点胶囊（当前点为长条）和玻璃前后按钮，`interval` 开启自动播放时再加播放 / 暂停钮，点的长条按片时长填充。

```tsx
import {
  GlassCarousel,
  GlassCarouselSlides,
  GlassCarouselItem,
  GlassCarouselControls,
} from '@/components/liquid-glass/glass-carousel'

<GlassCarousel aria-label="新品">
  <GlassCarouselSlides fade bend>
    <GlassCarouselItem>…</GlassCarouselItem>
    <GlassCarouselItem>…</GlassCarouselItem>
  </GlassCarouselSlides>
  <GlassCarouselControls />
</GlassCarousel>
```

| 组件 | 关键 Props 与默认 | 说明 |
| --- | --- | --- |
| `GlassCarousel` | `orientation = 'horizontal'`、`slideSize`（`min(72cqw, 308px)`，竖排为高 `min(60cqh, 308px)`）、`height = '32rem'`（仅竖排）、`controller`、`interval`（ms，默认 5000）、`defaultPlaying` | 容器；`orientation="vertical"` 时整体转为纵向列，控件分列在两侧；首次可见时播放钮从圆点胶囊末端以水滴方式长出（`CAROUSEL.arrive`） |
| `GlassCarouselSlides` | `fade`（`false`；两端失焦渐隐，可传 `{ edge, blur }`）、`bend`（`false`；两端厚玻璃弯折经过的滑片，可传 `CAROUSEL.bend` 的子集）、`className`、`contentClassName` | 滑片窗口；默认 `rounded-[20px]`、片间距 `gap-4`。触屏端 `3.4.15`–`3.4.18` 逐步收敛：默认朴素端部，需要时显式开 `fade`，玻璃端部在触屏恢复 |
| `GlassCarouselItem` | `children` 或 `({ index, active, inView }) => ReactNode` | 单片内容；函数子级可按状态渲染 |
| `GlassCarouselControls` | `children` 可省 | 默认渲染 播放（有 `interval` 时）+ 圆点 + 前后钮；可自行放入 `GlassCarouselPlay`、`GlassCarouselIndicators`（`count` 供 SSR 首帧、`label` 命名圆点）、`GlassCarouselPrevious`、`GlassCarouselNext`（均为 `material` / `tint` 的圆钮） |

拖拽、惯性轻扫、触控板横滑、方向键和控件都能浏览；验证键盘顺序、自动播放的暂停行为与 `prefers-reduced-motion` 下的表现。

## GlassDateReel（Spin）

`3.2.0` 新增，使用 `@/components/liquid-glass/glass-date-reel` 子路径，不从根 `index.ts` 导入。适合近期预约、提醒或稍后发送等大致已知的日期 / 时间；生日、遥远日期或需要按周历定位时，应选文本日期框或日历。

```tsx
import { GlassDateReel } from '@/components/liquid-glass/glass-date-reel'

<GlassDateReel
  aria-label="提醒时间"
  mode="datetime"
  defaultValue="2026-12-10T09:00"
  minuteStep={5}
  locale="zh-CN"
  hourCycle={24}
/>
```

| Prop | 类型 / 默认 | 说明 |
| --- | --- | --- |
| `mode` | `'datetime' \| 'date' \| 'time'` / `'datetime'` | 日期与时间、仅日期、仅时间 |
| `value` / `defaultValue` | `string \| null` | 对应 ISO 值 `2026-12-10T09:00`、`2026-12-10`、`09:00`，不是 `Date` 对象 |
| `onValueChange` | UI SDK Date Input 回调 | 滚轮落定或键盘修改后触发，不在每帧滚动时提交 |
| `min` / `max` / `unavailable` | ISO 字符串 / DateMatchers | 值边界；`unavailable` 仅日期模式；服务端仍需校验业务可用性 |
| `minuteStep` | `1 \| 5 \| 10 \| 15 \| 30` / `1` | 分钟间隔 |
| `locale` / `hourCycle` | `string` / `12 \| 24` | 默认跟随页面语言的顺序与时钟格式；12 小时制才显示 AM/PM |
| `controller` | `setValue` / `getValue` | 日期用 `@ui-sdk/react/date-input` 的 `createDateInputController()`；`mode="time"` 用 `@ui-sdk/react/time-input` 的 `createTimeInputController()` |
| `intro` | `boolean` / `true` | 首次展示的滚轮入场；减弱动效时直接到目标值并淡入 |
| `name` / `form` / `required` / `disabled` / `readOnly` | 表单属性 | `name` 对应提交的 ISO 字符串；用 Field label、`aria-label` 或 `aria-labelledby` 命名 |

Tab 在分段间移动，方向键、Page Up/Down、Home/End 和数字编辑当前段。触摸操作不会强制弹出键盘。`3.2.3` 修复了 iPhone 滚动时系统选区黑块，以及不刷新页面切换 `<html lang>` 后月份 / 时钟不更新的问题；`3.4.23` 起鼠标滚轮在系统开启减弱动效时也可用。验证区域切换时值保留、边界、只读、键盘与减弱动效。不要将没有时区的字符串自动当作 UTC；按消费项目业务明确时区与存储转换。
