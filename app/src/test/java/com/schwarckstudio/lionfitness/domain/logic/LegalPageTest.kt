package com.schwarckstudio.lionfitness.domain.logic

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.title
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LegalPageTest {
    @Test
    fun `every sentence that asks to accept names both pages once, in both languages`() {
        listOf("es", "en").forEach { language ->
            val texts = ApplicationProvider.getApplicationContext<Context>().let { it.createConfigurationContext(Configuration(it.resources.configuration).apply { setLocale(Locale.forLanguageTag(language)) }) }
            val names = LegalPage.entries.map { texts.getString(it.title) }
            listOf(R.string.legal_accept_account, R.string.legal_accept_community, R.string.legal_accept_gym).forEach { sentence ->
                val said = texts.getString(sentence, *names.toTypedArray())
                names.forEach { assertEquals("$language: $said", 2, said.split(it).size) }
            }
        }
    }

    @Test
    fun `the pages live in the studio web over https`() {
        LegalPage.entries.forEach { assertTrue(it.url, it.url.startsWith("https://schwarckdev.com/lionfitness/")) }
        assertEquals(LegalPage.entries.size, LegalPage.entries.map { it.url }.toSet().size)
    }
}
