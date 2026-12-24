---
name: liquid-glass-ui
description: "接入与开发基于 WebGL2 的 Liquid Glass UI 组件（React 19 + Tailwind CSS v4）：安装 bilalgursen/liquid-glass 注册表条目、选型 22 个组件与 4 项底层原语（含 GlassButton、GlassActionButton、GlassTabs、GlassInput、GlassSearch、GlassDateReel、GlassCarousel、GlassCounter、GlassDialog、GlassAccordion、GlassToaster、RangeSlider/Switch/Checkbox、sweepPage 与 GlassLayer/GlassPopup），并处理染色、清晰背景、布局间距、dom-snapshot 限制及故障排查。用于使用 Liquid Glass React 组件构建 Web 界面；不用于原生 SwiftUI/Android Compose（Compose 请用 coui-guidance 或 miuix-guidance）或重做自定义 WebGL 玻璃着色器。"
license: AGPL-3.0-or-later
metadata:
  author: CherrySakura0321
  version: "1.2.0"
  upstream_version: "3.4.26"
  upstream_commit: "eb79ea775ff7f099145a2731c4468dc756337fbf"
  documentation_snapshot: "2026-12-17"
---

# Liquid Glass UI 开发指南

面向 React 19 与 Tailwind CSS v4 的 WebGL2 液体玻璃组件指南，基于上游 `bilalgursen/liquid-glass` 的文档变更版 `3.4.26`（上游无 npm 发布版，`package.json` 与 Registry 均无版本字段）。组件以可拥有源码方式拷贝至项目的 `components/liquid-glass/` 目录，无障碍与交互行为内置于组件之中。

## 版本与接入前检查

- **技术栈要求**：React 19、Tailwind CSS v4、TypeScript 路径别名 `@/`、`components/` 目录、`lucide/hugeicons` 或任意内联 SVG（组件文件均带 `'use client'`）。上游宣布 Vue / Svelte / Solid / Angular 支持在途，尚未可用。
- **版本核对**：当前指南固定于上游提交 `eb79ea77`，文档最新记录为 `3.4.26`；如目标项目已拷入组件，以项目中实际 `@/components/liquid-glass/` 导出为准。`controls/*` 已使用原生 WebGL2，不再依赖 `three`；`3.4.0` 新增 `GlassCarousel` 轮播（仅整目录拷贝可用），`3.4.7` 新增 `GlassCounter` 数字滚轮并接管 `RangeSlider` 读数。
- **安装即定型**：不要修改拷入的 `components/liquid-glass/` 源码或内部弹簧/着色器常量；通过文档化 Props、Tailwind 工具类及 CSS 自定义属性定制外观与节奏。

## 组件选型速查表（一个动词对应一个组件）

