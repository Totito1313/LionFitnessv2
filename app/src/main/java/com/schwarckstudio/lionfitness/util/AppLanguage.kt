package com.schwarckstudio.lionfitness.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

/**
 * El idioma de la app. Manda el de Ajustes; aquí se guarda una copia que se puede leer
 * al instante, porque la actividad lo necesita antes de poder esperar a nada.
 */
object AppLanguage {
    /** El de la pantalla abierta. Antes de abrir ninguna, el del sistema. */
    @Volatile
    private var active: String? = null
    val locale: Locale get() = active?.let { if (it == Locale.getDefault().language) Locale.getDefault() else Locale.forLanguageTag(it) } ?: Locale.getDefault()

    private const val FILE = "app_language"
    private const val KEY = "language"

    /** La app está en español e inglés. */
    val deviceDefault: String get() = if (Resources.getSystem().configuration.locales[0].language == "en") "en" else "es"

    fun current(context: Context): String = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null) ?: deviceDefault

    fun save(context: Context, language: String) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, language).apply()

    /** Si el teléfono ya está en ese idioma no se toca: así se respeta también la región. */
    fun wrap(base: Context): Context {
        val language = current(base)
        active = language
        if (base.resources.configuration.locales[0].language == language) return base
        return base.createConfigurationContext(Configuration(base.resources.configuration).apply { setLocale(Locale.forLanguageTag(language)) })
    }
}

/** Para los nombres que viven en el código y no en los textos de la app, como los de los músculos. */
fun inLanguage(es: String, en: String): String = if (AppLanguage.locale.language == "en") en else es
