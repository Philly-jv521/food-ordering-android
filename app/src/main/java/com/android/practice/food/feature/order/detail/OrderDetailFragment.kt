package com.android.practice.food.feature.order.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.core.ui.component.titlebar.TitleBarFragment
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.databinding.FragmentOrderDetailBinding

class OrderDetailFragment(private val orderId: Int) : BaseFragment() {

    private lateinit var binding: FragmentOrderDetailBinding

    private val viewModel by viewModels<OrderDetailViewModel>()

    private val productAdapter = OrderDetailProductAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_order_detail,
            container,
            false
        )

        // 让 Data Binding 跟随 Fragment 视图的生命周期。
        binding.lifecycleOwner = viewLifecycleOwner

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 设置详情页标题并返回上一页。
        val titleBar = childFragmentManager.findFragmentById(
            R.id.title_bar_fragment
        ) as TitleBarFragment

        titleBar.setTitle(getString(R.string.title_order_detail))
        titleBar.showBackButton { requireActivity().finish() }

        // 商品明细列表。
        binding.info.rvProduct.layoutManager = LinearLayoutManager(requireContext())
        binding.info.rvProduct.adapter = productAdapter

        // 先注册观察，再发起详情请求。
        observeData()

        viewModel.loadOrder(orderId)
    }

    private fun observeData() {
        // 加载状态控制进度指示器。
        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.progressLoading.isVisible = loading
        }

        // 失败状态显示错误区域。
        viewModel.error.observe(viewLifecycleOwner) { error ->
            binding.stateLayout.isVisible = error
        }

        viewModel.orderData.observe(viewLifecycleOwner) { order ->
            // 数据到达后再显示内容区域。
            binding.contentScroll.isVisible = true
            binding.orderData = order

            // 订单号按字符串资源格式化。
            binding.info.orderSn.text = getString(R.string.order_sn_format, order.sn)

            // 门店图片异步加载。
            ImageLoader.load(binding.info.storeImage, order.storeImageUrl)

            productAdapter.submitList(order.orderProductList)
        }

        // 倒计时变化时更新支付区域。
        viewModel.payRemainTime.observe(viewLifecycleOwner) { time ->
            binding.summary.payRemainTime.text = getString(
                R.string.pay_remain_time_format,
                time
            )
        }
    }

}
