package com.example.dailycooking

data class Recipe(
    var id: Int = 0,
    var title: String,
    var category: String,
    var prepTime: String,
    var ingredients: String,
    var steps: String,
    var videoUrl: String,
    var rating: Float,
    var imageUrl: String = "" // Kolom baru untuk gambar tampilan awal
)