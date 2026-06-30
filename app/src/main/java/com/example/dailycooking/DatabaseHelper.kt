package com.example.dailycooking

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "DailyCooking.db"
        private const val DATABASE_VERSION = 2 // Versi dinaikkan karena ada kolom baru
        private const val TABLE_RECIPE = "tb_recipe"

        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_PREP_TIME = "prepTime"
        private const val COLUMN_INGREDIENTS = "ingredients"
        private const val COLUMN_STEPS = "steps"
        private const val COLUMN_VIDEO_URL = "videoUrl"
        private const val COLUMN_RATING = "rating"
        private const val COLUMN_IMAGE_URL = "imageUrl" // Kolom baru
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE $TABLE_RECIPE ("
                + "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "$COLUMN_TITLE TEXT, "
                + "$COLUMN_CATEGORY TEXT, "
                + "$COLUMN_PREP_TIME TEXT, "
                + "$COLUMN_INGREDIENTS TEXT, "
                + "$COLUMN_STEPS TEXT, "
                + "$COLUMN_VIDEO_URL TEXT, "
                + "$COLUMN_RATING REAL, "
                + "$COLUMN_IMAGE_URL TEXT)")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db?.execSQL("ALTER TABLE $TABLE_RECIPE ADD COLUMN $COLUMN_IMAGE_URL TEXT DEFAULT ''")
        }
    }

    fun addRecipe(recipe: Recipe): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, recipe.title)
            put(COLUMN_CATEGORY, recipe.category)
            put(COLUMN_PREP_TIME, recipe.prepTime)
            put(COLUMN_INGREDIENTS, recipe.ingredients)
            put(COLUMN_STEPS, recipe.steps)
            put(COLUMN_VIDEO_URL, recipe.videoUrl)
            put(COLUMN_RATING, recipe.rating)
            put(COLUMN_IMAGE_URL, recipe.imageUrl)
        }
        val success = db.insert(TABLE_RECIPE, null, values)
        db.close()
        return success
    }

    fun updateRecipe(recipe: Recipe): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, recipe.title)
            put(COLUMN_CATEGORY, recipe.category)
            put(COLUMN_PREP_TIME, recipe.prepTime)
            put(COLUMN_INGREDIENTS, recipe.ingredients)
            put(COLUMN_STEPS, recipe.steps)
            put(COLUMN_VIDEO_URL, recipe.videoUrl)
            put(COLUMN_RATING, recipe.rating)
            put(COLUMN_IMAGE_URL, recipe.imageUrl)
        }
        return db.update(TABLE_RECIPE, values, "$COLUMN_ID = ?", arrayOf(recipe.id.toString()))
    }

    fun updateRecipeRating(id: Int, rating: Float): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_RATING, rating)
        }
        return db.update(TABLE_RECIPE, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteRecipe(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_RECIPE, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    fun getAllRecipes(): ArrayList<Recipe> {
        val recipeList = ArrayList<Recipe>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_RECIPE ORDER BY $COLUMN_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                recipeList.add(getRecipeFromCursor(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return recipeList
    }

    fun getRecipesByCategory(category: String): ArrayList<Recipe> {
        val recipeList = ArrayList<Recipe>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_RECIPE WHERE $COLUMN_CATEGORY = ? ORDER BY $COLUMN_ID DESC", arrayOf(category))

        if (cursor.moveToFirst()) {
            do {
                recipeList.add(getRecipeFromCursor(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return recipeList
    }

    fun searchRecipes(query: String): ArrayList<Recipe> {
        val recipeList = ArrayList<Recipe>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_RECIPE WHERE $COLUMN_TITLE LIKE ? OR $COLUMN_INGREDIENTS LIKE ?", arrayOf("%$query%", "%$query%"))

        if (cursor.moveToFirst()) {
            do {
                recipeList.add(getRecipeFromCursor(cursor))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return recipeList
    }

    fun getRecipeById(id: Int): Recipe? {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_RECIPE WHERE $COLUMN_ID = ?", arrayOf(id.toString()))
        var recipe: Recipe? = null
        if (cursor.moveToFirst()) {
            recipe = getRecipeFromCursor(cursor)
        }
        cursor.close()
        return recipe
    }

    private fun getRecipeFromCursor(cursor: Cursor): Recipe {
        return Recipe(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
            prepTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PREP_TIME)),
            ingredients = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTS)),
            steps = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STEPS)),
            videoUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VIDEO_URL)),
            rating = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_RATING)),
            imageUrl = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URL))
        )
    }
}
