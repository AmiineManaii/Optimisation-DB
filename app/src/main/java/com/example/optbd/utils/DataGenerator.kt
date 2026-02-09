package com.example.optbd.utils

import com.example.optbd.data.Product
import kotlin.random.Random

object DataGenerator {
    private val categories = listOf(
        "Electronics", "Clothing", "Books", "Home & Garden",
        "Sports", "Toys", "Food", "Beauty", "Automotive", "Health"
    )

    private val productNames = listOf(
        "Premium", "Deluxe", "Standard", "Basic", "Pro", "Ultra",
        "Classic", "Modern", "Vintage", "Smart", "Eco", "Luxury"
    )

    private val productTypes = listOf(
        "Widget", "Gadget", "Device", "Tool", "Kit", "Set",
        "Bundle", "Package", "Collection", "Series", "Edition", "Model"
    )

    fun generateProducts(count: Int): List<Product> {
        return List(count) { index ->
            val category = categories.random()
            val name = "${productNames.random()} ${productTypes.random()} ${index + 1}"
            val description = "High-quality $name in the $category category. " +
                    "Perfect for everyday use with excellent features and durability. " +
                    "Customer favorite with great reviews and ratings."

            Product(
                id = 0, // Auto-generated
                name = name,
                description = description,
                price = Random.nextDouble(10.0, 1000.0),
                category = category,
                stock = Random.nextInt(0, 500),
                rating = Random.nextDouble(3.0, 5.0),
                imageUrl = "https://tse2.mm.bing.net/th/id/OIP.9E8Yuxtg4LBoXCQ_CM3n6gHaHa?rs=1&pid=ImgDetMain&o=7&rm=3"
            )
        }
    }
}
