# ScientificCalculator

一款基于 Kotlin + Jetpack Compose 构建的 Android 科学计算器 App。

## 功能

### 科学计算器
- 四则运算、幂运算、括号运算
- 三角函数（sin / cos / tan），支持 DEG/RAD 模式切换
- 对数函数（log / ln）
- 平方根、绝对值
- 常数 π、e
- 百分比、正负号切换
- 逆波兰表达式求值

### 解方程
- 一元一次方程：ax + b = 0
- 一元二次方程：ax² + bx + c = 0（含判别式分析）
- 二元一次方程组（克莱姆法则）
- 三元一次方程组（克莱姆法则）

### 矩阵计算
- 支持 2×2 和 3×3 矩阵
- 矩阵加法、减法、乘法
- 行列式、逆矩阵、转置
- 矩阵的秩、标量乘法

## 技术栈

- Kotlin
- Jetpack Compose + Material3
- 最低支持 Android 7.0 (API 24)
- 目标 SDK 36

## 构建

```bash
./gradlew assembleDebug
```

APK 生成在 `app/build/outputs/apk/debug/` 目录下。

## 下载

前往 [Releases](https://github.com/coderirse/ScientificCalculator/releases) 页面下载最新 APK。
