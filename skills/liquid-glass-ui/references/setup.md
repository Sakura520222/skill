# 接入、依赖与主题变量

> 固定于 `bilalgursen/liquid-glass` 提交 `eb79ea77`；文档变更版 `3.4.26`。上游 `package.json` 与 Registry JSON 均无版本字段，不存在 npm 发布版。

## 运行前提

- **React 19**（Next.js 15+、Vite、TanStack Start、React Router 等均可）与 **Tailwind CSS v4**。
- **路径别名 `@/`**：默认指向项目源码根目录（如 `src/`），且组件安装在 `@/components/liquid-glass`。
- **`'use client'` 指令**：所有组件与底层原语文件均已包含 `'use client'`，服务端渲染会先输出静态结构并在客户端接管，无需手动包一层 `ClientOnly` 或 `typeof window` 分支。
- **无需单独导入样式表**：`<GlassStyles />`（由 `GlassLayer` / `GlassPopupAnchor` 自动注入一次）与 `SWEEP_CSS`（由 `sweepPage` 自动注入）会自动写入必要的 `<style>` 标签。
- **图形接口**：支持 WebGL2 的现代浏览器渲染完整折射、色散与粘连；无 WebGL2 环境下所有组件自动退化为平滑 CSS 毛玻璃。
- **框架范围**：组件面向 React 19；上游 README 已宣布 Vue、Svelte、Solid、Angular 支持在途，尚不可用，不要在非 React 项目按本文档接入。

## 安装方式

组件库没有单一的 `npm` 组件发布包，通过 `shadcn` CLI 从官方注册表拉取所需源文件，或直接复制上游 `src/components/liquid-glass/` 目录：

```bash
# 全量安装（整套组件与 index.ts，含 glass-counter）
npx shadcn@4.24.1 add https://liquidglass.onemorethink.dev/r/liquid-glass.json

# 按需安装单个或几个组件（示例）
npx shadcn@4.24.1 add https://liquidglass.onemorethink.dev/r/button.json
npx shadcn@4.24.1 add https://liquidglass.onemorethink.dev/r/input.json https://liquidglass.onemorethink.dev/r/dialog.json
npx shadcn@4.24.1 add https://liquidglass.onemorethink.dev/r/date-reel.json
```

> 使用中文文档页可通过官方路径 `https://liquidglass.onemorethink.dev/zh/docs` 访问，但注册表 JSON 与源码 URL 不分语言，统一位于 `https://liquidglass.onemorethink.dev/r/<id>.json`。

### 注册表清单与第三方依赖矩阵

上游当前使用 `@ui-sdk/core@0.1.0-beta.13` 与 `@ui-sdk/react@0.1.0-beta.13` 提供无障碍焦点、键盘导航、弹出定位与表单域状态；`slider`、`switch`、`checkbox` 已迁至自带 WebGL2 运行时（`controls/glass/runtime.ts`），**不再安装 `three`**。

