package com.android.practice.food.feature.account

import android.content.Context
import android.content.SharedPreferences
import com.android.practice.food.data.model.UserInfoData
import com.google.gson.Gson

/**
 * 管理本地账号信息和登录状态。
 */
object AccountManager {

    private const val KEY_USER_INFO = "key_user_info"

    private lateinit var preferences: SharedPreferences

    private val gson = Gson()

    // 保存当前进程中的用户信息，避免重复读取本地文件。
    private var userInfo: UserInfoData? = null

    fun init(context: Context) {
        preferences = context.applicationContext.getSharedPreferences(
            "account_data",
            Context.MODE_PRIVATE
        )
    }

    fun getUserInfo(): UserInfoData? {
        // 应用重新启动后，内存中没有数据时再从本地恢复用户信息。
        if (userInfo == null) {
            val json = preferences.getString(KEY_USER_INFO, "")
            if (!json.isNullOrEmpty()) {
                userInfo = gson.fromJson(json, UserInfoData::class.java)
            }
        }
        return userInfo
    }

    fun updateUserInfo(newUserInfo: UserInfoData) {
        userInfo = newUserInfo
        preferences.edit()
            .putString(KEY_USER_INFO, gson.toJson(newUserInfo))
            .apply()
    }

    fun hasLogin(): Boolean = getUserInfo() != null

    fun logout() {
        preferences.edit()
            .remove(KEY_USER_INFO)
            .apply()
        userInfo = null
    }

}
