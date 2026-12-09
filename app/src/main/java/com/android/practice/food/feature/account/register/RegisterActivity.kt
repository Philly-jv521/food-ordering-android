package com.android.practice.food.feature.account.register

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.android.practice.food.R
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseActivity
import com.android.practice.food.core.ui.component.dialog.LoadingDialog
import com.android.practice.food.databinding.ActivityRegisterBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_register)
        binding.lifecycleOwner = this
        initViews()
    }

    private fun initViews() {
        binding.closeBtn.setOnClickListener {
            finish()
        }
        binding.loginTv.setOnClickListener {
            finish()
        }
        binding.registerBtn.setOnClickListener {
            handleRegister()
        }
    }

    private fun handleRegister() {
        val username = binding.etUsername.text?.toString().orEmpty()
        if (username.isEmpty()) {
            Toast.makeText(this, R.string.toast_lack_of_username, Toast.LENGTH_SHORT).show()
            return
        }
        val password = binding.etPassword.text?.toString().orEmpty()
        if (password.isEmpty()) {
            Toast.makeText(this, R.string.toast_lack_of_password, Toast.LENGTH_SHORT).show()
            return
        }
        // 密码不能少于 6 个字符。
        if (password.length < 6) {
            Toast.makeText(this, R.string.password_rule, Toast.LENGTH_SHORT).show()
            return
        }
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()
        // 确认密码必须与密码一致。
        if (confirmPassword != password) {
            Toast.makeText(this, R.string.toast_password_different, Toast.LENGTH_SHORT).show()
            return
        }
        // 提交注册前必须勾选用户协议。
        if (!binding.cbAgreement.isChecked) {
            Toast.makeText(this, R.string.toast_lack_of_agreement, Toast.LENGTH_SHORT).show()
            return
        }

        // 显示加载对话框，避免重复提交。
        val dialog = LoadingDialog(this, getString(R.string.message_registering))
        dialog.show()

        lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) {
                FoodApiClient.register(username, password)
            }
            dialog.dismiss()
            if (!response.success) {
                // 注册失败时停留在注册页，显示服务端返回的提示。
                Toast.makeText(
                    this@RegisterActivity,
                    response.msg.ifEmpty { getString(R.string.toast_error_register) },
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }
            // 注册成功后返回登录页，并回填新注册的用户名。
            setResult(
                Activity.RESULT_OK,
                Intent().putExtra(EXTRA_USERNAME, username)
            )
            finish()
        }
    }

    companion object {
        // 返回登录页时携带新注册用户名的键。
        const val EXTRA_USERNAME = "extra_username"
    }
}
