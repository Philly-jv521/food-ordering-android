package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

class Response<T>(

    @SerializedName("code") val code: Int = 0,

    @SerializedName("msg") val msg: String = "",

    // 登录失败时，服务器可能不返回 data。
    @SerializedName("data") val data: T? = null

) {

    val success: Boolean get() = code == CODE_SUCCESS

    companion object {

        // 1 表示请求异常；200 表示服务器处理成功。
        const val CODE_EXCEPTION = 1

        const val CODE_SUCCESS = 200

    }

}
