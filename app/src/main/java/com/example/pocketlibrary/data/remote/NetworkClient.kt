package com.example.pocketlibrary.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object NetworkClient {
    private const val BASE_URL = "https://openlibrary.org/"

    fun create(): OpenLibraryApi {
        // 🔧 Add this line — required for Kotlin data classes
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi)) // ✅ use the Moshi with the Kotlin factory
            .build()
            .create(OpenLibraryApi::class.java)
    }
}

fun coverUrl(coverI: Int?, size: String = "M"): String? =
    coverI?.let { "https://covers.openlibrary.org/b/id/${it}-$size.jpg" }
