package com.android.practice.food.feature.order.detail

import android.os.Bundle
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseActivity

class OrderDetailActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val orderId = intent.getIntExtra(KEY_ORDER_ID, 0)

        // 订单 ID 无效时终止页面创建。
        require(orderId > 0)

        setContentView(R.layout.activity_order_detail)

        // 将详情页 Fragment 放入容器。
        supportFragmentManager.beginTransaction()
            .replace(R.id.order_detail_container, OrderDetailFragment(orderId))
            .commit()
    }

    companion object {
        const val KEY_ORDER_ID = "key_order_id"
    }

}
