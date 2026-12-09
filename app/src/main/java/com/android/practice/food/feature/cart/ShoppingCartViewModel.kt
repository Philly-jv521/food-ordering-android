package com.android.practice.food.feature.cart

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseViewModel
import com.android.practice.food.data.model.Response
import com.android.practice.food.data.model.ShoppingCartData
import com.android.practice.food.feature.account.AccountManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShoppingCartViewModel : BaseViewModel() {

    // 提交最终数量，count 为 0 时删除商品。
    fun setShoppingCartItemCount(
        goodsId: Int,
        count: Int,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val token = AccountManager.getUserInfo()?.token.orEmpty()
            val response = FoodApiClient.setGoodsCountInShoppingCart(token, goodsId, count)

            // 请求结束后回到主线程通知页面。
            withContext(Dispatchers.Main) {
                onResult(response.code == Response.CODE_SUCCESS)
            }
        }
    }

    // 明细面板是否展开。
    private val _panelVisible = MutableLiveData(false)

    val panelVisible: LiveData<Boolean> get() = _panelVisible

    // 点击图标切换面板展开状态。
    fun toggleShoppingCartPanelVisibility() {
        _panelVisible.value = !(_panelVisible.value ?: false)
    }

    // 底栏初始显示值。
    private val _totalPrice = MutableLiveData(0f)

    val totalPrice: LiveData<Float> get() = _totalPrice

    private val _totalItemCount = MutableLiveData(0)

    val totalItemCount: LiveData<Int> get() = _totalItemCount

    private val _cartBadgeText = MutableLiveData("0")

    val cartBadgeText: LiveData<String> get() = _cartBadgeText

    private val _cartBadgeVisible = MutableLiveData(false)

    val cartBadgeVisible: LiveData<Boolean> get() = _cartBadgeVisible

    // 当前门店的购物车列表。
    private val _shoppingCartDataList = MutableLiveData<List<ShoppingCartData>>()

    val shoppingCartDataList: LiveData<List<ShoppingCartData>> get() = _shoppingCartDataList

    // 读取成功才发布新列表。
    fun loadShoppingCartData(storeId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val token = AccountManager.getUserInfo()?.token.orEmpty()
            val response = FoodApiClient.getShoppingCartData(token, storeId)

            if (response.code == Response.CODE_SUCCESS) {
                val list = response.data.orEmpty()

                // 购物车总件数等于各条目数量之和。
                val totalCount = list.sumOf { it.count }
                _totalItemCount.postValue(totalCount)

                // 角标超过 99 件时显示 99+。
                _cartBadgeText.postValue(if (totalCount < 100) totalCount.toString() else "99+")

                // 件数大于 0 时显示角标。
                _cartBadgeVisible.postValue(totalCount > 0)

                // 使用服务器返回的小计累加。
                val totalPrice = list.sumOf { it.countPrice.toDouble() }.toFloat()
                _totalPrice.postValue(totalPrice)

                _shoppingCartDataList.postValue(list)
            }
        }
    }

    // 清空成功才重新读取，失败保留原状态。
    fun clearShoppingCart(storeId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val token = AccountManager.getUserInfo()?.token.orEmpty()
            val response = FoodApiClient.clearShoppingCartData(token, storeId)

            if (response.code == Response.CODE_SUCCESS) {
                loadShoppingCartData(storeId)
            }
        }
    }

    // 创建订单；成功后清空购物车并把本地汇总与列表同步清空。
    fun createOrder(storeId: Int, onComplete: (Boolean, Int?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val token = AccountManager.getUserInfo()?.token.orEmpty()
            val response = FoodApiClient.createOrder(token, storeId)

            val success = response.code == Response.CODE_SUCCESS && response.data != null

            if (success) {
                // 订单创建成功后清空服务器购物车。
                FoodApiClient.clearShoppingCartData(token, storeId)

                // 同步清空本地汇总和列表，避免页面显示旧数据。
                _totalPrice.postValue(0f)
                _totalItemCount.postValue(0)
                _cartBadgeText.postValue("0")
                _cartBadgeVisible.postValue(false)
                _shoppingCartDataList.postValue(emptyList())
                _panelVisible.postValue(false)
            }

            // 回到主线程通知页面创建结果。
            withContext(Dispatchers.Main) {
                onComplete(success, response.data)
            }
        }
    }

}
