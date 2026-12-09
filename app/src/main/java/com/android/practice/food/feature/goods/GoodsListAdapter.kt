package com.android.practice.food.feature.goods

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.android.practice.food.R
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.databinding.ItemGoodsBinding
import com.android.practice.food.databinding.ItemGoodsGroupHeaderBinding

// 右侧混合列表的适配器，按列表项类型创建不同视图。
class GoodsListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<GoodsListItem> = emptyList()

    // 商品编号与数量的映射，列表刷新后重新应用。
    private var quantities: Map<Int, Int> = emptyMap()

    // 点击加号或减号后，回调商品编号和最终数量。
    var onCountChange: ((Int, Int) -> Unit)? = null

    // 全量替换数据并刷新列表。
    fun setData(list: List<GoodsListItem>) {
        items = applyQuantities(list)
        notifyDataSetChanged()
    }

    // 更新数量映射并刷新列表。
    fun updateQuantities(quantities: Map<Int, Int>) {
        this.quantities = quantities
        items = applyQuantities(items)
        notifyDataSetChanged()
    }

    // 把数量写回商品项，商品列表刷新后仍能显示。
    private fun applyQuantities(list: List<GoodsListItem>): List<GoodsListItem> =
        list.map { item ->
            if (item is GoodsListItem.Goods) {
                // 没有数量记录表示未加入购物车，按 0 处理。
                item.copy(quantity = quantities[item.data.goodsId] ?: 0)
            } else {
                item
            }
        }

    override fun getItemCount(): Int = items.size

    // 根据列表项类型创建分组标题或商品项。
    override fun getItemViewType(position: Int) = when (items[position]) {
        is GoodsListItem.Header -> TYPE_HEADER
        is GoodsListItem.Goods -> TYPE_GOODS
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        // 根据视图类型选择对应的列表项布局。
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemGoodsGroupHeaderBinding.inflate(inflater, parent, false))
        } else {
            GoodsViewHolder(ItemGoodsBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        // 按列表项的实际类型绑定到对应的 ViewHolder。
        when (val item = items[position]) {
            is GoodsListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is GoodsListItem.Goods -> (holder as GoodsViewHolder).bind(item, onCountChange)
        }
    }

    // 分组标题只显示分类名称。
    class HeaderViewHolder(
        private val binding: ItemGoodsGroupHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GoodsListItem.Header) {
            binding.categoryHeader.text = item.categoryName
        }
    }

    // 商品项绑定名称、描述、价格和图片。
    class GoodsViewHolder(
        private val binding: ItemGoodsBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            item: GoodsListItem.Goods,
            onCountChange: ((Int, Int) -> Unit)?
        ) = with(binding) {
            val goods = item.data

            // 显示当前商品数量。
            goodsCountValue = item.quantity

            // 加号：提交当前数量 + 1。
            addToShoppingCart.setOnClickListener {
                onCountChange?.invoke(goods.goodsId, item.quantity + 1)
            }

            // 减号：最少减到 0。
            removeFromShoppingCart.setOnClickListener {
                onCountChange?.invoke(goods.goodsId, (item.quantity - 1).coerceAtLeast(0))
            }

            goodsName.text = goods.goodsName
            goodsDesc.text = goods.goodsDesc
            goodsPrice.text = goods.price.toString()
            goodsImage.contentDescription = goods.goodsName

            // 商品图片使用统一占位图和圆角。
            val fallback = ContextCompat.getDrawable(
                root.context,
                R.drawable.img_default_store_image
            )

            ImageLoader.load(
                imageView = goodsImage,
                source = goods.imagePath,
                placeholder = fallback,
                fallbackDrawable = fallback,
                roundingRadiusDp = 6
            )

            // 立即应用绑定，避免复用列表项时显示旧数量。
            executePendingBindings()
        }
    }

    companion object {

        // RecyclerView 使用的两种视图类型。
        private const val TYPE_HEADER = 0
        private const val TYPE_GOODS = 1
    }
}
