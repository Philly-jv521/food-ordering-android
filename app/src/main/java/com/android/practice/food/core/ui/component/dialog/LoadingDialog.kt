package com.android.practice.food.core.ui.component.dialog

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.graphics.drawable.toDrawable
import com.android.practice.food.R

class LoadingDialog(

    context: Context,

    private val message: String

) : AlertDialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.dialog_loading)

        // 等待请求时，不允许用返回键或点击空白处关闭提示。
        setCancelable(false)

        findViewById<TextView>(R.id.loading_message)?.text = message

    }

    override fun onStart() {

        super.onStart()

        // 去掉系统默认遮罩和窗口背景，只显示自定义加载布局。
        window?.let {

            val lp = it.attributes

            lp.dimAmount = 0f

            it.attributes = lp

            it.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)

            it.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

        }

    }

}
