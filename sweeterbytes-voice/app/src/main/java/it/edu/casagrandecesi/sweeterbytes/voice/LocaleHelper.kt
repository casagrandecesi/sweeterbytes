package it.edu.casagrandecesi.sweeterbytes.voice

import android.content.Context
import android.content.res.Configuration
import android.util.Log
import java.util.*

object LocaleHelper {

    fun setLocale(context: Context, language: String): Context {
        Log.d("LocaleHelper", "Setting locale to: $language")
        return updateResources(context, language)
    }

    private fun updateResources(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }
}
