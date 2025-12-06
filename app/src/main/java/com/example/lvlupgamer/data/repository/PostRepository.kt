package com.example.lvlupgamer.data.repository
import com.example.lvlupgamer.data.model.Post
import com.example.lvlupgamer.remote.RetrofitInstance

// Este repositorio se encarga de acceder a los datos usando Retrofit
class PostRepository {

    // Función que obtiene los posts desde la API
    suspend fun getPosts(): List<Post> {
        return RetrofitInstance.api.getPosts()
    }
}
