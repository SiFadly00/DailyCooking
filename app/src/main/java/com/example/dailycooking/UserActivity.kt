package com.example.dailycooking

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class UserActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var manageAdapter: ManageRecipeAdapter
    private lateinit var rvManageRecipes: RecyclerView
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        dbHelper = DatabaseHelper(this)
        rvManageRecipes = findViewById(R.id.rvManageRecipes)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        rvManageRecipes.layoutManager = LinearLayoutManager(this)

        // Pilih menu User secara default
        bottomNavigation.selectedItemId = R.id.nav_profile

        val btnAdd: MaterialButton = findViewById(R.id.btnAddRecipe)
        btnAdd.setOnClickListener {
            val intent = Intent(this, AddEditRecipeActivity::class.java)
            startActivity(intent)
        }

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    finish() // Kembali ke MainActivity
                    true
                }
                R.id.nav_profile -> {
                    true
                }
                else -> false
            }
        }

        loadManageData()
    }

    private fun loadManageData() {
        val recipeList = dbHelper.getAllRecipes()
        if (!::manageAdapter.isInitialized) {
            manageAdapter = ManageRecipeAdapter(recipeList,
                onEditClick = { recipe ->
                    val intent = Intent(this, AddEditRecipeActivity::class.java)
                    intent.putExtra("RECIPE_ID", recipe.id)
                    startActivity(intent)
                },
                onDeleteClick = { recipe ->
                    showDeleteConfirmDialog(recipe)
                }
            )
            rvManageRecipes.adapter = manageAdapter
        } else {
            manageAdapter.updateData(recipeList)
        }
    }

    private fun showDeleteConfirmDialog(recipe: Recipe) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Resep")
            .setMessage("Apakah Anda yakin ingin menghapus '${recipe.title}'?")
            .setPositiveButton("Ya, Hapus") { _, _ ->
                val result = dbHelper.deleteRecipe(recipe.id)
                if (result > 0) {
                    Toast.makeText(this, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadManageData()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        bottomNavigation.selectedItemId = R.id.nav_profile
        loadManageData()
    }
}
