package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

data class StoreData(

    @SerializedName("id")
    val storeId: Int = 0,

    @SerializedName("name")
    val storeName: String = "",

    @SerializedName("img")
    val imagePath: String = "",

    val online: Int = 0,

    val distance: Float = 0f,

    val storeDesc: String = ""

) {

    // online 为 1 时表示营业。
    val isOnline: Boolean
        get() = online == 1

    // 距离以米为单位，显示前换算成千米。
    val distanceText: String
        get() = "%.2fkm".format(distance / 1000f)

}
