package com.example.lvlupgamer.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val precio: Double,
    val descripcion: String,
    val categoria: String,
    // El campo 'imageUrl' ha sido eliminado
)