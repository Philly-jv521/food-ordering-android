package com.android.practice.food.feature.store

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseViewModel
import com.android.practice.food.data.model.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StoreListViewModel : BaseViewModel() {

    private val _uiState = MutableLiveData(StoreListUiState())

    val uiState: LiveData<StoreListUiState>
        get() = _uiState

    fun loadStoreList(token: String, refresh: Boolean = false) {
        val currentState = _uiState.value ?: StoreListUiState()

        // 正在加载时不能重复请求；已有数据时只有主动刷新才继续。
        if (currentState.loading || (currentState.loaded && !refresh)) return

        _uiState.value = currentState.copy(
            loading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            val response = withContext(Dispatchers.IO) {
                FoodApiClient.getStoreList(token)
            }

            val loadingState = _uiState.value ?: StoreListUiState()
            _uiState.value = if (response.success) {
                loadingState.copy(
                    // 单元概览要求：营业中的商铺排在前面。
                    stores = response.data.orEmpty().sortedByDescending { it.isOnline },
                    loading = false,
                    loaded = true,
                    errorMessage = null
                )
            } else {
                loadingState.copy(
                    loading = false,
                    // 网络异常的原始文本不稳定，统一换成中文提示。
                    errorMessage = if (response.code == Response.CODE_EXCEPTION) {
                        "网络连接失败，请检查网络设置"
                    } else {
                        response.msg.ifBlank { "商铺数据加载失败" }
                    }
                )
            }
        }
    }

    // 错误提示只显示一次，清空后视图重建不会再弹一次。
    fun consumeRefreshError() {
        val currentState = _uiState.value ?: return
        if (currentState.loaded && currentState.errorMessage != null) {
            _uiState.value = currentState.copy(errorMessage = null)
        }
    }
}
