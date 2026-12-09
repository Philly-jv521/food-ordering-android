package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

// 商品数据模型，保存右侧商品列表需要的字段。
data class GoodsData(

    // 接口字段与项目属性名不同，通过注解建立映射。
    @SerializedName("id")
    val goodsId: Int = 0,

    @SerializedName("name")
    val goodsName: String = "",

    @SerializedName("image")
    val imagePath: String = "",

    val price: Float = 0f,

    val goodsDesc: String = "",

    val salesInMonth: String = ""

)
