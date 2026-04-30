package com.wolff.rickipedia.application

/*
 Right now we only have one environment, but this is here to make it easier to add more in the future if we need to.
*/
enum class Env(val raw: String) {
    PROD("prod"),
    DEV("dev");

    companion object {
        @JvmStatic
        fun getAppModeFromRawValue(raw: String): Env {
            return when (raw) {
                PROD.raw -> PROD
                DEV.raw -> DEV
                else -> DEV // defaulting to DEV since it's safer to have more logging
            }
        }
    }
}
