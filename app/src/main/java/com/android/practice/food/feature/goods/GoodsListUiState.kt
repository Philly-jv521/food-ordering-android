package com.android.practice.food.feature.goods

import com.android.practice.food.data.model.CategoryData

data class GoodsListUiState(

    // 左侧分类列表。
    val categories: List<CategoryData> = emptyList(),

    // 右侧商品列表，按分类展开为分组标题和商品项。
    val goodsItems: List<GoodsListItem> = emptyList(),

    // 分类 ID 到右侧分组标题位置的映射。
    val categoryPositions: Map<Int, Int> = emptyMap(),

    val loading: Boolean = false,

    val loaded: Boolean = false,

    val errorMessage: String? = null

) {

    // 首次加载：正在请求且还没有结果。
    val showInitialLoading: Boolean
        get() = loading && !loaded

    // 加载成功但没有可显示分类。
    val showEmpty: Boolean
        get() = loaded && categories.isEmpty() && errorMessage == null

    // 加载失败且当前没有结果。
    val showError: Boolean
        get() = !loading && errorMessage != null

    // 显示错误状态时允许点击重试。
    val canRetry: Boolean
        get() = showError

    // 根据商品列表位置反查分类 ID。
    fun categoryIdAt(position: Int): Int? = goodsItems
        .getOrNull(position)
        ?.categoryId

    companion object {

        // 过滤空分类，并按接口顺序整理分类。
        fun content(categories: List<CategoryData>): GoodsListUiState {
            val sortedCategories = categories
                .filter { it.goodsList.isNotEmpty() }
                .sortedBy(CategoryData::sort)

            // 把每个分类展开为分组标题和商品项。
            val goodsItems = buildList {
                sortedCategories.forEach { category ->
                    add(GoodsListItem.Header(category.specsId, category.specsName))
                    category.goodsList.forEach { goods ->
                        add(GoodsListItem.Goods(category.specsId, goods))
                    }
                }
            }

            // 记录分类 ID 到标题位置的映射。
            val categoryPositions = goodsItems
                .mapIndexedNotNull { index, item ->
                    (item as? GoodsListItem.Header)?.categoryId?.let { it to index }
                }
                .toMap()

            return GoodsListUiState(
                categories = sortedCategories,
                goodsItems = goodsItems,
                categoryPositions = categoryPositions,
                loaded = true
            )
        }
    }
}