| 动词 | 组件 | Registry ID | 导入方式 | 默认形态 / 关键能力 |
| --- | --- | --- | --- | --- |
| Press | `GlassButton` | `button` | `@/components/liquid-glass` | 单体按钮，支持 `clear` / `tinted` 与 `asChild` |
| Merge | `GlassActionButton` | `action-button` | `@/components/liquid-glass` | 独立箭头水滴融合按钮，异步态与 `sweep` |
| Travel | `GlassTabs` | `tabs` | `@/components/liquid-glass` | 放大镜透镜跟随切换的分段标签页 |
| Flow | `GlassBadge` | `badge` | `@/components/liquid-glass` | 单字/单词玻璃微章，支持流光字幕与 `dotColor` |
| Drag | `GlassSlideToConfirm` | `slide-to-confirm` | `@/components/liquid-glass` | 右滑拖拽解锁/确认条，支持阈值与镜像模式 |
| Hold | `GlassCard` | `card` | `@/components/liquid-glass` | 承载内容的玻璃卡片，`blur` 默认 `3`、`tint` `0.85` |
| Roll | `GlassCounter` | —（随整包分发） | `@/components/liquid-glass` | 数字每位在 0–9 竖鼓上滚动到新值，非玻璃组件；`RangeSlider` 读数内部使用 |
| Browse | `GlassCarousel` | —（无 Registry 条目） | `@/components/liquid-glass/glass-carousel` | 横 / 纵滑片浏览，邻居片缩小变暗，圆点胶囊与玻璃前后钮，`interval` 自动播放 |
| Share | `GlassButtonGroup` | `button-group` | `@/components/liquid-glass` | 同体融合工具栏，含 `Item`/`Separator`/`Text` |
| Slide | `RangeSlider` | `slider` | `@/components/liquid-glass/controls/RangeSlider` | 物理玻璃滑块，支持 `startIcon` / `endIcon` |
| Flip | `Switch` | `switch` | `@/components/liquid-glass/controls/Switch` | 放大透镜拨动开关，`checked` / `onChange` |
| Tick | `Checkbox` | `checkbox` | `@/components/liquid-glass/controls/Checkbox` | 圆角或圆形玻璃复选框，配 `useGlassCap` |
| Stretch | `GlassSelect` | `select` | `@/components/liquid-glass/glass-select` | 从触发器拉出下拉列表，默认开启快速节奏可配 |
| Open | `GlassDropdownMenu` | `dropdown-menu` | `@/components/liquid-glass/glass-dropdown-menu` | 从操作钮或按钮组伸出的快捷命令菜单 |
| Unfold | `GlassPopover` | `popover` | `@/components/liquid-glass/glass-popover` | 承载任意富内容的玻璃浮层，打开时原触发器隐去 |
| Grow | `GlassMenu` | `menu` | `@/components/liquid-glass/glass-menu` | 从图标成长出的多级上下文菜单，支持子菜单与勾选 |
| Find | `GlassSearch` | `search` | `@/components/liquid-glass/glass-search` | 分层实时搜索与水滴层过滤器，自带自动补全与异步层 |
| Type | `GlassInput` | `input` | `@/components/liquid-glass/glass-input` | 玻璃输入框，配 `Field` 与浮层校验提示 `GlassInputError` |
| Rise | `GlassDialog` | `dialog` | `@/components/liquid-glass/glass-dialog` | 模态对话框与 `alert` 警告框，含声明式/命令式控制器 |
| Expand / Part | `GlassAccordion` | `accordion` | `@/components/liquid-glass/glass-accordion` | `pills` 胶囊弹卡与 `tiles` 物理分裂瓦片手风琴 |
| Arrive | `GlassToaster` / `toast` | `toast` | `@/components/liquid-glass/glass-toast` | 顶部/底部堆叠通知，支持 `gather` 牵引页面与展开清除 |
| Spin | `GlassDateReel` | `date-reel` | `@/components/liquid-glass/glass-date-reel` | 日期 / 时间滚轮，ISO 字符串、区域格式、键盘与表单支持 |
| Turn | `sweepPage` | `sweep` | `@/components/liquid-glass/glass-sweep` | 极光波浪全屏转场，`work.then(change)` 自动降级 |

> **底层原语**：`GlassLayer`（含 `GlassOptics`）、`GlassLens`、`GlassPopup`（`useGlassPopup`）与 `gatherPage`/`leanPage` 见 [弹层、动效与底层原语](references/overlays-and-motion.md)。

## 按任务读取参考

| 任务类型 | 参考文档 | 涵盖内容 |
| --- | --- | --- |
| 安装与环境配置 | [接入、依赖与主题变量](references/setup.md) | Stack 要求、21 条 Registry 安装、UI SDK 依赖表、`IconName`、暗色与 CSS 变量 |
| 按钮、表单与输入 | [交互控件、表单与输入组件](references/controls-and-inputs.md) | 前 7 项组件、WebGL2 `controls/*` 控件、`GlassInput`、`GlassSearch`、`GlassDateReel`、`GlassCounter`、`GlassCarousel` |
| 浮层、弹窗、动效与原语 | [弹层、通知、转场与底层原语](references/overlays-and-motion.md) | `Select`/`Menu`/`Popover`/`Dialog`/`Accordion`/`Toast`/`sweepPage`/`GlassLayer`/`GlassPopup` |
| 屏幕排版与排障 | [布局规范、渲染边界与排障](references/layout-and-troubleshooting.md) | 玻璃克制原则、行高与间距、`dom-snapshot` 支持矩阵、`tinted` 退化与排查表 |
| 版本快照与来源核验 | [版本快照与来源清单](references/sources.md) | 上游提交、文档 / 包版本边界、文件 SHA 校验表 [sources.json](references/sources.json) |

