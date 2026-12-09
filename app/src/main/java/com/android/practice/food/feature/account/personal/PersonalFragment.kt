package com.android.practice.food.feature.account.personal

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.android.practice.food.R
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.core.ui.component.titlebar.TitleBarFragment
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.databinding.FragmentPersonalBinding
import com.android.practice.food.feature.account.AccountManager
import com.android.practice.food.feature.account.login.LoginActivity
import com.android.practice.food.feature.account.personal.edit.UserInfoEditActivity

class PersonalFragment : BaseFragment() {

    private lateinit var binding: FragmentPersonalBinding

    // 访问个人中心布局中的标题栏 Fragment
    private lateinit var titleBarFragment: TitleBarFragment

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_personal,
            container,
            false
        )
        binding.lifecycleOwner = viewLifecycleOwner
        // 标题栏位于 PersonalFragment 的视图内部
        titleBarFragment = childFragmentManager
            .findFragmentById(R.id.title_bar_fragment) as TitleBarFragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        titleBarFragment.setTitle(getString(R.string.title_personal))
        binding.userInfoLayout.setOnClickListener {
            openUserInfoEditPage()
        }
        binding.editBtn.setOnClickListener {
            openUserInfoEditPage()
        }
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmDialog()
        }
    }

    // 页面每次重新显示时读取最新的本地用户资料
    override fun onResume() {
        super.onResume()
        val userInfo = AccountManager.getUserInfo()
        binding.userInfoData = userInfo
        ImageLoader.load(
            imageView = binding.avatar,
            source = userInfo?.avatarPath,
            placeholder = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.img_default_avatar
            ),
            fallbackDrawable = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.img_default_avatar
            ),
            roundingRadiusDp = 40
        )
    }

    private fun openUserInfoEditPage() {
        startActivity(Intent(requireContext(), UserInfoEditActivity::class.java))
    }

    private fun showLogoutConfirmDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.title_logout_confirm)
            .setMessage(R.string.message_logout_confirm)
            .setNegativeButton(R.string.alert_negative_button_text, null)
            .setPositiveButton(R.string.alert_positive_button_text) { _, _ ->
                logout()
            }
            .show()
    }

    private fun logout() {
        // 清除本地账号数据
        AccountManager.logout()
        // 打开登录页并清空原任务栈
        startActivity(
            Intent(requireContext(), LoginActivity::class.java)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                )
        )
        // 结束当前主页面
        requireActivity().finish()
    }
}
