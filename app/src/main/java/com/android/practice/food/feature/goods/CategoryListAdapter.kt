package com.android.practice.food.feature.goods

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.android.practice.food.data.model.CategoryData
import com.android.practice.food.databinding.ItemGoodsCategoryBinding

// 左侧分类列表的适配器。
class CategoryListAdapter(
    private val onCategoryClick: (Int) -> Unit
) : RecyclerView.Adapter<CategoryListAdapter.CategoryViewHolder>() {

    private var categories: List<CategoryData> = emptyList()

    // 保存当前选中的分类，null 表示还没有选择。
    private var selectedCategoryId: Int? = null

    // 首次提交数据时默认选中第一个分类。
    fun setData(list: List<CategoryData>) {
        categories = list
        if (selectedCategoryId == null) selectedCategoryId = list.firstOrNull()?.specsId
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = categories.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemGoodsCategoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.bind(category, category.specsId == selectedCategoryId)
        holder.itemView.setOnClickListener {
            onCategoryClick(category.specsId)
        }
    }

    // 只刷新原选中项和新选中项，避免整个列表闪动。
    fun selectCategory(categoryId: Int) {
        if (selectedCategoryId == categoryId) return
        val oldPosition = categories.indexOfFirst { it.specsId == selectedCategoryId }
        val newPosition = categories.indexOfFirst { it.specsId == categoryId }
        selectedCategoryId = categoryId
        if (oldPosition >= 0) notifyItemChanged(oldPosition)
        if (newPosition >= 0) notifyItemChanged(newPosition)
    }

    class CategoryViewHolder(
        private val binding: ItemGoodsCategoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(category: CategoryData, selected: Boolean) = with(binding) {
            // 选中状态交给资源选择器切换背景和文字颜色。
            root.isSelected = selected
            categoryName.isSelected = selected
            categoryName.text = category.specsName
        }
    }
}
