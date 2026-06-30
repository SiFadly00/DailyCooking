package com.example.dailycooking

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class AddEditRecipeActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etTitle: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var etPrepTime: EditText
    private lateinit var etIngredients: EditText
    private lateinit var etSteps: EditText
    private lateinit var btnPickVideo: Button
    private lateinit var tvVideoStatus: TextView
    private lateinit var btnSave: Button
    private lateinit var tvHeaderTitle: TextView
    private lateinit var btnBack: ImageView
    private lateinit var imgPreview: ImageView
    private lateinit var btnPickImage: ImageButton

    private var selectedVideoUriString: String = ""
    private var selectedImageUriString: String = ""
    private var isEditMode = false
    private var recipeId = -1

    private val categories = arrayOf("Makanan", "Minuman", "Cemilan")

    // Fungsi pilih video dari galery
    private val pickVideoLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                selectedVideoUriString = uri.toString()
                tvVideoStatus.text = "Video terlampir"
                tvVideoStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            } catch (e: SecurityException) {
                Toast.makeText(this, "Gagal mendapatkan izin akses video.", Toast.LENGTH_SHORT).show()
                selectedVideoUriString = uri.toString() // Tetap simpan, mungkin masih bisa diputar sekali
            }
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                selectedImageUriString = uri.toString()
                imgPreview.setImageURI(uri)
            } catch (e: SecurityException) {
                selectedImageUriString = uri.toString()
                imgPreview.setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_recipe)

        dbHelper = DatabaseHelper(this)

        etTitle = findViewById(R.id.etTitle)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        etPrepTime = findViewById(R.id.etPrepTime)
        etIngredients = findViewById(R.id.etIngredients)
        etSteps = findViewById(R.id.etSteps)
        btnPickVideo = findViewById(R.id.btnPickVideo)
        tvVideoStatus = findViewById(R.id.tvVideoStatus)
        btnSave = findViewById(R.id.btnSave)
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        btnBack = findViewById(R.id.btnBack)
        imgPreview = findViewById(R.id.imgPreview)
        btnPickImage = findViewById(R.id.btnPickImage)

        // Setup Spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        btnBack.setOnClickListener { finish() }

        recipeId = intent.getIntExtra("RECIPE_ID", -1)
        if (recipeId != -1) {
            isEditMode = true
            loadRecipeData(recipeId)
            btnSave.text = "Update Resep"
            tvHeaderTitle.text = "Update Resep"
        } else {
            tvHeaderTitle.text = "Tambah Resep"
        }

        btnPickVideo.setOnClickListener { pickVideoLauncher.launch("video/*") }
        btnPickImage.setOnClickListener { pickImageLauncher.launch("image/*") }

        btnSave.setOnClickListener { showConfirmationDialog() }
    }

    private fun loadRecipeData(id: Int) {
        val recipe = dbHelper.getRecipeById(id)
        if (recipe != null) {
            etTitle.setText(recipe.title)
            val catIndex = categories.indexOf(recipe.category)
            if (catIndex != -1) spinnerCategory.setSelection(catIndex)
            
            etPrepTime.setText(recipe.prepTime)
            etIngredients.setText(recipe.ingredients)
            etSteps.setText(recipe.steps)
            selectedVideoUriString = recipe.videoUrl
            selectedImageUriString = recipe.imageUrl
            
            if (selectedVideoUriString.isNotEmpty()) {
                tvVideoStatus.text = "Video terlampir"
                tvVideoStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            }
            if (selectedImageUriString.isNotEmpty()) {
                imgPreview.setImageURI(Uri.parse(selectedImageUriString))
            }
        }
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle(if (isEditMode) "Update Resep" else "Simpan Resep")
            .setMessage("Apakah Anda yakin data sudah benar?")
            .setPositiveButton("Ya") { _, _ -> saveRecipe() }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveRecipe() {
        val title = etTitle.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()
        val prepTime = etPrepTime.text.toString().trim()
        val ingredients = etIngredients.text.toString().trim()
        val steps = etSteps.text.toString().trim()

        if (title.isEmpty() || ingredients.isEmpty() || steps.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi data!", Toast.LENGTH_SHORT).show()
            return
        }

        val recipe = Recipe(
            id = if (isEditMode) recipeId else 0,
            title = title,
            category = category,
            prepTime = prepTime,
            ingredients = ingredients,
            steps = steps,
            videoUrl = selectedVideoUriString,
            rating = if (isEditMode) {
                dbHelper.getRecipeById(recipeId)?.rating ?: 0f
            } else {
                0f
            },
            imageUrl = selectedImageUriString
        )

        val result = if (isEditMode) dbHelper.updateRecipe(recipe).toLong() else dbHelper.addRecipe(recipe)

        if (result > -1) {
            Toast.makeText(this, if (isEditMode) "Resep diperbarui!" else "Resep disimpan!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Terjadi kesalahan.", Toast.LENGTH_SHORT).show()
        }
    }
}
