package com.android.practice.food.core.network

import android.util.Log
import com.android.practice.food.data.model.CategoryData
import com.android.practice.food.data.model.LoginData
import com.android.practice.food.data.model.OrderData
import com.android.practice.food.data.model.Response
import com.android.practice.food.data.model.ShoppingCartData
import com.android.practice.food.data.model.StoreData
import com.android.practice.food.data.model.UploadData
import com.android.practice.food.data.model.UserInfoData
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

object FoodApiClient {

    // 课程服务端地址。
    private const val SERVER_HOST = "https://api.food2.sziit.top"

    // 注册普通用户时使用的默认头像网络地址。
    private const val DEFAULT_AVATAR_PATH =
        "https://api.food2.sziit.top/ugc/file/order/09f98089616e972706515c9fc1536deb_1769595247074_186.png"

    private val httpClient by lazy { OkHttpClient() }

    private val gson by lazy { Gson() }

    fun login(username: String, password: String): Response<LoginData> = execute {
        Request.Builder()
            .url("$SERVER_HOST/order-account/login")
            .post(
                FormBody.Builder()
                    .add("name", username)
                    .add("password", password)
                    .build()
            )
            .build()
    }

    fun getUserInfo(token: String): Response<UserInfoData> = execute {
        Request.Builder()
            .url("$SERVER_HOST/order-account/info")
            .get()
            .addHeader("token", token)
            .build()
    }

    // 商铺列表：GET /order-store/list，登录凭证通过 token 请求头传递。
    fun getStoreList(token: String): Response<List<StoreData>> = execute {
        Request.Builder()
            .url("$SERVER_HOST/order-store/list")
            .get()
            .addHeader("token", token)
            .build()
    }

    // 商铺商品：storeId 放入查询参数，token 放入请求头。
    fun getStoreGoods(token: String, storeId: Int): Response<List<CategoryData>> = execute {
        Request.Builder()
            .url("$SERVER_HOST/order-store/goods?storeId=$storeId")
            .get()
            .addHeader("token", token)
            .build()
    }

    // 注册普通用户：multipart/form-data 提交，role 固定为 1，不提交 storeName。
    fun register(username: String, password: String): Response<Unit> = execute {
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("name", username)
            .addFormDataPart("password", password)
            .addFormDataPart("imagePath", DEFAULT_AVATAR_PATH)
            .addFormDataPart("role", "1")
            .build()

        Request.Builder()
            .url("$SERVER_HOST/order-account/register")
            .post(body)
            .build()
    }

    // 修改个人信息：只提交传入的字段，更新用户名时不会重复提交旧头像。
    fun updateUserInfo(
        token: String,
        username: String? = null,
        avatarPath: String? = null
    ): Response<Unit> = execute {
        val formBodyBuilder = FormBody.Builder()
        username?.let { formBodyBuilder.add("name", it) }
        avatarPath?.let { formBodyBuilder.add("imagePath", it) }

        Request.Builder()
            .url("$SERVER_HOST/order-account/edit")
            .put(formBodyBuilder.build())
            .addHeader("token", token)
            .build()
    }

    // 上传头像文件，返回服务端保存后的图片地址。
    fun uploadFile(token: String, file: File): Response<UploadData> = execute {
        // 将裁剪后的文件作为表单文件上传
        val fileBody = file.asRequestBody("image/jpeg".toMediaType())
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", file.name, fileBody)
            .build()

        Request.Builder()
            .url("$SERVER_HOST/order-account/upload_v2")
            .post(requestBody)
            .addHeader("token", token)
            .build()
    }

