# WebView APK 打包方案

将 H5 页面通过 Android WebView 壳打包为 APK，无需本地 Android 开发环境。
推送 GitHub 后由 Actions 自动构建，下载即可安装。

---

## 最佳实践：四步出 APK

### 1. Fork 项目

点击右上角 **[Fork](https://github.com/gushiyu01/webview-apk/fork)**，把仓库复制到你自己的 GitHub 账号下。

### 2. 克隆并修改配置

```bash
git clone https://github.com/你的用户名/webview-apk.git
cd webview-apk
```

**只需改一个文件**——`app/src/main/assets/config.json`：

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
| `url` | 远程 H5 地址 |
| `app_name` | App 安装后显示的名称（无需改 strings.xml） |
| `local_dir` | 本地静态文件在 `assets/` 下的子目录 |
| `package_name` | Android 包名 |
| `version_name` | 用户可见的版本号 |
| `version_code` | 版本数字（整数，升级用） |

> **本地静态页面模式**：将 HTML/CSS/JS/图片放入 `app/src/main/assets/www/`，入口 `index.html`

### 3. 推送到 GitHub

```bash
git add .
git commit -m "update config"
git push
```

### 4. 下载 APK

推送后，进入你的仓库 → **Actions** 标签 → 找到正在运行的构建 → 等它跑完 → 在底部 **Artifacts** 下载 `app-debug`，解压得到 `app-debug.apk`。

> **下载地址格式**：`https://github.com/你的用户名/webview-apk/actions`

---

## GitHub Actions 是什么？

GitHub Actions 是 GitHub 内置的**免费自动化服务**。

通俗讲：你推送代码到仓库 → GitHub 自动分配一台云端计算机 → 执行你配置的命令（这里是编译 APK）→ 把结果打包成 artifact 供你下载。

**对你来说意味着**：
- 不需要在自己电脑装 Android Studio、JDK、SDK
- 每次改完配置 push 一下，等一分钟就有最新 APK
- 免费额度足够个人项目频繁使用（每月 2000 分钟）

这个东西在你的仓库 `.github/workflows/build-apk.yml` 里配置好了，fork 之后直接生效。

---

## 项目结构

```
webview-apk/
├── .github/workflows/
│   └── build-apk.yml             # Actions: 推送自动构建 APK
├── app/
│   ├── build.gradle.kts          # 读取 config.json，注入构建参数
│   └── src/main/
│       ├── AndroidManifest.xml    # 权限 + 全屏主题
│       ├── java/.../MainActivity.kt   # WebView + 沉浸式 + 双模式
│       ├── assets/
│       │   ├── config.json        # ★ 唯一配置文件
│       │   └── www/               # 本地静态页面（local 模式）
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/styles.xml / strings.xml / colors.xml
│           └── xml/network_security_config.xml
├── .gitattributes                 # 编码规范
├── Dockerfile                     # 本地 Docker 构建（可选）
└── build.gradle.kts               # 根构建配置
```