package com.example.shoppinglist.ui.shoppinglist

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.R
import com.example.shoppinglist.data.db.ShoppingDatabase
import com.example.shoppinglist.data.db.entities.ShoppingItem
import com.example.shoppinglist.data.repositories.ShoppingRepository
import com.example.shoppinglist.other.ShoppingItemAdapter
import com.google.android.material.floatingactionbutton.FloatingActionButton

// Project By Philipp Lackner
class ShoppingActivity : AppCompatActivity()/*, AddDialogListener*/ {

    lateinit var shoppingViewModel: ShoppingViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_shopping)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val database = ShoppingDatabase/*.invoke*/(this)
        val repository = ShoppingRepository(database)
        val factory = ShoppingViewModelFactory(repository)

        shoppingViewModel = ViewModelProvider(this, factory)
            .get(ShoppingViewModel/*(repository)*/::class.java)
        val adapter = ShoppingItemAdapter(listOf()/*emptyList()*/, shoppingViewModel)

        val rvShoppingItems = findViewById<RecyclerView>(R.id.rvShoppingItems)
        rvShoppingItems.layoutManager = LinearLayoutManager(this)
        rvShoppingItems.adapter = adapter

        repository.getAllShoppingItems().observe(this) {
            adapter.items = it
            adapter.notifyDataSetChanged()
            //adapter.notifyItemChanged(it.size)
        }

        val fab = findViewById<FloatingActionButton>(R.id.fab)

        // 1st method
        /*fab.setOnClickListener {
            AddShoppingItemDialog(
                this,
                object : AddDialogListener {
                    override fun onAddButtonClicked(item: ShoppingItem) {   // This onAddButtonClicked method will be called from AddShoppingItemDialog class.
                        //super.onAddButtonClicked(item)
                        shoppingViewModel.upsert(item)
                    }
                }
            ).show()
        }*/

        // 2nd method
        /*fab.setOnClickListener {
            AddShoppingItemDialog(this)
                .show()
        }*/

        // 3rd method
        fab.setOnClickListener {
            AddShoppingItemDialog(this,
                {
                    shoppingViewModel.upsert(it)
                })
                .show()
        }
    }

    // 2nd method
    // Implementing onAddButtonClicked method from AddDialogListener interface
    /*override fun onAddButtonClicked(item: ShoppingItem) {   // This onAddButtonClicked method will be called from AddShoppingItemDialog class.
        shoppingViewModel.upsert(item)
    }*/
}