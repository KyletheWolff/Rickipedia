package com.wolff.rickipedia.network

import okhttp3.HttpUrl

private const val BASE_SECOND_LEVEL_DOMAIN = "rickandmortyapi"

/*
    This is another class that if we were to wrap this api and create our own api we can easily add the environment
    here and use an interceptor to swap out the env based on the app config
 */
enum class Host(val domain: String) {
    COM("com");

    val baseUrl: HttpUrl by lazy { getBaseUrl().build() }

    private fun getBaseUrl(): HttpUrl.Builder {
        return HttpUrl.Builder()
            .scheme("https")
            .host(getHostName())
    }

    private fun getHostName(): String {
        return when (this) {
            COM -> "$BASE_SECOND_LEVEL_DOMAIN.$domain"
        }
    }
}
