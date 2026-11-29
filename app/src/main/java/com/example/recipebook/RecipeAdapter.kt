package com.example.recipebook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecipeAdapter(
    private var items: List<Any>,
    private val onRecipeClick: (Recipe) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_FLAVOR = 0
        private const val TYPE_RECIPE = 1
    }

    class FlavorTitleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.flavor_title)
    }

    class RecipeTitleViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.recipe_title)
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is FlavorTitle -> TYPE_FLAVOR
            is Recipe -> TYPE_RECIPE
            else -> throw IllegalArgumentException("Unknown item type at position $position")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_FLAVOR) {
            val view = inflater.inflate(R.layout.item_flavor_title, parent, false)
            FlavorTitleViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_recipe_title, parent, false)
            RecipeTitleViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is FlavorTitle -> {
                (holder as FlavorTitleViewHolder).titleTextView.text = item.title
            }
            is Recipe -> {
                val recipeHolder = holder as RecipeTitleViewHolder
                recipeHolder.titleTextView.text = item.title
                recipeHolder.itemView.setOnClickListener {
                    onRecipeClick(item)
                }
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<Any>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun getItem(position: Int): Any = items[position]
}
