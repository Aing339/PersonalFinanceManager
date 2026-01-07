package com.ac.a202305100129.personalfinancemanager.ui.add

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.*
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.ac.a202305100129.personalfinancemanager.R
import com.ac.a202305100129.personalfinancemanager.data.db.entity.Transaction
import com.ac.a202305100129.personalfinancemanager.databinding.FragmentAddTransactionBinding
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!

    // 这个 ViewModel 现在负责本页面的所有操作：增、删、改
    private lateinit var addTransactionViewModel: AddTransactionViewModel
    private var tempImageUriForCamera: Uri? = null

    private val args: AddTransactionFragmentArgs by navArgs()
    private var currentTransaction: Transaction? = null
    private var isEditMode = false

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { /*...*/ }
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { /*...*/ }
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { /*...*/ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        addTransactionViewModel = ViewModelProvider(this).get(AddTransactionViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isEditMode = args.transactionId != -1
        if (isEditMode) {
            addTransactionViewModel.getTransactionById(args.transactionId).observe(viewLifecycleOwner) { transaction ->
                if (transaction != null) {
                    currentTransaction = transaction
                    populateUI(transaction)
                }
            }
        }

        binding.buttonSave.setOnClickListener { saveOrUpdateTransaction() }
        binding.buttonOcr.setOnClickListener { checkCameraPermissionAndShowDialog() }
    }

    private fun populateUI(transaction: Transaction) {
        binding.editTextAmount.setText(transaction.amount.toString())
        binding.editTextCategory.setText(transaction.category)
        binding.editTextDescription.setText(transaction.description)
        if (transaction.type == "income") {
            binding.radioButtonIncome.isChecked = true
        } else {
            binding.radioButtonExpense.isChecked = true
        }
    }

    private fun saveOrUpdateTransaction() {
        val amountStr = binding.editTextAmount.text.toString()
        val category = binding.editTextCategory.text.toString()
        val description = binding.editTextDescription.text.toString()

        if (amountStr.isBlank() || category.isBlank()) {
            Toast.makeText(context, "金额和分类不能为空", Toast.LENGTH_SHORT).show()
            return
        }
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(context, "请输入有效的金额", Toast.LENGTH_SHORT).show()
            return
        }
        val type = if (binding.radioButtonIncome.isChecked) "income" else "expense"

        if (isEditMode && currentTransaction != null) {
            val updatedTransaction = currentTransaction!!.copy(
                amount = amount,
                category = category,
                description = description,
                type = type
            )
            addTransactionViewModel.update(updatedTransaction)
            Toast.makeText(context, "更新成功", Toast.LENGTH_SHORT).show()
        } else {
            val newTransaction = Transaction(
                amount = amount,
                category = category,
                description = description,
                date = Date(),
                type = type
            )
            addTransactionViewModel.insert(newTransaction)
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
        }
        findNavController().navigateUp()
    }

private fun checkCameraPermissionAndShowDialog() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                showImageSourceDialog()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun showImageSourceDialog() {
        AlertDialog.Builder(requireContext()).setTitle("选择图片来源").setItems(arrayOf("拍照", "从相册选择")) { _, which ->
            if (which == 0) takePicture() else pickImageFromGallery()
        }.show()
    }

    private fun pickImageFromGallery() {
        pickImageLauncher.launch("image/*")
    }

    private fun takePicture() {
        tempImageUriForCamera = createImageFileUri()
        takePictureLauncher.launch(tempImageUriForCamera)
    }

    private fun createImageFileUri(): Uri {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val imageFile = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(requireContext(), "com.ac.a202305100129.personalfinancemanager.fileprovider", imageFile)
    }

    private fun recognizeImage(uri: Uri) {
        Toast.makeText(context, "正在识别...", Toast.LENGTH_SHORT).show()

        val image: InputImage
        try {
            image = InputImage.fromFilePath(requireContext(), uri)
            val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    parseOcrResult(visionText.text)
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                    Toast.makeText(context, "识别失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }

        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "读取图片失败", Toast.LENGTH_SHORT).show()
        }
    }

    private fun parseOcrResult(text: String) {
        val pattern = Pattern.compile("([\\d,]+\\.?\\d*)")
        val matcher = pattern.matcher(text)
        var maxAmount = 0.0
        while (matcher.find()) {
            try {
                val amountStr = matcher.group(1)?.replace(",", "") ?: "0"
                val amount = amountStr.toDouble()
                if (amount > maxAmount) maxAmount = amount
            } catch (e: NumberFormatException) { /* 忽略 */ }
        }
        if (maxAmount > 0) {
            binding.editTextAmount.setText(maxAmount.toString())
            Toast.makeText(context, "金额已自动填充", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "未识别到有效金额", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveTransaction() {
        val amountStr = binding.editTextAmount.text.toString()
        val category = binding.editTextCategory.text.toString()
        if (amountStr.isBlank() || category.isBlank()) {
            Toast.makeText(context, "金额和分类不能为空", Toast.LENGTH_SHORT).show()
            return
        }
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(context, "请输入有效的金额", Toast.LENGTH_SHORT).show()
            return
        }
        val transaction = Transaction(
            amount = amount,
            category = category,
            description = binding.editTextDescription.text.toString(),
            date = Date(),
            type = if (binding.radioButtonExpense.isChecked) "expense" else "income"
        )
        addTransactionViewModel.insert(transaction)
        findNavController().navigateUp()
        Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        if (isEditMode) {
            inflater.inflate(R.menu.menu_edit_transaction, menu)
        }
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_delete -> {
                showDeleteConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("确认删除")
            .setMessage("您确定要删除这笔账单吗？此操作无法撤销。")
            .setPositiveButton("删除") { _, _ ->
                currentTransaction?.let {
                    // ========================================================
                    //  核心修正：调用本页面自己的 ViewModel 来执行删除
                    // ========================================================
                    addTransactionViewModel.delete(it)
                    Toast.makeText(context, "删除成功", Toast.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }
}

