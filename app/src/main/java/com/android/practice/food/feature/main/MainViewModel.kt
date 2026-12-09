package com.android.practice.food.feature.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.android.practice.food.core.ui.base.BaseViewModel
import com.android.practice.food.feature.main.tabbar.TabBarConfig
import com.android.practice.food.feature.main.tabbar.TabBarItem

class MainViewModel : BaseViewModel() {

    private val _selectedTab = MutableLiveData<TabBarItem>(TabBarConfig.food)

    val selectedTab: LiveData<TabBarItem>
        get() = _selectedTab

    fun selectTab(tab: TabBarItem) {
        if (_selectedTab.value != tab) {
            _selectedTab.value = tab
        }
    }

}
