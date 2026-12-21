package com.sree.museum.detail.data

import retrofit2.http.GET
import retrofit2.http.Path

interface MuseumDetailApi {
    @GET("v1/objects/{id}")
    suspend fun getMuseumDetail(@Path("id") id: Int): MuseumDetailResponse
}
