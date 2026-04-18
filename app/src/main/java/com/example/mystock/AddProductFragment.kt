package com.example.mystock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class AddProductFragment : Fragment() {

    private lateinit var db: AppDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_product, container, false)
        db = AppDatabase.getDatabase(requireContext())

        val etName = view.findViewById<EditText>(R.id.etProductName)
        val etCategory = view.findViewById<EditText>(R.id.etCategory)
        val etQuantity = view.findViewById<EditText>(R.id.etQuantity)
        val etPrice = view.findViewById<EditText>(R.id.etPrice)
        val btnSave = view.findViewById<Button>(R.id.btnSaveProduct)
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val category = etCategory.text.toString()
            val quantity = etQuantity.text.toString().toIntOrNull() ?: 0
            val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

            if (name.isNotEmpty() && category.isNotEmpty()) {
                val product = Product(name = name, category = category, quantity = quantity, price = price)
                lifecycleScope.launch {
                    db.productDao().insertProduct(product)
                    Toast.makeText(context, "Product Saved!", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            } else {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}