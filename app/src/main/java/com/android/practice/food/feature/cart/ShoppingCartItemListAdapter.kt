package com.android.practice.food.feature.cart

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.android.practice.food.R
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.data.model.ShoppingCartData
import com.android.practice.food.databinding.LayoutItemShoppingCartBinding

class ShoppingCartItemListAdapter : RecyclerView.Adapter<ShoppingCartItemListAdapter.VH>() {

    private val shoppingCartDataList = mutableListOf<ShoppingCartData>()

    // 回传商品编号和最终数量。
    var onItemOpCallback: OnItemOpCallback? = null

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: List<ShoppingCartData>) {
        shoppingCartDataList.clear()
        shoppingCartDataList.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = DataBindingUtil.inflate<LayoutItemShoppingCartBinding>(
            LayoutInflater.from(parent.context),
            R.layout.layout_item_shopping_cart,
            parent,
            false
        )
        return VH(binding)
    }

    override fun getItemCount(): Int = shoppingCartDataList.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = shoppingCartDataList[position]
        holder.binding.shoppingCartData = item

        // 加载商品图片。
        ImageLoader.load(holder.binding.goodsImage, item.goodsImageUrl, roundingRadiusDp = 8)

        // 加号：提交当前数量 + 1。
        holder.binding.btnIncrease.setOnClickListener {
            onItemOpCallback?.onCountChange(item.goodsId, item.count + 1)
        }

        // 减号：最少减到 0。
        holder.binding.btnDecrease.setOnClickListener {
            onItemOpCallback?.onCountChange(item.goodsId, (item.count - 1).coerceAtLeast(0))
        }

        // 立即应用绑定，避免复用列表项时显示旧数量。
        holder.binding.executePendingBindings()
    }

    class VH(val binding: LayoutItemShoppingCartBinding) : RecyclerView.ViewHolder(binding.root)

    interface OnItemOpCallback {
        fun onCountChange(goodsId: Int, count: Int)
    }

}
