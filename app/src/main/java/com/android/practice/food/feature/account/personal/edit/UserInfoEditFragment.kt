package com.android.practice.food.feature.account.personal.edit

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.android.practice.food.R
import com.android.practice.food.core.network.FoodApiClient
import com.android.practice.food.core.ui.base.BaseFragment
import com.android.practice.food.core.ui.component.dialog.LoadingDialog
import com.android.practice.food.core.ui.component.titlebar.TitleBarFragment
import com.android.practice.food.core.ui.image.ImageLoader
import com.android.practice.food.data.model.UserInfoData
import com.android.practice.food.databinding.FragmentUserInfoEditBinding
import com.android.practice.food.feature.account.AccountManager
import com.yalantis.ucrop.UCrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class UserInfoEditFragment : BaseFragment() {

    private lateinit var binding: FragmentUserInfoEditBinding

    private lateinit var titleBarFragment: TitleBarFragment

    // 保存本次裁剪产生的临时文件
    private var cropOutputFile: File? = null

    // 选择图片：系统相册选择器不需要存储权限
    private val pickAvatarLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            startAvatarCrop(uri)
        }
    }

    // 接收 uCrop 返回的裁剪结果
    private val cropAvatarLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        handleCropResult(result.resultCode, result.data)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_user_info_edit,
            container,
            false
        )
        binding.lifecycleOwner = viewLifecycleOwner
        // 标题栏位于当前 Fragment 的视图内部
        titleBarFragment = childFragmentManager
            .findFragmentById(R.id.title_bar_fragment) as TitleBarFragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        titleBarFragment.setTitle(getString(R.string.title_user_info_edit))
        titleBarFragment.showBackButton {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.avatarItem.setOnClickListener {
            pickAvatarLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }
        binding.usernameItem.setOnClickListener {
            showUsernameDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        showUserInfo()
    }

    override fun onDestroyView() {
        // 兜底清理，避免缓存目录残留临时文件
        clearCropOutputFile()
        super.onDestroyView()
    }

    // 回显本地保存的用户资料
    private fun showUserInfo() {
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
            roundingRadiusDp = 30
        )
    }

    // 用户名编辑对话框
    private fun showUsernameDialog() {
        val currentUserInfo = AccountManager.getUserInfo() ?: return
        val input = EditText(requireContext()).apply {
            hint = getString(R.string.hint_input_username)
            setSingleLine()
            setText(currentUserInfo.username)
            setSelection(text?.length ?: 0)
        }
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.title_edit_username)
            .setView(input)
            .setNegativeButton(R.string.alert_negative_button_text, null)
            .setPositiveButton(R.string.alert_positive_button_text, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val username = input.text?.toString()?.trim().orEmpty()
                if (username.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        R.string.toast_lack_of_username,
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                // 用户名没有变化时不发起无意义的请求
                if (username == currentUserInfo.username) {
                    dialog.dismiss()
                    return@setOnClickListener
                }
                dialog.dismiss()
                updateUsername(username, currentUserInfo)
            }
        }
        dialog.show()
    }

    // 调用修改个人信息接口，成功后再同步本地资料
    private fun updateUsername(
        username: String,
        currentUserInfo: UserInfoData
    ) {
        val loadingDialog = LoadingDialog(
            requireContext(),
            getString(R.string.message_updating_username)
        )
        loadingDialog.show()

        viewLifecycleOwner.lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) {
                FoodApiClient.updateUserInfo(
                    token = currentUserInfo.token,
                    username = username
                )
            }
            loadingDialog.dismiss()
            if (!response.success) {
                Toast.makeText(
                    requireContext(),
                    response.msg.ifEmpty {
                        getString(R.string.toast_update_username_failed)
                    },
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }
            AccountManager.updateUserInfo(
                currentUserInfo.copy(username = username)
            )
            showUserInfo()
        }
    }

    // 把选中的图片送进 1:1 裁剪页
    private fun startAvatarCrop(sourceUri: Uri) {
        // 每次裁剪前清理上一次的临时文件
        clearCropOutputFile()

        // 裁剪结果写入应用缓存目录
        val outputFile = File.createTempFile(
            "avatar_crop_",
            ".jpg",
            requireContext().cacheDir
        )
        cropOutputFile = outputFile

        val options = UCrop.Options().apply {
            setCompressionFormat(Bitmap.CompressFormat.JPEG)
            setCompressionQuality(90)
            // 圆形遮罩只影响裁剪界面的显示
            setCircleDimmedLayer(true)
        }

        // 把裁剪比例固定为 1:1，并限制结果图片的最大边长
        val cropIntent = UCrop.of(sourceUri, Uri.fromFile(outputFile))
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(800, 800)
            .withOptions(options)
            .getIntent(requireContext())
            // 允许裁剪页读取选择的图片并写入目标文件
            .addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )

        cropAvatarLauncher.launch(cropIntent)
    }

    private fun handleCropResult(resultCode: Int, data: Intent?) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                // 裁剪成功，确认输出文件有效后再上传
                val outputUri = data?.let(UCrop::getOutput)
                val outputFile = cropOutputFile
                if (outputUri == null || outputFile == null || !outputFile.exists()) {
                    showCropError()
                    clearCropOutputFile()
                    return
                }
                uploadAvatar(outputFile)
            }
            // 裁剪失败
            UCrop.RESULT_ERROR -> {
                showCropError()
                clearCropOutputFile()
            }
            // 用户取消，只清理临时文件
            else -> clearCropOutputFile()
        }
    }

    private fun showCropError() {
        Toast.makeText(
            requireContext(),
            R.string.toast_crop_avatar_failed,
            Toast.LENGTH_SHORT
        ).show()
    }

    // 先上传文件取得图片地址，再把它保存为账号头像
    private fun uploadAvatar(file: File) {
        val currentUserInfo = AccountManager.getUserInfo() ?: run {
            clearCropOutputFile()
            return
        }

        val loadingDialog = LoadingDialog(
            requireContext(),
            getString(R.string.message_updating_avatar)
        )
        loadingDialog.show()

        viewLifecycleOwner.lifecycleScope.launch {
            // 第一步：上传文件，取得服务端返回的图片地址
            val uploadResponse = withContext(Dispatchers.IO) {
                FoodApiClient.uploadFile(currentUserInfo.token, file)
            }

            if (!uploadResponse.success || uploadResponse.data?.url.isNullOrEmpty()) {
                loadingDialog.dismiss()
                Toast.makeText(
                    requireContext(),
                    uploadResponse.msg.ifEmpty {
                        getString(R.string.toast_upload_avatar_failed)
                    },
                    Toast.LENGTH_SHORT
                ).show()
                clearCropOutputFile()
                return@launch
            }

            // 第二步：把图片地址保存为账号头像
            val avatarPath = uploadResponse.data?.url.orEmpty()
            val updateResponse = withContext(Dispatchers.IO) {
                FoodApiClient.updateUserInfo(
                    token = currentUserInfo.token,
                    avatarPath = avatarPath
                )
            }
            loadingDialog.dismiss()

            if (!updateResponse.success) {
                Toast.makeText(
                    requireContext(),
                    updateResponse.msg.ifEmpty {
                        getString(R.string.toast_update_avatar_failed)
                    },
                    Toast.LENGTH_SHORT
                ).show()
                clearCropOutputFile()
                return@launch
            }

            // 两次请求都成功后，再同步本地资料和页面头像
            AccountManager.updateUserInfo(
                currentUserInfo.copy(avatarPath = avatarPath)
            )
            showUserInfo()
            clearCropOutputFile()
        }
    }

    private fun clearCropOutputFile() {
        cropOutputFile?.takeIf(File::exists)?.delete()
        cropOutputFile = null
    }
}
