package com.example.dailycooking

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecipeAdapter(private var recipeList: ArrayList<Recipe>) :
    RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRecipeTitle: TextView = itemView.findViewById(R.id.tvRecipeTitle)
        val tvRecipeCategory: TextView = itemView.findViewById(R.id.tvRecipeCategory)
        val tvRecipePrepTime: TextView = itemView.findViewById(R.id.tvRecipePrepTime)
        val tvRecipeRating: TextView = itemView.findViewById(R.id.tvRecipeRating)
        val imgRecipe: ImageView = itemView.findViewById(R.id.imgRecipePlaceholder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val currentRecipe = recipeList[position]
        holder.tvRecipeTitle.text = currentRecipe.title
        holder.tvRecipeCategory.text = currentRecipe.category
        holder.tvRecipePrepTime.text = "⏱ ${currentRecipe.prepTime}"
        holder.tvRecipeRating.text = "⭐ ${currentRecipe.rating}"

        if (currentRecipe.imageUrl.isNotEmpty()) {
            try {
                holder.imgRecipe.setImageURI(Uri.parse(currentRecipe.imageUrl))
            } catch (e: Exception) {
                holder.imgRecipe.setImageResource(R.drawable.ic_gallery)
            }
        } else {
            holder.imgRecipe.setImageResource(R.drawable.ic_gallery)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailRecipeActivity::class.java)
            intent.putExtra("RECIPE_ID", currentRecipe.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = recipeList.size

    fun updateData(newList: ArrayList<Recipe>) {
        recipeList = newList
        notifyDataSetChanged()
    }
}