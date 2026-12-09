package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

// 服务器返回的购物车条目，count 是当前数量。
data class ShoppingCartData(

    @SerializedName("cartId") val cartId: Int = 0,

    @SerializedName("number") val count: Int = 0,

    @SerializedName("countPrice") val countPrice: Float = 0f,

    @SerializedName("id") val goodsId: Int = 0,

    @SerializedName("name") val goodsName: String = "",

    @SerializedName("image") val goodsImageUrl: String = "",

    @SerializedName("price") val goodsPrice: Float = 0f

)
