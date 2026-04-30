package com.wolff.rickipedia.network.factory

import com.wolff.rickipedia.application.Env
import com.wolff.rickipedia.application.AppConfig
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

open class RetrofitFactory(
    private val appConfig: AppConfig,
    protected val clientBuilder: OkHttpClient.Builder = OkHttpClient.Builder()
) {

    companion object {
        private val networkJson = Json {
            encodeDefaults = true
            ignoreUnknownKeys = true
        }

        private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

        private val connectionPool = ConnectionPool(15, 5, TimeUnit.MINUTES)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (appConfig.env == Env.DEV) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    init {
        clientBuilder.apply {
            cache(null)
            connectionPool(connectionPool)
            retryOnConnectionFailure(true)
            connectTimeout(30, TimeUnit.SECONDS)
            writeTimeout(30, TimeUnit.SECONDS)
            readTimeout(30, TimeUnit.SECONDS)
            addInterceptor(loggingInterceptor)
        }
    }

    fun retrofit(url: HttpUrl, interceptors: Interceptors = Interceptors()): Retrofit {
        interceptors.interceptors.forEach {
            clientBuilder.addInterceptor(it)
        }
        return build(url, clientBuilder).build()
    }

    private fun build(url: HttpUrl, clientBuilder: OkHttpClient.Builder): Retrofit.Builder {
        return Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(networkJson.asConverterFactory(jsonMediaType))
            .addConverterFactory(GsonConverterFactory.create())
            .client(clientBuilder.build())
    }

}

data class Interceptors(val interceptors: Set<Interceptor> = emptySet())
