# willowLX 博客 Android 客户端

原生 Android 阅读端，使用 Kotlin、Jetpack Compose 和 Material 3。内容来自博客构建时生成的公开 JSON 接口，不使用 WebView 套壳。

## 功能

- 文章列表、分类筛选、标签搜索
- 文章详情与 Markdown 原生渲染
- 最近文章本地缓存，断网时可读取已打开过的内容
- 跳转原文、GitHub 仓库和反馈邮箱
- 草稿与隐藏文章不会通过 JSON 接口输出

## 数据接口

- 列表：`https://willowgslf-lgtm.github.io/my-blog/api/posts.json`
- 详情：`https://willowgslf-lgtm.github.io/my-blog/api/posts/<id>.json`

## 本地构建

需要 JDK 17、Android SDK 35 和 Gradle 8.11.1。

```bash
gradle assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

推送 `v*` 标签时，GitHub Actions 会构建并把 APK 附加到 GitHub Release。当前是 debug 签名包，适合直接安装测试；正式发布前需要配置独立 release keystore。