| Registry ID | 主要导出 | NPM 运行时依赖 | 会拉取的核心源文件（除组件自身外） |
| --- | --- | --- | --- |
| `liquid-glass` | 全部组件 + `index.ts` | `@ui-sdk/core`、`@ui-sdk/react` | 全部 38 个源码文件（含 `controls/`、`glass-counter.tsx`、`index.ts`） |
| `action-button` | `GlassActionButton` | **无（零依赖）** | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts`、`glass-gather.ts`、`glass-sweep.ts`、`glass-wave-*.ts` |
| `badge` | `GlassBadge` | **无（零依赖）** | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `slide-to-confirm` | `GlassSlideToConfirm` | **无（零依赖）** | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `card` | `GlassCard` | **无（零依赖）** | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `sweep` | `sweepPage`、`sweepFrom`、`warmSweep`、`pullPage`、`SWEEP` | **无（零依赖）** | `engine.ts`、`dom-snapshot.ts`、`glass-gather.ts`、`glass-sweep.ts`、`glass-wave-*.ts` |
| `button` | `GlassButton` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `tabs` | `GlassTabs`、`GlassLens` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts`、`glass-lens.tsx` |
| `button-group` | `GlassButtonGroup*` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts`、`glass-popup.tsx` |
| `slider` | `RangeSlider` | `@ui-sdk/core`、`@ui-sdk/react` | `controls/glass/*`、`controls/Icon.tsx`、`controls/shared.ts`、`engine.ts` |
| `switch` | `Switch` | `@ui-sdk/core`、`@ui-sdk/react` | `controls/glass/*`、`controls/shared.ts`、`engine.ts` |
| `checkbox` | `Checkbox`、`useGlassCap` | `@ui-sdk/core`、`@ui-sdk/react` | `controls/glass/*`、`controls/shared.ts`、`engine.ts` |
| `select` | `GlassSelect` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`glass-popup.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `dropdown-menu` | `GlassDropdownMenu*` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`glass-popup.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `popover` | `GlassPopover*` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`glass-popup.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `menu` | `GlassMenu*` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-card.tsx`、`glass-layer.tsx`、`glass-popup.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `search` | `GlassSearch` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `input` | `GlassInput`、`GlassInputError` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `dialog` | `GlassDialog*`、`createDialogController`、`createConfirm` 等 | `@ui-sdk/core`、`@ui-sdk/react` | `glass-button.tsx`、`glass-card.tsx`、`glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `accordion` | `GlassAccordion*`、`createAccordionController` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-button.tsx`、`glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `toast` | `GlassToaster`、`GlassToast*`、`toast`、`createToaster` | `@ui-sdk/core`、`@ui-sdk/react` | `glass-button.tsx`、`glass-gather.ts`、`glass-layer.tsx`、`engine.ts`、`dom-snapshot.ts` |
| `date-reel` | `GlassDateReel` | `@ui-sdk/core`、`@ui-sdk/react` | `engine.ts` |

- `GlassCounter` 没有独立 Registry 条目，随 `liquid-glass.json` 整包分发；`GlassCarousel` 既无独立条目也未包含在 `liquid-glass.json` 中，只能整目录拷贝 `src/components/liquid-glass/` 源码后使用。
- 安装单项而非整套包时，不会创建 `index.ts`，请直接从具体文件名导入。
- `shadcn` 固定为上游当前指南指定的 `4.24.1`；Registry URL 仍是可变入口，执行前审查内容，不自动覆盖消费项目已有文件。现场 Registry 通过网页工具可读，Python 直连返回 403；本技能的可复核接口依据为固定源码，而非宣称 CLI 安装实测成功。
- 依赖锁表对应上游 `package.json` 的 `@ui-sdk/core@0.1.0-beta.13` 与 `@ui-sdk/react@0.1.0-beta.13`。若手工复制目录，执行 `npm install @ui-sdk/core@0.1.0-beta.13 @ui-sdk/react@0.1.0-beta.13` 即可对齐行为。

## 图标系统说明

- 除滑块内置符号（`controls/Icon.tsx`）、箭头（`GlassActionButton` / `GlassSlideToConfirm`）、勾选/展开标记外，**套件本身不捆绑第三方图标库**。
- 上游文档示例普遍采用 `@hugeicons/react` 与 `@hugeicons/core-free-icons`，但在实际项目中**传入任意 React SVG（`lucide-react`、`heroicons` 或内联 `<svg>`）均可工作**。
- 在 `GlassButton`、`GlassButtonGroupItem` 等容器内，控件已通过 `[&_svg]` 规则统一设定图标大小；**不要在图标元素上手动写死尺寸（如 `size-4`、`w-5 h-5`）或额外包裹固定宽高容器**。
- `RangeSlider` 的 `startIcon` / `endIcon`（以及 `controls/Icon.tsx`）仅接受以下 13 个内置名称与 `'none'`：
  `sun`、`moon`、`plus`、`minus`、`check`、`close`、`search`、`arrow-right`、`chevron-down`、`settings`、`bell`、`volume`、`sparkle`。

## 主题、CSS 变量与全局节奏

### 亮色 / 暗色模式

- 所有玻璃层与控件会自动监听 `html` / 祖先元素上的 `.dark` 类名或 `[data-theme="dark"]` 属性，无需通过 `theme` prop 强行同步整个页面（`RangeSlider`、`Switch`、`Checkbox` 的 `theme?: 'light' | 'dark'` 仅用于局部覆盖）。
- 清晰材质（`material="clear"`）绘制后会依据背景亮度实时在宿主节点写入 `data-glass-tone="light" | "dark"`，组件内的文字与图标颜色会自动随之反相。

### 可调 CSS 自定义属性

| CSS 变量 | 作用域 | 说明与典型值 |
| --- | --- | --- |
| `--glass-tint` | `GlassLayer`（仅 `clear` 模式） | 覆盖透明玻璃内部染色基底，如 `'#ffffff'` 或 `'rgb(50 145 255)'`；在暗色模式下通常不直接覆写或改走 `optics.dark` |
| `--glass-surface` | Canvas 控件 (`controls/*`) | 未折射出底部画面的空区域默认底色（浅色默认 `#dedfe2`，暗色默认 `#17181c`），需传入十六进制颜色如 `'#e9eef5'` |
| `--glass-open` | `GlassButtonGroupItem` (`reveal`) | 设为 `1` 时保持图标旁提示文字长期展开而不依赖悬停，例如响应式工具类 `sm:[--glass-open:1]` |

### 全局动效节奏（`setGlassTempo` 与 `tempo`）

默认情况下组件使用原本的液体物理弹性与时序（`tempo = 'default'`）。若项目需要更紧致快捷的切换节奏，可全局切换为 `'quick'` 或按组件传 `tempo="quick"`：

```tsx
import { setGlassTempo } from '@/components/liquid-glass'

// 在应用入口或主题初始化中全局启用快捷时序
setGlassTempo('quick')
```

- 仅当某个组件在全局设置外需要独立节奏时传 `tempo="default" | "quick"`，组件 prop 优先级高于 `setGlassTempo`。
- 受控影响组件包括：`GlassButton`、`GlassButtonGroup`、`GlassSelect`、`GlassDropdownMenu`、`GlassPopover`、`GlassMenu`、`GlassSearch`、`GlassAccordion` 以及直接调用 `useGlassPopup({ tempo })` 的弹层。
