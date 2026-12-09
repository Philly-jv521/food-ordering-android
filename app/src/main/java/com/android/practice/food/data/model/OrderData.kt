package com.android.practice.food.data.model

import com.google.gson.annotations.SerializedName

data class OrderData(

    @SerializedName("recordId") val id: Int = 0, // 订单 ID

    @SerializedName("sn") val sn: String = "", // 订单号

    @SerializedName("payStatus") val payStatus: Int = 0, // 支付状态

    @SerializedName("cuiSine") val cuiSine: Int = 0, // 接口字段，表示上菜状态

    @SerializedName("storeId") val storeId: Int = 0, // 门店 ID

    @SerializedName("storeName") val storeName: String = "", // 门店名称

    @SerializedName("storeImage") val storeImageUrl: String = "", // 门店图片

    @SerializedName("recordGoodsList")
    val orderProductList: List<OrderProduct> = emptyList() // 商品明细

) {

    // 根据支付和上菜状态计算页面状态。
    val orderStatus: OrderStatus
        get() = if (payStatus == OrderPayStatus.UNPAY.value) {
            OrderStatus.WAIT_PAY
        } else if (cuiSine == 0) {
            OrderStatus.WAIT_DELIVER
        } else {
            OrderStatus.DONE
        }

    val orderStatusDesc: String
        get() = when (orderStatus) {
            OrderStatus.WAIT_PAY -> "待支付"
            OrderStatus.WAIT_DELIVER -> "等待上菜"
            OrderStatus.DONE -> "已完成"
        }

    // 订单合计由商品小计累加得到。
    val totalPrice: Float
        get() = orderProductList.sumOf { it.countPrice.toDouble() }.toFloat()

    // 订单总件数由商品数量累加得到。
    val totalCount: Int
        get() = orderProductList.sumOf { it.count }

}
