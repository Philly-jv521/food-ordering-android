package com.android.practice.food.feature.order.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseViewModel
import com.android.practice.food.data.model.OrderData
import com.android.practice.food.data.model.OrderPayStatus
import com.android.practice.food.data.model.Response
import com.android.practice.food.feature.account.AccountManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class OrderDetailViewModel : BaseViewModel() {

    // 订单详情数据。
    private val _orderData = MutableLiveData<OrderData>()

    val orderData: LiveData<OrderData> get() = _orderData

    // 是否正在加载详情。
    private val _loading = MutableLiveData(true)

    val loading: LiveData<Boolean> get() = _loading

    // 是否加载失败。
    private val _error = MutableLiveData(false)

    val error: LiveData<Boolean> get() = _error

    // 剩余支付时间文本。
    private val _payRemainTime = MutableLiveData("")

    val payRemainTime: LiveData<String> get() = _payRemainTime

    fun loadOrder(orderId: Int) {
        // 每次请求前重置页面状态。
        _loading.value = true
        _error.value = false

        viewModelScope.launch(Dispatchers.IO) {
            val token = AccountManager.getUserInfo()?.token.orEmpty()
            val response = FoodApiClient.getOrderDetail(token, orderId)

            // 详情接口直接返回当前订单。
            val order = response.data

            if (response.code == Response.CODE_SUCCESS && order != null) {
                _orderData.postValue(order)

                // 只有待支付订单需要启动倒计时。
                if (order.payStatus == OrderPayStatus.UNPAY.value) {
                    // 倒计时单独启动，避免阻塞本次加载结束。
                    viewModelScope.launch {
                        startCountdown()
                    }
                }
            } else {
                _error.postValue(true)
            }

            // 请求结束后关闭加载状态。
            _loading.postValue(false)
        }
    }

    private suspend fun startCountdown() {
        // 待支付倒计时 15 分钟。
        var seconds = 15 * 60

        while (seconds >= 0) {
            // 每秒刷新一次剩余时间。
            _payRemainTime.postValue(
                "%d:%02d".format(seconds / 60, seconds % 60)
            )
            delay(1000)
            seconds--
        }
    }

}
