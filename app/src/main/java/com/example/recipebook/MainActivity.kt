package com.example.recipebook

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recipebook.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val recipes = mutableListOf<Recipe>()
    private lateinit var recipeAdapter: RecipeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        recipeAdapter = RecipeAdapter(buildDisplayList()) { recipe ->
            showRecipeDialog(recipe)
        }

        binding.mainRecipesList.layoutManager = LinearLayoutManager(this)
        binding.mainRecipesList.adapter = recipeAdapter

        binding.mainAddSavoryButton.setOnClickListener {
            addRecipe(Flavor.SAVORY)
        }

        binding.mainAddSweetButton.setOnClickListener {
            addRecipe(Flavor.SWEET)
        }

        setupSwipeToDelete()
    }

    private fun buildDisplayList(): List<Any> {
        val displayList = mutableListOf<Any>()
        displayList.add(FlavorTitle("Savory"))
        displayList.addAll(recipes.filter { it.flavor == Flavor.SAVORY })
        displayList.add(FlavorTitle("Sweet"))
        displayList.addAll(recipes.filter { it.flavor == Flavor.SWEET })
        return displayList
    }

    private fun addRecipe(flavor: Flavor) {
        val title = binding.mainRecipeTitle.text.toString().trim()
        val description = binding.mainRecipeDescription.text.toString().trim()

        if (title.isNotEmpty()) {
            val recipe = Recipe(title, description, flavor)
            recipes.add(recipe)
            recipeAdapter.updateItems(buildDisplayList())
            binding.mainRecipeTitle.text?.clear()
            binding.mainRecipeDescription.text?.clear()
        }
    }

    private fun showRecipeDialog(recipe: Recipe) {
        AlertDialog.Builder(this)
            .setTitle(recipe.title)
            .setMessage(recipe.description)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun getSwipeDirs(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                if (viewHolder is RecipeAdapter.FlavorTitleViewHolder) {
                    return 0
                }
                return super.getSwipeDirs(recyclerView, viewHolder)
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val item = recipeAdapter.getItem(position)
                    if (item is Recipe) {
                        recipes.remove(item)
                        recipeAdapter.updateItems(buildDisplayList())
                    }
                }
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.mainRecipesList)
    }
}
