package com.wolff.rickipedia.application

import android.content.Context
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.core.content.edit

interface AppConfig {
    val env: Env
}

internal class AppConfigImpl(private val context: Context) : AppConfig {
    companion object {
        private const val APP_CONFIG_KEY = "AppConfig"
        private const val APP_MODE_VALUE = "AppMode"
    }

    private val sharedPreferences =
        context.getSharedPreferences(APP_CONFIG_KEY, Context.MODE_PRIVATE)

    override val env: Env
        get() {
            val appModeRawValue = sharedPreferences.getString(APP_MODE_VALUE, "")
                .orEmpty()
            return Env.Companion.getAppModeFromRawValue(appModeRawValue)
        }

    internal fun updateEnv(env: Env) {
        sharedPreferences.edit {
            putString(APP_MODE_VALUE, env.raw)
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface AppConfigManagerEntryPoint {
    fun appConfig(): AppConfig
}

internal fun Context.getAppConfigManagerEntryPoint(): AppConfigManagerEntryPoint {
    return EntryPointAccessors.fromApplication(
        applicationContext,
        AppConfigManagerEntryPoint::class.java
    )
}

object AppConfigManager {
    private val _appConfigUpdated = MutableStateFlow(false)
    val appConfigUpdated = _appConfigUpdated.asStateFlow()

    fun setEnvironment(context: Context, env: Env) {
        val appConfigImpl = context.getAppConfigManagerEntryPoint().appConfig() as AppConfigImpl
        appConfigImpl.updateEnv(env)
    }
}
