# WebView APK 打包方案

将 H5 页面通过 Android WebView 壳打包为 APK，无需本地 Android 开发环境，推送 GitHub 后由 Actions 自动构建。

## 技术架构

```
┌──────────────────────────┐
│   config.json (配置)      │  mode / url / app_name / local_dir
├──────────────────────────┤
│   MainActivity.kt         │  解析配置 → 分流加载
│   ├─ mode=url  → loadUrl  │  远程 H5 地址
│   └─ mode=local→ asset:// │  本地静态文件
├──────────────────────────┤
│   AndroidManifest.xml     │  权限 + 全屏主题
├──────────────────────────┤
│   GitHub Actions          │  推送即构建，输出 APK
└──────────────────────────┘
```

**核心依赖**：`WebView`（系统内置，零第三方 SDK）

**特性**：
- 全屏沉浸式（状态栏/导航栏自动隐藏，滑动临时呼出）
- 返回键支持 WebView 内历史导航
- 顶部加载进度条
- 外链在系统浏览器中打开（url 模式），本地模式所有链接留在 WebView
- Debug APK 免签名，可直接安装

## 如何使用

### 1. 克隆项目

```bash
git clone https://github.com/gushiyu01/webview-apk.git
cd webview-apk
```

### 2. 编辑配置文件

打开 `app/src/main/assets/config.json`：

```json
{
  "mode": "url",
  "url": "https://你的H5地址.com",
  "app_name": "我的App",
  "local_dir": "www"
}
```

| 字段 | 说明 |
|------|------|
| `mode` | `"url"` 远程地址 / `"local"` 本地静态页面 |
| `url` | 远程 H5 地址（mode=url 时生效） |
| `app_name` | App 名称（**注**：安装后显示的名称还需改 `app/src/main/res/values/strings.xml`） |
| `local_dir` | 本地静态页面在 assets 下的子目录名（mode=local 时生效，默认 `www`） |

### 3. 放入静态页面（仅 local 模式）

将你的 H5 静态文件（HTML/CSS/JS/图片）放入 `app/src/main/assets/www/` 目录，入口文件为 `index.html`。

目录结构示例：

```
app/src/main/assets/www/
├── index.html
├── css/
│   └── style.css
├── js/
│   └── app.js
└── images/
    └── logo.png
```

### 4. 推送到 GitHub

```bash
git add .
git commit -m "update config"
git push
```

推送后，GitHub Actions 自动触发构建。

### 5. 下载 APK

进入仓库的 Actions 页面，找到最新一次构建运行，在底部的 Artifacts 区域下载 `app-debug`，解压后得到 `app-debug.apk`，即可安装到 Android 设备。

## 项目结构

```
webview-apk/
├── .github/workflows/
│   └── build-apk.yml          # CI: 自动构建 Debug APK
├── app/
│   ├── build.gradle.kts       # 应用构建配置
│   └── src/main/
│       ├── AndroidManifest.xml # 权限、主题声明
│       ├── java/.../MainActivity.kt  # 主逻辑：WebView + 全屏
│       ├── assets/
│       │   ├── config.json     # 配置文件
│       │   └── www/            # 本地静态页面目录
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/styles.xml
│           └── values/strings.xml
├── Dockerfile                  # 本地 Docker 构建（可选）
└── build.gradle.kts            # 根构建配置
```
