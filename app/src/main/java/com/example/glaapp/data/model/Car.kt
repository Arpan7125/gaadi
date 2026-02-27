package com.example.glaapp.data.model

import com.google.gson.annotations.SerializedName

data class Car(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("brand")
    val brand: String,

    @SerializedName("price")
    val price: Double,

    @SerializedName("year")
    val year: Int,

    @SerializedName("color")
    val color: String,

    @SerializedName("image")
    val image: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("mileage")
    val mileage: String? = null
)

data class CarsResponse(
    @SerializedName("cars")
    val cars: List<Car>,

    @SerializedName("success")
    val success: Boolean
)

