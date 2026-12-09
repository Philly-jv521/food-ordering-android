package com.android.practice.food.core.ui.image

import android.content.res.Resources
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

object ImageLoader {

    // 统一加载本地与网络图片，可按需设置圆角。
    fun load(
        imageView: ImageView,
        source: Any?,
        placeholder: Drawable? = null,
        fallbackDrawable: Drawable? = null,
        roundingRadiusDp: Int? = null
    ) {
        var requestBuilder = Glide.with(imageView)
            .load(source)
            .placeholder(placeholder)
            .error(fallbackDrawable)

        if (roundingRadiusDp != null && roundingRadiusDp > 0) {
            val radiusPx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                roundingRadiusDp.toFloat(),
                Resources.getSystem().displayMetrics
            ).toInt()
            requestBuilder = requestBuilder.apply(
                RequestOptions.bitmapTransform(RoundedCorners(radiusPx))
            )
        }

        requestBuilder.into(imageView)
    }
}
