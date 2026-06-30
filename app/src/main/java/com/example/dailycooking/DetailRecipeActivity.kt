package com.example.dailycooking

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.MediaController
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity

class DetailRecipeActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvDetailTitle: TextView
    private lateinit var tvDetailCategory: TextView
    private lateinit var tvDetailPrepTime: TextView
    private lateinit var tvDetailRating: TextView
    private lateinit var tvDetailIngredients: TextView
    private lateinit var tvDetailSteps: TextView
    private lateinit var tvVideoLabel: TextView
    private lateinit var videoView: VideoView
    private lateinit var imgDetail: ImageView
    private lateinit var ratingBarDetail: RatingBar
    private lateinit var btnSubmitRating: Button

    private var currentRecipeId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_recipe)

        dbHelper = DatabaseHelper(this)

        tvDetailTitle = findViewById(R.id.tvDetailTitle)
        tvDetailCategory = findViewById(R.id.tvDetailCategory)
        tvDetailPrepTime = findViewById(R.id.tvDetailPrepTime)
        tvDetailRating = findViewById(R.id.tvDetailRating)
        tvDetailIngredients = findViewById(R.id.tvDetailIngredients)
        tvDetailSteps = findViewById(R.id.tvDetailSteps)
        tvVideoLabel = findViewById(R.id.tvVideoLabel)
        videoView = findViewById(R.id.videoView)
        imgDetail = findViewById(R.id.imgDetail)
        ratingBarDetail = findViewById(R.id.ratingBarDetail)
        btnSubmitRating = findViewById(R.id.btnSubmitRating)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val recipeId = intent.getIntExtra("RECIPE_ID", -1)
        if (recipeId != -1) {
            currentRecipeId = recipeId
            loadRecipeDetails(recipeId)
        } else {
            Toast.makeText(this, "Gagal memuat data resep", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadRecipeDetails(id: Int) {
        val recipe = dbHelper.getRecipeById(id)

        if (recipe != null) {
            tvDetailTitle.text = recipe.title
            tvDetailCategory.text = recipe.category
            tvDetailPrepTime.text = "⏱ ${recipe.prepTime}"
            tvDetailRating.text = "⭐ ${recipe.rating}"
            ratingBarDetail.rating = recipe.rating
            tvDetailIngredients.text = recipe.ingredients
            tvDetailSteps.text = recipe.steps

            if (recipe.imageUrl.isNotEmpty()) {
                imgDetail.setImageURI(Uri.parse(recipe.imageUrl))
                imgDetail.visibility = View.VISIBLE
            } else {
                imgDetail.visibility = View.GONE
            }

            if (!recipe.videoUrl.isNullOrEmpty()) {
                try {
                    val videoUri = Uri.parse(recipe.videoUrl)
                    
                    grantUriPermission(packageName, videoUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    
                    videoView.setVideoURI(videoUri)

                    val mediaController = MediaController(this)
                    mediaController.setAnchorView(videoView)
                    videoView.setMediaController(mediaController)
                    
                    videoView.visibility = View.VISIBLE
                    tvVideoLabel.text = "Video Tutorial:"

                    // Dimatikan auto-start agar video tidak langsung putar sendiri
                    videoView.setOnPreparedListener { mp ->
                        mp.isLooping = false
                        // videoView.start() <- Baris ini dihapus/dimatikan
                        mediaController.show(3000) // Tampilkan kontrol selama 3 detik
                    }
                    
                    videoView.setOnErrorListener { _, _, _ ->
                        Toast.makeText(this, "Format video tidak didukung atau akses ditolak", Toast.LENGTH_SHORT).show()
                        false
                    }

                } catch (e: Exception) {
                    videoView.visibility = View.GONE
                    tvVideoLabel.text = "Video Tutorial: Gagal memuat video"
                }
            } else {
                videoView.visibility = View.GONE
                tvVideoLabel.text = "Video Tutorial: Tidak tersedia"
            }

            btnSubmitRating.setOnClickListener {
                val newRating = ratingBarDetail.rating
                if (currentRecipeId != -1) {
                    val result = dbHelper.updateRecipeRating(currentRecipeId, newRating)
                    if (result > 0) {
                        Toast.makeText(this, "Rating berhasil dikirim!", Toast.LENGTH_SHORT).show()
                        tvDetailRating.text = "⭐ $newRating"
                    } else {
                        Toast.makeText(this, "Gagal mengirim rating.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(this, "Data resep tidak ditemukan.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
