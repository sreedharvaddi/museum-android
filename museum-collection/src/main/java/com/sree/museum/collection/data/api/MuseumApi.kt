package com.sree.museum.collection.data.api

import com.sree.museum.collection.data.api.model.MuseumItemIdsReponse
import com.sree.museum.collection.data.api.model.MuseumItemResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface MuseumApi {
    @GET("v1/objects/{id}")
    suspend fun getMuseumItemById(@Path("id") id: Int): MuseumItemResponse

    /** Returns every object ID in the collection. */
    @GET("v1/objects")
    suspend fun getMuseumItems(): MuseumItemIdsReponse
}
