package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

data class OrderProduct(

    @SerializedName("name") val name: String = "", // 商品名称

    @SerializedName("image") val imageUrl: String = "", // 商品图片

    @SerializedName("price") val price: Float = 0f, // 商品单价

    @SerializedName("number") val count: Int = 0, // 商品数量

    @SerializedName("countPrice") val countPrice: Float = 0f // 条目小计

)
