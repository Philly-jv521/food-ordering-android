package com.android.practice.food.feature.store

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.android.practice.food.R
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.data.model.StoreData
import com.android.practice.food.databinding.ItemStoreBinding

// 点击事件由列表页处理，适配器只负责把商铺数据回调出去。
class StoreListAdapter(
    private val onStoreClick: (StoreData) -> Unit
) : RecyclerView.Adapter<StoreListAdapter.StoreViewHolder>() {

    private var stores: List<StoreData> = emptyList()

    // 商铺数量不多，提交完整列表后直接刷新。
    fun setData(list: List<StoreData>) {
        stores = list
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = stores.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoreViewHolder {
        val binding = ItemStoreBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StoreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoreViewHolder, position: Int) {
        // 把点击回调继续传给列表项。
        holder.bind(stores[position], onStoreClick)
    }

    class StoreViewHolder(
        private val binding: ItemStoreBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(store: StoreData, onStoreClick: (StoreData) -> Unit) = with(binding) {
            val context = root.context

            // storeId 不在页面上显示，由适配器数据保留，供列表区分和点击跳转使用。
            // 名称为空时显示初始工程的占位文字。
            storeName.text = store.storeName.ifBlank {
                context.getString(R.string.placeholder_empty_store_name)
            }

            // 绑定描述、距离和营业状态。
            storeDescription.text = store.storeDesc
            storeDistance.text = store.distanceText
            storeStatus.setImageResource(
                if (store.isOnline) R.drawable.ic_store_online else R.drawable.ic_store_offline
            )

            // 默认商铺图片同时作为加载占位图和失败图。
            val fallback = ContextCompat.getDrawable(
                context,
                R.drawable.ic_store_default
            )

            // 加载商铺图片，并统一设置 8dp 圆角。
            ImageLoader.load(
                imageView = storeImage,
                source = store.imagePath,
                placeholder = fallback,
                fallbackDrawable = fallback,
                roundingRadiusDp = 8
            )

            // 整个列表项可点击，点击时回调当前商铺。
            root.setOnClickListener { onStoreClick(store) }
        }
    }
}
