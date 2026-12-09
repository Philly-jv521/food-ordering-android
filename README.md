# 外卖点餐系统 · Android 端

一款基于 Kotlin 的外卖点餐 App，采用 MVVM 架构，对接真实后端服务，覆盖从浏览商家、加入购物车到下单支付的完整业务流程。

> 本项目还有配套的 HarmonyOS（ArkTS）端实现，两套代码共用同一套业务模型与后端接口，构成"一套业务、双端落地"的完整实践。

## 功能

- **账户模块**：注册、登录、个人信息查看与编辑、头像上传
- **商家模块**：商家列表、商品分类与商品列表浏览
- **购物车模块**：商品增删、数量调整、购物车结算
- **订单模块**：订单创建、订单列表、订单详情、支付状态查询

## 技术栈

| 类别 | 技术 |
|---|---|
| 语言 | Kotlin |
| 架构 | MVVM（ViewModel + LiveData + DataBinding） |
| 异步 | Kotlin 协程 |
| 网络 | OkHttp + Gson |
| 图片 | Glide |
| 工程 | Gradle Kotlin DSL（.kts） |

## 项目结构

```
app/src/main/java/com/android/practice/food/
├── core/
│   ├── network/        # 网络请求封装（FoodApiClient）
│   └── ui/             # 基类 Activity/Fragment/ViewModel、公共组件
├── data/model/         # 数据模型（商家、商品、购物车、订单、用户等）
└── feature/
    ├── account/        # 登录、注册、个人中心
    ├── goods/          # 商品列表与分类
    ├── store/          # 商家列表
    ├── cart/           # 购物车
    └── order/          # 订单创建、列表、详情与支付
```

## 后端接口

对接课程提供的真实服务端 `api.food2.sziit.top`，主要端点：

- `/order-account/*`：登录、注册、用户信息、头像上传
- `/order-store/*`：商家列表、商品列表
- `/order-cart/*`：购物车增删查
- `/order-record/*`：订单创建、详情、支付状态

## 启动方式

1. 用 Android Studio 打开项目（建议 Arctic Fox 及以上版本）
2. 在 `local.properties` 中配置本机 Android SDK 路径
3. 点击 Run 运行到模拟器或真机

> 注：`local.properties` 含本机路径信息，已加入 `.gitignore`，不会提交到仓库。
