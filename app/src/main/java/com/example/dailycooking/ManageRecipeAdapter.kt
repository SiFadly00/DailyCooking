package com.example.dailycooking

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ManageRecipeAdapter(
    private var recipeList: ArrayList<Recipe>,
    private val onEditClick: (Recipe) -> Unit,
    private val onDeleteClick: (Recipe) -> Unit
) : RecyclerView.Adapter<ManageRecipeAdapter.ManageViewHolder>() {

    class ManageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvRecipeTitle)
        val tvCategory: TextView = itemView.findViewById(R.id.tvRecipeCategory)
        val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
        val imgManage: ImageView = itemView.findViewById(R.id.imgManage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_manage_recipe, parent, false)
        return ManageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ManageViewHolder, position: Int) {
        val recipe = recipeList[position]
        holder.tvTitle.text = recipe.title
        holder.tvCategory.text = recipe.category

        if (recipe.imageUrl.isNotEmpty()) {
            holder.imgManage.setImageURI(Uri.parse(recipe.imageUrl))
        } else {
            holder.imgManage.setImageResource(R.drawable.ic_gallery)
        }

        holder.btnEdit.setOnClickListener { onEditClick(recipe) }
        holder.btnDelete.setOnClickListener { onDeleteClick(recipe) }
    }

    override fun getItemCount(): Int = recipeList.size

    fun updateData(newList: ArrayList<Recipe>) {
        recipeList = newList
        notifyDataSetChanged()
    }
}
