package com.android.practice.food.feature.goods

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseViewModel
import com.android.practice.food.data.model.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GoodsListViewModel : BaseViewModel() {

    // 页面只通过 uiState 观察列表数据和加载结果。
    private val _uiState = MutableLiveData(GoodsListUiState())

    val uiState: LiveData<GoodsListUiState>
        get() = _uiState

    // 加载当前商铺的分类和商品。
    fun loadGoods(token: String, storeId: Int) {
        val currentState = _uiState.value ?: GoodsListUiState()

        // 正在加载或已经有结果时，避免重复请求。
        if (currentState.loading || currentState.loaded) return

        _uiState.value = currentState.copy(loading = true, errorMessage = null)

        viewModelScope.launch {
            // 请求在 IO 线程执行，结果回到主线程更新状态。
            val response = withContext(Dispatchers.IO) {
                FoodApiClient.getStoreGoods(token, storeId)
            }

            _uiState.value = if (response.success) {
                // 请求成功时整理分类列表。
                GoodsListUiState.content(response.data.orEmpty())
            } else {
                currentState.copy(
                    loading = false,
                    // 网络异常换成稳定的中文提示。
                    errorMessage = if (response.code == Response.CODE_EXCEPTION) {
                        "网络连接失败，请检查网络设置"
                    } else {
                        response.msg.ifBlank { "商品数据加载失败" }
                    }
                )
            }
        }
    }

    // 错误状态点击后重新请求：先清除已加载标记，再复用请求方法。
    fun retry(token: String, storeId: Int) {
        val currentState = _uiState.value ?: GoodsListUiState()
        if (currentState.loading) return
        _uiState.value = currentState.copy(
            loading = false,
            loaded = false,
            errorMessage = null
        )
        loadGoods(token, storeId)
    }
}
