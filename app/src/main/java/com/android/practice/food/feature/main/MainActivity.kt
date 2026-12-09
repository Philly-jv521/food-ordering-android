package com.android.practice.food.feature.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseActivity
import com.android.practice.food.databinding.ActivityMainBinding
import com.android.practice.food.feature.account.AccountManager
import com.android.practice.food.feature.account.login.LoginActivity
import com.android.practice.food.feature.account.personal.PersonalFragment
import com.android.practice.food.feature.main.tabbar.TabBarConfig
import com.android.practice.food.feature.main.tabbar.TabBarFragment
import com.android.practice.food.feature.order.list.OrderFragment
import com.android.practice.food.feature.store.StoreListFragment

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding

    // 获取当前 MainActivity 持有的 MainViewModel
    private val viewModel by viewModels<MainViewModel>()

    // 导航配置与一级页面按照相同顺序一一对应
    private val tabs = listOf(
        TabBarConfig.food to { StoreListFragment() },
        TabBarConfig.order to { OrderFragment() },
        TabBarConfig.personal to { PersonalFragment() }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        binding.lifecycleOwner = this
        // 没有本地登录记录时，才打开登录页。
        if (!AccountManager.hasLogin()) {
            startActivity(Intent(this, LoginActivity::class.java))
            // 关闭主页面，避免按返回键时再次回到这里。
            finish()
            // 当前 Activity 已结束，不再加载主页面内容
            return
        }
        // 显示底部导航栏，再初始化主页面内容区
        initTabBarFragment()
        initViewPager()
        // 页面组件准备完成后，开始同步导航状态
        observeData()
    }

    // 将底部导航栏装入主页面预留的容器
    private fun initTabBarFragment() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.tab_bar_container, TabBarFragment())
            .commitNowAllowingStateLoss() // 立即提交事务，使导航栏随主页面显示
    }

    private fun initViewPager() {
        // 一级页面只通过底部导航栏切换
        binding.fragmentContainer.isUserInputEnabled = false
        // 保留三个一级页面，避免切换时重复创建
        binding.fragmentContainer.offscreenPageLimit = tabs.size
        binding.fragmentContainer.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = tabs.size
            override fun createFragment(position: Int): Fragment =
                tabs[position].second.invoke()
        }
    }

    // 将导航状态转换为 ViewPager2 页面索引
    private fun observeData() {
        viewModel.selectedTab.observe(this) { tabBarItem ->
            val index = tabs.indexOfFirst { it.first == tabBarItem }
            if (index != -1 && binding.fragmentContainer.currentItem != index) {
                binding.fragmentContainer.setCurrentItem(index, false)
            }
        }
    }
}
