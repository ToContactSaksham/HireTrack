package com.hiretrack.app.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** Free public job board API, no key required: https://www.arbeitnow.com/blog/job-board-api */
interface JobApi {
    @GET("api/job-board-api")
    suspend fun getJobs(@Query("page") page: Int): JobResponseDto

    companion object {
        const val BASE_URL = "https://www.arbeitnow.com/"

        fun create(baseUrl: String = BASE_URL, debug: Boolean = false): JobApi {
            val client = OkHttpClient.Builder().apply {
                if (debug) {
                    addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                }
            }.build()
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(JobApi::class.java)
        }
    }
}
