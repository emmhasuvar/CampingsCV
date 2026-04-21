package com.example.campingscv

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object API {
    val retrofitService: SimpleService by lazy {

        Retrofit.Builder()
            .baseUrl("https://dadesobertes.gva.es/api/3/action/")
            .addConverterFactory(
                MoshiConverterFactory.create(
                    Moshi.Builder()
                        .add(KotlinJsonAdapterFactory())
                        .build()
                )
            )
            .build()
            .create(SimpleService::class.java)
    }
}