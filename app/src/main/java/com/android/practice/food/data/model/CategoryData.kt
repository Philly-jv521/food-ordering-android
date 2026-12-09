package com.android.practice.food.data.model

// 分类数据模型，保存分类信息和该分类下的商品。
data class CategoryData(

    val specsId: Int = 0,

    val specsName: String = "",

    val sort: Int = 0,

    // 当前分类下的商品列表。
    val goodsList: List<GoodsData> = emptyList()

)
