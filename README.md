# WebView APK 打包方案

将 H5 页面通过 Android WebView 壳打包为 APK，无需本地 Android 开发环境，推送 GitHub 后由 Actions 自动构建。

## 技术架构

```
┌──────────────────────────────────┐
│   config.json (唯一配置入口)       │
│   mode / url / app_name           │
│   local_dir / package_name        │
│   version_name / version_code     │
├──────────────────────────────────┤
│   build.gradle.kts                │  构建时读取 config → 注入到 APK
├──────────────────────────────────┤
│   MainActivity.kt                 │  启动时解析 config → 分流加载
│   ├─ mode=url  → loadUrl          │  远程 H5 地址
│   └─ mode=local→ file:///asset/   │  本地静态文件
├──────────────────────────────────┤
│   AndroidManifest.xml + styles    │  权限 + 全屏沉浸式主题
├──────────────────────────────────┤
│   GitHub Actions                  │  推送即构建，输出 Debug APK
└──────────────────────────────────┘
```

**核心依赖**：`WebView`（系统内置，零第三方 SDK）

**特性**：
- 全屏沉浸式（状态栏/导航栏自动隐藏，滑动临时呼出）
- 返回键支持 WebView 内历史导航
- 顶部加载进度条
- 外链在系统浏览器中打开（url 模式），本地模式所有链接留在 WebView
- Debug APK 免签名，可直接安装

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/gushiyu01/webview-apk.git
cd webview-apk
```

### 2. 编辑配置文件

**只需修改一个文件** — `app/src/main/assets/config.json`：

```json
{
  "mode": "url",
  "url": "http://115.190.161.83/#/",
  "app_name": "我的app",
  "local_dir": "www",
  "package_name": "com.example.webviewapp",
  "version_name": "1.0",
  "version_code": 1
}
```

| 字段 | 说明 |
|------|------|
| `mode` | `"url"` 远程 H5 / `"local"` 本地静态页面 |
| `url` | 远程 H5 地址（`mode=url` 时生效） |
| `app_name` | App 安装后显示的名称（构建时自动注入，无需改 strings.xml） |
| `local_dir` | 本地静态文件在 `assets/` 下的子目录（`mode=local` 时生效） |
| `package_name` | Android 包名（applicationId） |
| `version_name` | 用户可见的版本号，如 `"1.0"` |
| `version_code` | 版本数字（整数，用于应用升级判断） |

### 3. 放入静态页面（仅 local 模式）

将 H5 静态文件（HTML/CSS/JS/图片）放入 `app/src/main/assets/www/`，入口为 `index.html`：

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

推送后 GitHub Actions 自动触发构建。

### 5. 下载并安装

进入仓库 **Actions** 页面 → 最新构建 → Artifacts → 下载 `app-debug`，解压得到 `app-debug.apk`，传到 Android 设备安装即可。

## 项目结构

```
webview-apk/
├── .github/workflows/
│   └── build-apk.yml             # CI: 推送自动构建 Debug APK
├── app/
│   ├── build.gradle.kts          # 读取 config.json，注入构建参数
│   └── src/main/
│       ├── AndroidManifest.xml    # 权限 + 全屏主题
│       ├── java/.../
│       │   └── MainActivity.kt   # WebView + 沉浸式 + 双模式
│       ├── assets/
│       │   ├── config.json        # ★ 唯一配置文件
│       │   └── www/               # 本地静态页面目录（仅 local 模式）
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/styles.xml
│           ├── values/strings.xml
│           ├── values/colors.xml
│           └── xml/network_security_config.xml
├── .gitattributes                 # 强制 LF，防止编码问题
├── Dockerfile                     # 本地 Docker 构建（可选）
└── build.gradle.kts               # 根构建配置
```