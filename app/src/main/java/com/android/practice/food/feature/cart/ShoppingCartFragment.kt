package com.android.practice.food.feature.cart

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.core.ui.component.dialog.LoadingDialog
import com.android.practice.food.data.model.StoreData
import com.android.practice.food.databinding.FragmentShoppingCartBinding
import com.android.practice.food.feature.order.detail.OrderDetailActivity

class ShoppingCartFragment(private val storeData: StoreData) : BaseFragment() {

    private lateinit var binding: FragmentShoppingCartBinding

    // 与商品页共享同一份购物车状态。
    private val viewModel by activityViewModels<ShoppingCartViewModel>()

    private val shoppingCartItemListAdapter = ShoppingCartItemListAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_shopping_cart,
            container,
            false
        )
        binding.lifecycleOwner = viewLifecycleOwner

        // 把 ViewModel 交给布局，底栏先显示默认值。
        binding.viewModel = viewModel

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 明细列表使用纵向布局。
        binding.shoppingCartPanel.rvGoods.layoutManager = LinearLayoutManager(requireContext())
        binding.shoppingCartPanel.rvGoods.adapter = shoppingCartItemListAdapter

        // 适配器回传最终数量，成功后重新读取服务器购物车。
        shoppingCartItemListAdapter.onItemOpCallback =
            object : ShoppingCartItemListAdapter.OnItemOpCallback {
                override fun onCountChange(goodsId: Int, count: Int) {
                    viewModel.setShoppingCartItemCount(goodsId, count) { success ->
                        if (success && isAdded) {
                            viewModel.loadShoppingCartData(storeData.storeId)
                        }
                    }
                }
            }

        // 服务器列表变化时刷新明细。
        viewModel.shoppingCartDataList.observe(viewLifecycleOwner) {
            shoppingCartItemListAdapter.setData(it)
        }

        // 清空按钮点击后先确认。
        binding.shoppingCartPanel.btnClearShoppingCart.setOnClickListener { confirmClearCart() }

        // 读取当前门店购物车。
        viewModel.loadShoppingCartData(storeData.storeId)

        // 点击“去结算”先显示确认框。
        binding.btnCreateOrder.setOnClickListener { confirmCreateOrder() }
    }

    // 点击“去结算”先确认购物车内容。
    private fun confirmCreateOrder() {
        val context = context ?: return

        // 购物车为空时不打开确认框。
        if ((viewModel.totalItemCount.value ?: 0) <= 0) return

        AlertDialog.Builder(context)
            .setTitle(R.string.title_create_order_confirm)
            .setMessage(R.string.message_create_order_confirm)
            // 确认后发起订单创建请求。
            .setPositiveButton(R.string.label_confirm) { _, _ -> createOrder() }
            // 取消按钮只关闭对话框。
            .setNegativeButton(R.string.label_cancel, null)
            .show()
    }

    // 创建订单：成功后记录订单 ID 并打开详情页。
    private fun createOrder() {
        val context = context ?: return

        // 请求期间显示加载提示。
        val loadingDialog = LoadingDialog(
            context,
            getString(R.string.message_creating_order)
        )
        loadingDialog.show()

        viewModel.createOrder(storeData.storeId) { success, orderId ->
            loadingDialog.dismiss()

            if (success && orderId != null) {
                Log.d("ShoppingCartFragment", "create order success: orderId=$orderId")
                Toast.makeText(
                    context,
                    R.string.message_create_order_success,
                    Toast.LENGTH_SHORT
                ).show()

                // 详情页只需要订单 ID，页面内容由详情页加载。
                startActivity(
                    Intent(context, OrderDetailActivity::class.java)
                        .putExtra(OrderDetailActivity.KEY_ORDER_ID, orderId)
                )
            } else {
                Log.e("ShoppingCartFragment", "create order failed")
                Toast.makeText(
                    context,
                    R.string.message_create_order_failed,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // 清空按钮点击后先确认。
    private fun confirmClearCart() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.alert_title_clear_shopping_cart)
            .setMessage(R.string.alert_message_clear_shopping_cart)
            // 确认后清空服务器购物车。
            .setPositiveButton(R.string.alert_positive_button_text) { _, _ ->
                viewModel.clearShoppingCart(storeData.storeId)
            }
            // 取消按钮传 null，不发起请求。
            .setNegativeButton(R.string.alert_negative_button_text, null)
            .show()
    }

}
