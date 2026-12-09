package com.android.practice.food.core.ui.component.titlebar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.databinding.FragmentTitleBarBinding

class TitleBarFragment : BaseFragment() {

    private lateinit var binding: FragmentTitleBarBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_title_bar,
            container,
            false
        )
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    fun setTitle(title: String) {
        binding.title = title
    }

    // 显示返回按钮，点击行为由调用方决定。
    fun showBackButton(onClick: () -> Unit) {
        binding.backBtn.visibility = View.VISIBLE
        binding.backBtn.setOnClickListener {
            onClick()
        }
    }
}
