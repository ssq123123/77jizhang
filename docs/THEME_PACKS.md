# 108 套主题与按需资源包架构指南

**77记账（77 Ledger）** 仓库完整开源了全部 **108 套主题**（含默认「奶油蜜桃软糖」、经典回退模式及 106 套风格各异的整页重绘主题与 90+ 款配套桌面微件皮肤）。为了让 Android 安装包（APK）始终保持轻快，项目采用**「主包内置默认主题 + Release 阶段自动拆分按需资源包」**的架构。

---

## 1. 源码布局

- **Web 主题资产**：位于 `app/src/main/assets/web/themes/`，共 108 个目录（`classic`、`theme-2`、`theme-3` 及全部扩展主题）。
- **原生主题与微件皮肤**：位于 `app/src/main/java/net/ankio/ledger/ui/theme/` 与 `app/src/main/java/net/ankio/ledger/ui/widget/`，由 `AppAppearance.kt` 统一注册展示顺序，由 `ThemeTwoWidgetRenderer.kt` 驱动配套桌面小组件皮肤。
- **扩展主题目录索引**：`backend/theme-catalog/` 包含配套预览缩略图与目录元数据。

---

## 2. 按需主题资源包机制（`ThemePackManager`）

应用内置基于 **SHA-256 完整性校验 + 原子解压安装** 的动态主题包加载器 [`ThemePackManager.kt`](../app/src/main/java/net/ankio/ledger/ui/theme/ThemePackManager.kt)：

- **Debug / 本地联调**：默认将主题随资产打包或在 DBG 热更新服务下直接加载，方便开发预览。
- **Release 按需瘦身打包**：Gradle 任务 `prepareReleaseLedgerAssets` 会调用 [`scripts/package-theme-packs.py`](../scripts/package-theme-packs.py)，将除内置默认主题外的扩展主题自动剥离并打包为独立的 `<theme-id>.zip` 与 `manifest.json`，显著控制 APK 体积。
- **配置主题包下载源**：构建时通过 `-PthemePackBaseUrl=https://your-host/theme-packs/`（支持自托管静态服务、Supabase Storage 或 GitHub Releases 附件）指定下载基址。
- **安全与完整性校验**：
  - 仅允许安装合法主题 ID（`^[a-z0-9][a-z0-9-]{1,40}$`）；
  - 下载后严格校验压缩包与包内逐文件 SHA-256，防止篡改或路径穿越（Zip Slip）；
  - 资源隔离解压至应用私有目录 `files/theme-packs/<id>/`。

---

## 3. 手动生成全部主题资源包

如需将全部扩展主题打包上传至自托管服务器或 GitHub Releases，可执行：

```bash
python3 scripts/package-theme-packs.py --out output/theme-packs
```

输出目录包含全部 `<theme-id>.zip` 以及用于客户端校验的 `manifest.json`。

---

## 4. 贡献新主题建议

欢迎贡献新的整页主题与配套桌面微件皮肤！提交前请确保：

1. 代码与自绘素材兼容项目 **GNU GPL v3.0** 协议，并在 `NOTICE.md` 中如实声明外部字体或第三方素材来源；
2. 遵循暗/亮色文本对比度不低于 WCAG AA 标准（正文 ≥ 4.5:1），不使用 `backdrop-filter` 造成中低端 Android WebView 掉帧；
3. 在 `320px` 窄屏与 `1.5x` 大字体下无横向溢出，并通过 `scripts/check-theme-ordering.cjs` 与 `scripts/check-first-use-theme-onboarding.cjs` 浏览器回归测试。
