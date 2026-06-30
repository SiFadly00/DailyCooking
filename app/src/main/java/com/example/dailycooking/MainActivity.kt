package com.example.dailycooking

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recipeAdapter: RecipeAdapter
    private lateinit var rvRecipes: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var tvCategoryTitle: TextView
    private lateinit var categoryDivider: View

    private var currentCategory = "Semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        rvRecipes = findViewById(R.id.rvRecipes)
        etSearch = findViewById(R.id.etSearch)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle)
        categoryDivider = findViewById(R.id.categoryDivider)

        rvRecipes.layoutManager = LinearLayoutManager(this)
        
        // Pilih menu Home secara default
        bottomNavigation.selectedItemId = R.id.nav_home

        // Fitur Pencarian
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.isNullOrEmpty()) {
                    filterByCategory(currentCategory)
                } else {
                    searchRecipes(s.toString())
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter Kategori
        findViewById<MaterialButton>(R.id.btnCatAll).setOnClickListener { filterByCategory("Semua") }
        findViewById<MaterialButton>(R.id.btnCatMakanan).setOnClickListener { filterByCategory("Makanan") }
        findViewById<MaterialButton>(R.id.btnCatMinuman).setOnClickListener { filterByCategory("Minuman") }
        findViewById<MaterialButton>(R.id.btnCatCemilan).setOnClickListener { filterByCategory("Cemilan") }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    filterByCategory("Semua")
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, UserActivity::class.java))
                    false // Biarkan Home tetap terpilih karena kita pindah activity
                }
                else -> false
            }
        }
    }

    private fun filterByCategory(category: String) {
        currentCategory = category
        tvCategoryTitle.text = if (category == "Semua") "Semua Resep" else category
        
        val list = if (category == "Semua") {
            dbHelper.getAllRecipes()
        } else {
            dbHelper.getRecipesByCategory(category)
        }
        
        if (!::recipeAdapter.isInitialized) {
            recipeAdapter = RecipeAdapter(list)
            rvRecipes.adapter = recipeAdapter
        } else {
            recipeAdapter.updateData(list)
        }
    }

    private fun searchRecipes(query: String) {
        val filteredList = dbHelper.searchRecipes(query)
        recipeAdapter.updateData(filteredList)
    }

    override fun onResume() {
        super.onResume()
        bottomNavigation.selectedItemId = R.id.nav_home
        filterByCategory(currentCategory)
    }
}
