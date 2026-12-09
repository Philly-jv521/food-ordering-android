package com.android.practice.food.feature.order.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.android.practice.food.R
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.data.model.OrderProduct
import com.android.practice.food.databinding.LayoutItemOrderDetailProductBinding

class OrderDetailProductAdapter : RecyclerView.Adapter<OrderDetailProductAdapter.ViewHolder>() {

    private val items = mutableListOf<OrderProduct>()

    fun submitList(list: List<OrderProduct>) {
        // 用最新商品集合替换旧数据。
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = LayoutItemOrderDetailProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    class ViewHolder(
        private val binding: LayoutItemOrderDetailProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OrderProduct) {
            // 名称和条目小计由 Data Binding 刷新。
            binding.product = item

            // 单价和数量需要格式化后显示。
            binding.productUnitPrice.text = "单价: ￥%.2f".format(item.price)
            binding.productCount.text = "数量: ${item.count}"

            // 加载商品图片并设置失败占位图。
            ImageLoader.load(
                binding.productImage,
                source = item.imageUrl,
                fallbackDrawable = ContextCompat.getDrawable(
                    binding.root.context,
                    R.drawable.ic_failed_image
                ),
                roundingRadiusDp = 8
            )

            binding.executePendingBindings()
        }

    }

}
