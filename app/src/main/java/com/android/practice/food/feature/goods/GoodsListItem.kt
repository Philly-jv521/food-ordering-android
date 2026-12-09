package com.android.practice.food.feature.goods

import com.android.practice.food.data.model.GoodsData

// 右侧列表项只有分组标题和商品两种类型。
sealed interface GoodsListItem {

    // 记录所属分类，供点击和滚动联动使用。
    val categoryId: Int

    // 分组标题。
    data class Header(
        override val categoryId: Int,
        val categoryName: String
    ) : GoodsListItem

    // 商品项。
    data class Goods(
        override val categoryId: Int,
        val data: GoodsData,
        // 当前商品在购物车中的数量
        val quantity: Int = 0
    ) : GoodsListItem

}
