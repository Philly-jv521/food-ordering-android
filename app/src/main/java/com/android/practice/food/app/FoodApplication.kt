package com.android.practice.food.app

import android.app.Application
import com.android.practice.food.feature.account.AccountManager

class FoodApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        // 应用启动时初始化账号管理器，供各页面读取本地登录状态。
        AccountManager.init(this)
    }
}
