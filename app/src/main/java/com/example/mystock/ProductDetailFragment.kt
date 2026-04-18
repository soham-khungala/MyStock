package com.example.mystock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch

class ProductDetailFragment : Fragment() {

    private var product: Product? = null
    private lateinit var db: AppDatabase

    companion object {
        fun newInstance(product: Product): ProductDetailFragment {
            val fragment = ProductDetailFragment()
            fragment.product = product
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_product_detail, container, false)
        db = AppDatabase.getDatabase(requireContext())

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val ivImage = view.findViewById<ImageView>(R.id.ivDetailImage)
        val tvName = view.findViewById<TextView>(R.id.tvDetailName)
        val tvCategory = view.findViewById<TextView>(R.id.tvDetailCategory)
        val tvQuantity = view.findViewById<TextView>(R.id.tvDetailQuantity)
        val tvPrice = view.findViewById<TextView>(R.id.tvDetailPrice)
        val btnDelete = view.findViewById<Button>(R.id.btnDetailDelete)

        product?.let { p ->
            tvName.text = p.name
            tvCategory.text = "Category: ${p.category}"
            tvQuantity.text = p.quantity.toString()
            tvPrice.text = "₹${String.format("%.2f", p.price)}"

            if (p.imageUri != null) {
                Glide.with(this).load(p.imageUri).into(ivImage)
            }
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        return view
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product?.name}?")
            .setPositiveButton("Delete") { _, _ ->
                product?.let { p ->
                    lifecycleScope.launch {
                        db.productDao().deleteProduct(p)
                        Toast.makeText(context, "Product Deleted", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}