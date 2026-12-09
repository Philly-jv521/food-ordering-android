package com.android.practice.food.feature.store

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.core.ui.component.titlebar.TitleBarFragment
import com.android.practice.food.databinding.FragmentStoreListBinding
import com.android.practice.food.feature.account.AccountManager
import com.android.practice.food.feature.goods.GoodsListActivity

class StoreListFragment : BaseFragment() {

    private lateinit var binding: FragmentStoreListBinding

    private lateinit var titleBarFragment: TitleBarFragment

    // 商铺点击后启动商品页，并传入商铺 ID 和名称。
    private val storeListAdapter = StoreListAdapter { store ->
        // 使用 Activity 提供的工厂方法创建 Intent。
        startActivity(
            GoodsListActivity.createIntent(
                requireContext(),
                store.storeId,
                store.storeName
            )
        )
    }

    private val viewModel by viewModels<StoreListViewModel>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_store_list,
            container,
            false
        )
        binding.lifecycleOwner = viewLifecycleOwner

        // 标题栏由布局中的子 Fragment 提供。
        titleBarFragment = childFragmentManager
            .findFragmentById(R.id.title_bar_fragment) as TitleBarFragment

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        titleBarFragment.setTitle(getString(R.string.title_store_list))
        binding.storeList.layoutManager = LinearLayoutManager(requireContext())
        binding.storeList.adapter = storeListAdapter

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            storeListAdapter.setData(state.stores)

            binding.progressLoading.isVisible = state.showInitialLoading
            binding.refreshLayout.isRefreshing = state.refreshing
            binding.stateLayout.isVisible = state.showEmpty || state.showError

            // 只有错误状态允许点击重试。
            binding.stateLayout.isClickable = state.showError

            // 根据状态切换空数据或错误的图片和文字。
            when {
                state.showError -> {
                    binding.stateImage.setImageResource(R.drawable.img_error)
                    binding.stateMessage.text = state.errorMessage.orEmpty()
                }

                state.showEmpty -> {
                    binding.stateImage.setImageResource(R.drawable.img_empty)
                    binding.stateMessage.setText(R.string.message_empty_store_list)
                }
            }

            // 已有列表刷新失败时只提示一次，然后清除错误。
            if (state.loaded && state.errorMessage != null) {
                Toast.makeText(
                    requireContext(),
                    state.errorMessage,
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.consumeRefreshError()
            }
        }

        binding.refreshLayout.setColorSchemeResources(R.color.primary_red)

        // 下拉刷新时保留当前列表。
        binding.refreshLayout.setOnRefreshListener {
            val token = AccountManager.getUserInfo()?.token.orEmpty()
            viewModel.loadStoreList(token, refresh = true)
        }

        // 只有首次加载失败的状态页可以点击重试。
        binding.stateLayout.setOnClickListener {
            if (viewModel.uiState.value?.showError == true) {
                val token = AccountManager.getUserInfo()?.token.orEmpty()
                viewModel.loadStoreList(token)
            }
        }

        val token = AccountManager.getUserInfo()?.token.orEmpty()
        viewModel.loadStoreList(token)
    }
}
