package com.android.practice.food.feature.goods

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseActivity

class GoodsListActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Activity 只负责提供页面容器，标题和内容由 Fragment 设置。
        setContentView(R.layout.activity_goods_list)
    }

    // 统一管理页面参数键，并提供创建 Intent 的方法。
    companion object {

        // 商铺 ID 用于请求商品数据。
        const val KEY_STORE_ID = "store_id"

        // 商铺名称用于显示页面标题。
        const val KEY_STORE_NAME = "store_name"

        fun createIntent(context: Context, storeId: Int, storeName: String): Intent =
            Intent(context, GoodsListActivity::class.java).apply {
                // 将参数写入 Bundle，目标页通过同名键读取。
                putExtras(Bundle().apply {
                    putInt(KEY_STORE_ID, storeId)
                    putString(KEY_STORE_NAME, storeName)
                })
            }
    }
}