## 核心规则与常见陷阱

示例用于学习导入、Props 和组合方式，不照搬演示文案、样本数据或 URL 到用户应用。安装命令固定为审查过的 `shadcn@4.24.1`，不自动改成 `@latest`；执行前仍须检查 Registry 将写入的文件与依赖，不能把版本固定当成供应链安全保证。

1. **导入路径二分法**：只有前 7 个核心组件（`GlassButton`、`GlassActionButton`、`GlassTabs`、`GlassBadge`、`GlassSlideToConfirm`、`GlassCard`、`GlassButtonGroup*`）、`GlassCounter` 和底层原语从 `@/components/liquid-glass`（`index.ts`）统一导出；`controls/*`、`GlassSelect`、`GlassInput`、`GlassSearch`、`GlassDialog`、`GlassAccordion`、`GlassToaster`、`GlassCarousel`、`sweepPage` 必须从对应子文件路径导入。
2. **禁止魔改组件源码与尺寸**：不要直接改 `components/liquid-glass/`，也不要用 Tailwind 的 `h-*` 或 `scale-*` 覆盖控件高度（标准行高为 `32px` / `40px` / `48px`）。按钮之间保持至少 `8px`（`gap-2`）间距，否则 `<= 6px` 会触发相邻融合（cohesion）；需要连体时应改用 `GlassButtonGroup`，且内部只放 `GlassButtonGroupItem`，严禁嵌套 `GlassButton`。
3. **Clear 与 Tinted 选型规则**：
   - `clear` 仅在按钮或容器背后有网格、渐变、图片等彩色细节时有效；放在纯白/纯灰背景上只会显得发灰，此时应切换 `material="tinted"` 或自定义纯色背景（`bg-blue-600 text-white`）。
   - `tinted` 玻璃若节点自身带有 CSS 渐变（`backgroundImage !== 'none'`）、非实线边框或透明背景且无边框，会触发 `unpaintable` 判定并关闭 WebGL 玻璃退回纯 CSS。
4. **无需手写降级逻辑**：服务端渲染、WebGL2 不可用、`prefers-reduced-motion: reduce`、首帧就绪前均已在源码层提供 CSS 降级与静态快照/减动效支持；清晰玻璃还会自动在宿主写入 `data-glass-tone="light" | "dark"` 调节文字对比度。
5. **`GlassDialog` 遵循桌面端 HIG 与内层滚动**：面板本身不可设为滚动容器，仅在内层包 `min-h-0 overflow-y-auto` 子元素；`variant="destructive"` 仅用于“不保存更改”这类用户未主动索取的销毁提示，用户主动触发的“清空/删除”主操作仍用 `variant="solid"`，且 `Cancel` 在前、主确认在后。

## 交付与验证

1. 核对所有组件导入路径与 `index.ts` / 子文件真实导出完全一致，不使用未安装的 `@hugeicons/*` 或自定义错位图标尺寸。
2. 执行消费项目自身的 TypeScript 类型检查与构建命令（如 `tsc --noEmit` 与打包构建），确认在 React 19 + Tailwind CSS v4 下无 SSR 水合告警或类型错误。
3. 在浏览器中检查亮色/暗色主题切换、高/纯色背景下 `clear` 与 `tinted` 对比度、`>= 8px` 控件间距、表单错误提示位移及系统开启动效减弱（Reduced Motion）后的交互可用性。
