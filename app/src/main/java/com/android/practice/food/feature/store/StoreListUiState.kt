package com.android.practice.food.feature.store

import com.android.practice.food.data.model.StoreData

data class StoreListUiState(

    val stores: List<StoreData> = emptyList(),

    val loading: Boolean = false,

    val loaded: Boolean = false,

    val errorMessage: String? = null

) {

    // 首次加载：正在请求，还没有成功结果。
    val showInitialLoading: Boolean
        get() = loading && !loaded

    // 已有结果后再次请求：保留下方列表，显示刷新指示器。
    val refreshing: Boolean
        get() = loading && loaded

    // 请求成功但返回空数组。
    val showEmpty: Boolean
        get() = loaded && stores.isEmpty() && errorMessage == null

    // 首次加载失败；已有列表时失败不进入错误页。
    val showError: Boolean
        get() = !loaded && errorMessage != null

}
