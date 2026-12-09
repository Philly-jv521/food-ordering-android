package com.android.practice.food.feature.account.login

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.android.practice.food.R
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseActivity
import com.android.practice.food.core.ui.component.dialog.LoadingDialog
import com.android.practice.food.databinding.ActivityLoginBinding
import com.android.practice.food.feature.account.AccountManager
import com.android.practice.food.feature.account.register.RegisterActivity
import com.android.practice.food.feature.main.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding

    // 注册页返回结果：注册成功时把新用户名回填到登录页的用户名输入框。
    private val registerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            binding.etUsername.setText(
                result.data?.getStringExtra(RegisterActivity.EXTRA_USERNAME)
            )
            binding.etUsername.setSelection(binding.etUsername.text?.length ?: 0)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 显示登录布局，并取得访问页面控件的 binding。
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        // 后续绑定的数据会随当前页面的运行状态更新。
        binding.lifecycleOwner = this
        // 页面创建时，为关闭、登录和注册入口绑定点击事件。
        initViews()
    }

    private fun initViews() {
        binding.closeBtn.setOnClickListener {
            finish()
        }
        binding.loginBtn.setOnClickListener {
            handleLogin()
        }
        binding.registerTv.setOnClickListener {
            // 打开注册页，等待它返回新注册的用户名。
            registerLauncher.launch(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun handleLogin() {
        val username = binding.etUsername.text?.toString().orEmpty()
        if (username.isEmpty()) {
            Toast.makeText(this, R.string.toast_lack_of_username, Toast.LENGTH_SHORT).show()
            // 用户名未填写，本次登录不再继续检查。
            return
        }
        val password = binding.etPassword.text?.toString().orEmpty()
        if (password.isEmpty()) {
            Toast.makeText(this, R.string.toast_lack_of_password, Toast.LENGTH_SHORT).show()
            return
        }
        // 未勾选协议时，停止本次登录处理。
        if (!binding.cbAgreement.isChecked) {
            Toast.makeText(this, R.string.toast_lack_of_agreement, Toast.LENGTH_SHORT).show()
            return
        }

        // 显示加载对话框，避免等待服务器期间重复点击。
        val dialog = LoadingDialog(this, getString(R.string.message_logging))
        dialog.show()

        lifecycleScope.launch {
            // 1) 校验账号并取得登录凭证。
            val response = withContext(Dispatchers.IO) {
                FoodApiClient.login(username, password)
            }
            val token = response.data?.token
            if (!response.success || token.isNullOrEmpty()) {
                // 登录失败时立即关闭加载提示。
                dialog.dismiss()
                Toast.makeText(
                    this@LoginActivity,
                    response.msg.ifEmpty { getString(R.string.toast_error_network) },
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            // 2) 账号验证通过后，继续获取用户信息（保持加载对话框）。
            val userInfoResponse = withContext(Dispatchers.IO) {
                FoodApiClient.getUserInfo(token)
            }
            dialog.dismiss()
            val userInfo = userInfoResponse.data
            if (!userInfoResponse.success || userInfo == null) {
                Toast.makeText(
                    this@LoginActivity,
                    userInfoResponse.msg.ifEmpty { getString(R.string.toast_error_network) },
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            // 3) 补上登录凭证并保存，再打开主页面。
            AccountManager.updateUserInfo(userInfo.copy(token = token))
            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
            finish()
        }
    }
}
