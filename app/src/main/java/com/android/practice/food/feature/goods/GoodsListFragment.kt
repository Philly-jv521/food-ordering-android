package com.android.practice.food.feature.goods

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.core.ui.component.titlebar.TitleBarFragment
import com.android.practice.food.data.model.StoreData
import com.android.practice.food.databinding.FragmentGoodsListBinding
import com.android.practice.food.feature.account.AccountManager
import com.android.practice.food.feature.cart.ShoppingCartFragment
import com.android.practice.food.feature.cart.ShoppingCartViewModel

class GoodsListFragment : BaseFragment() {

    // Data Binding 生成的布局对象，用于访问页面控件。
    private lateinit var binding: FragmentGoodsListBinding

    // 布局中以 <fragment> 标签声明的标题栏实例。
    private lateinit var titleBarFragment: TitleBarFragment

    // 左侧分类适配器和右侧商品适配器。
    private val categoryListAdapter = CategoryListAdapter(::onCategoryClick)

    private val goodsListAdapter = GoodsListAdapter()

    private val viewModel by viewModels<GoodsListViewModel>()

    // 商品页使用的购物车 ViewModel。
    private val shoppingCartViewModel by activityViewModels<ShoppingCartViewModel>()

    // 保存右侧列表的布局管理器，供分类点击定位使用。
    private lateinit var goodsLayoutManager: LinearLayoutManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // 加载商品页布局并保存 Binding，控件初始化放到 onViewCreated。
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_goods_list,
            container,
            false
        )
        // 让 Binding 跟随 Fragment 视图的生命周期。
        binding.lifecycleOwner = viewLifecycleOwner

        // 从子 FragmentManager 中取得布局里的标题栏。
        titleBarFragment = childFragmentManager
            .findFragmentById(R.id.title_bar_fragment) as TitleBarFragment

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 将底栏装入商品页预留的容器。
        childFragmentManager.beginTransaction()
            .replace(R.id.shopping_cart_container, ShoppingCartFragment(currentStore()))
            .commit()

        // 商铺名称由列表页通过 Bundle 传入。
        val storeName = requireActivity().intent.extras
            ?.getString(GoodsListActivity.KEY_STORE_NAME)
            .orEmpty()

        // 将商铺名称显示在页面标题栏。
        titleBarFragment.setTitle(storeName)

        // 返回按钮交给 Activity 的返回调度器。
        titleBarFragment.showBackButton {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // 分类和商品列表都使用纵向布局。
        binding.categoryList.layoutManager = LinearLayoutManager(requireContext())
        binding.categoryList.adapter = categoryListAdapter

        goodsLayoutManager = LinearLayoutManager(requireContext())
        binding.goodsList.layoutManager = goodsLayoutManager
        binding.goodsList.adapter = goodsListAdapter

        // 用户滚动时，根据首个可见项反查分类。
        binding.goodsList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val firstVisiblePosition = goodsLayoutManager.findFirstVisibleItemPosition()
                val categoryId = viewModel.uiState.value
                    ?.categoryIdAt(firstVisiblePosition)
                    ?: return
                categoryListAdapter.selectCategory(categoryId)
            }
        })

        // 状态更新时同时提交左侧分类和右侧列表，并切换状态控件。
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            categoryListAdapter.setData(state.categories)
            goodsListAdapter.setData(state.goodsItems)

            binding.progressLoading.isVisible = state.showInitialLoading
            binding.categoryList.isVisible = state.loaded && !state.showEmpty
            binding.goodsList.isVisible = state.loaded && !state.showEmpty
            binding.stateLayout.isVisible = state.showEmpty || state.showError

            // 只有错误状态允许点击重试。
            binding.stateLayout.isClickable = state.canRetry

            when {
                state.showError -> {
                    binding.stateImage.setImageResource(R.drawable.img_error)
                    binding.stateMessage.text = state.errorMessage
                        ?.ifBlank { getString(R.string.label_empty_data) }
                }

                state.showEmpty -> {
                    binding.stateImage.setImageResource(R.drawable.img_empty)
                    binding.stateMessage.setText(R.string.label_empty_product_data)
                }
            }
        }

        // 从 Intent 和账号信息中取得请求参数。
        val storeId = requireActivity().intent.extras
            ?.getInt(GoodsListActivity.KEY_STORE_ID, 0)
            ?: 0
        val token = AccountManager.getUserInfo()?.token.orEmpty()

        // 发起商品数据请求。
        viewModel.loadGoods(token, storeId)

        // 错误状态点击后复用同一组商铺 ID 和登录凭证。
        binding.stateLayout.setOnClickListener {
            if (viewModel.uiState.value?.canRetry == true) {
                viewModel.retry(token, storeId)
            }
        }

        // 加减按钮把最终数量交给购物车 ViewModel，成功后重新读取服务器购物车。
        goodsListAdapter.onCountChange = { goodsId, count ->
            shoppingCartViewModel.setShoppingCartItemCount(goodsId, count) { success ->
                if (success && isAdded) {
                    shoppingCartViewModel.loadShoppingCartData(currentStoreId())
                }
            }
        }

        // 服务器购物车变化时刷新商品数量。
        // 购物车列表由底栏 ShoppingCartFragment 在进入页面时统一读取，
        // 这里只观察共享状态，避免同一门店被重复请求。
        shoppingCartViewModel.shoppingCartDataList.observe(viewLifecycleOwner) { items ->
            goodsListAdapter.updateQuantities(items.associate { it.goodsId to it.count })
        }
    }

    // 读取商品页传入的门店编号。
    private fun currentStoreId(): Int =
        requireActivity().intent.getIntExtra(GoodsListActivity.KEY_STORE_ID, 0)

    // 商品页传入的门店信息。
    private fun currentStore(): StoreData = StoreData(
        storeId = currentStoreId(),
        storeName = requireActivity().intent
            .getStringExtra(GoodsListActivity.KEY_STORE_NAME).orEmpty()
    )

    // 点击分类：更新左侧选中项，并让右侧滚动到对应分组标题。
    private fun onCategoryClick(categoryId: Int) {
        val position = viewModel.uiState.value
            ?.categoryPositions
            ?.get(categoryId)
            ?: return

        categoryListAdapter.selectCategory(categoryId)
        goodsLayoutManager.scrollToPositionWithOffset(position, 0)
    }
}
