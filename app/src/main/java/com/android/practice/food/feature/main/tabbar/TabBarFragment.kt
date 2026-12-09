package com.android.practice.food.feature.main.tabbar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.databinding.FragmentTabBarBinding
import com.android.practice.food.feature.main.MainViewModel

// 显示底部导航栏，并把导航项数据交给布局
class TabBarFragment : BaseFragment() {

    private lateinit var binding: FragmentTabBarBinding

    // 获取所属 MainActivity 持有的 MainViewModel
    private val viewModel by activityViewModels<MainViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_tab_bar,
            container,
            false
        )
        // 让绑定对象跟随 Fragment 视图的生命周期
        binding.lifecycleOwner = viewLifecycleOwner
        // 将三个导航项的数据传给布局
        binding.tabBarFood = TabBarConfig.food
        binding.tabBarOrder = TabBarConfig.order
        binding.tabBarPersonal = TabBarConfig.personal
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 先绑定点击事件，再观察导航状态
        initViews()
        observeData()
    }

    // 为三个底部导航项绑定点击事件
    private fun initViews() {
        binding.tabFood.root.setOnClickListener {
            onTabClicked(TabBarConfig.food)
        }
        binding.tabOrder.root.setOnClickListener {
            onTabClicked(TabBarConfig.order)
        }
        binding.tabPersonal.root.setOnClickListener {
            onTabClicked(TabBarConfig.personal)
        }
    }

    // 将用户选择的导航项写入共享状态
    private fun onTabClicked(tabBarItem: TabBarItem) {
        viewModel.selectTab(tabBarItem)
    }

    // 在 Fragment 视图有效期间观察导航状态
    private fun observeData() {
        viewModel.selectedTab.observe(viewLifecycleOwner) { tabBarItem ->
            updateSelection(tabBarItem)
        }
    }

    // 使底部导航栏的选中效果与导航状态保持一致
    private fun updateSelection(tabBarItem: TabBarItem) {
        binding.tabFood.root.isSelected = tabBarItem == TabBarConfig.food
        binding.tabOrder.root.isSelected = tabBarItem == TabBarConfig.order
        binding.tabPersonal.root.isSelected = tabBarItem == TabBarConfig.personal
    }

}
