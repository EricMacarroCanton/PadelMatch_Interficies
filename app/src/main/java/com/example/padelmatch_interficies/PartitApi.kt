package com.example.padelmatch_interficies

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface PartitApi {
    @GET("Partit")
    suspend fun getPartits(): List<Partit>

    @GET("Partit")
    suspend fun getPartitsPerUsuari(
        @Query("id_usuari") idUsuari: String
    ): List<Partit>

    @POST("Partit")
    suspend fun crearPartit(@Body partit: Partit): Partit

    @PUT("Partit/{id}")
    suspend fun actualitzarPartit(
        @Path("id") id: String,
        @Body partit: Partit
    ): Partit

    @DELETE("Partit/{id}")
    suspend fun eliminarPartit(@Path("id") id: String)
}