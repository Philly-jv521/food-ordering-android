package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

data class UserInfoData(

    @SerializedName("accountId") val accountId: Int = 0,

    @SerializedName("name") val username: String = "",

    @SerializedName("imagePath") val avatarPath: String = "",

    // 用户信息接口不返回 token，保存前再补入。
    val token: String = "",

)