    // 提交最终数量，number 为 0 时删除商品。
    fun setGoodsCountInShoppingCart(
        token: String,
        goodsId: Int,
        count: Int
    ): Response<Unit> {
        Log.d("FoodApiClient", "set cart count: goodsId=$goodsId, count=$count")

        val request = Request.Builder()
            .url("$SERVER_HOST/order-cart/set")
            .post(
                FormBody.Builder()
                    .add("goodsId", goodsId.toString())
                    .add("number", count.toString())
                    .build()
            )
            .addHeader("token", token)
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                val json = response.body.string()
                Log.d("FoodApiClient", "set cart response: ${response.code} $json")
                gson.fromJson(json, object : TypeToken<Response<Unit>>() {}.type)
            }
        } catch (throwable: Throwable) {
            Log.e("FoodApiClient", "set cart failed: goodsId=$goodsId, count=$count", throwable)
            Response(Response.CODE_EXCEPTION, throwable.message.orEmpty())
        }
    }

    // 读取当前门店的购物车列表。
    fun getShoppingCartData(token: String, storeId: Int): Response<List<ShoppingCartData>> {
        val request = Request.Builder()
            .url("$SERVER_HOST/order-cart/list?storeId=$storeId")
            .get()
            .addHeader("token", token)
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                gson.fromJson(
                    response.body.string(),
                    object : TypeToken<Response<List<ShoppingCartData>>>() {}.type
                )
            }
        } catch (throwable: Throwable) {
            Response(Response.CODE_EXCEPTION, throwable.message.orEmpty())
        }
    }

    // 清空当前门店购物车。
    fun clearShoppingCartData(token: String, storeId: Int): Response<Unit> {
        val request = Request.Builder()
            .url("$SERVER_HOST/order-cart/all/$storeId")
            .delete()
            .addHeader("token", token)
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                gson.fromJson(
                    response.body.string(),
                    object : TypeToken<Response<Unit>>() {}.type
                )
            }
        } catch (throwable: Throwable) {
            Response(Response.CODE_EXCEPTION, throwable.message.orEmpty())
        }
    }

    // 创建订单，成功响应的 data 是订单 ID。
    fun createOrder(token: String, storeId: Int): Response<Int?> {
        Log.d("FoodApiClient", "create order: storeId=$storeId")

        val request = Request.Builder()
            .url("$SERVER_HOST/order-record/create")
            .post(FormBody.Builder().add("storeId", storeId.toString()).build())
            .addHeader("token", token)
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                val json = response.body.string()
                Log.d("FoodApiClient", "create order response: ${response.code} $json")
                gson.fromJson(json, object : TypeToken<Response<Int?>>() {}.type)
            }
        } catch (throwable: Throwable) {
            Log.e("FoodApiClient", "create order failed: storeId=$storeId", throwable)
            Response(Response.CODE_EXCEPTION, throwable.message.orEmpty())
        }
    }

    // 按订单 ID 查询单笔订单详情。
    fun getOrderDetail(token: String, recordId: Int): Response<OrderData> {
        val request = Request.Builder()
            .url("$SERVER_HOST/order-record/details?recordId=$recordId")
            .get()
            .addHeader("token", token)
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                gson.fromJson(
                    response.body.string(),
                    object : TypeToken<Response<OrderData>>() {}.type
                )
            }
        } catch (throwable: Throwable) {
            // 网络或解析异常统一转为错误响应。
            Response(Response.CODE_EXCEPTION, throwable.message.orEmpty())
        }
    }

    // 统一发起请求并解析响应：地址不合法、网络中断、JSON 异常都转成失败结果，
    // 交给页面提示，不会让异常冒到线程外导致应用闪退。
    private inline fun <reified T> execute(
        buildRequest: () -> Request
    ): Response<T> {
        return try {
            // 请求构建也放在 try 内：服务器地址写错时只会得到失败结果，不会崩溃。
            val request = buildRequest()
            httpClient.newCall(request).execute().use { response ->
                val json = response.body.string()
                gson.fromJson<Response<T>>(
                    json,
                    object : TypeToken<Response<T>>() {}.type
                ) ?: Response(Response.CODE_EXCEPTION, "服务器无响应")
            }
        } catch (throwable: Throwable) {
            // 将请求错误转为统一的失败结果，交给页面处理。
            Response(Response.CODE_EXCEPTION, throwable.message.orEmpty())
        }
    }

}
