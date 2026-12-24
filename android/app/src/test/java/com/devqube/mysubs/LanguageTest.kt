package com.devqube.mysubs

import com.devqube.mysubs.data.AppLanguage
import com.devqube.mysubs.data.subscribersWord
import com.devqube.mysubs.widget.formatCount
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Aplikacja mówi po polsku i po angielsku. */
class LanguageTest {

    @After
    fun backToPolish() = AppLanguage.setForTest(polish = true)

    @Test
    fun `liczba i slowo ida za jezykiem`() {
        assertEquals("1\u00A0247\u00A0893 subskrybentów", "${formatCount(1_247_893)} ${subscribersWord(1_247_893)}")
        assertEquals("subskrybent", subscribersWord(1))
        AppLanguage.setForTest(polish = false)
        assertEquals("1,247,893 subscribers", "${formatCount(1_247_893)} ${subscribersWord(1_247_893)}")
        assertEquals("subscriber", subscribersWord(1))
    }

    /** `tr()` wymaga obu języków; ten test pilnuje, żeby nikt nie wpisał polskiego napisu z jej pominięciem. */
    @Test
    fun `polskie napisy stoja tylko obok angielskich`() {
        val missing = File("src/main/java").walk().filter { it.extension == "kt" }.flatMap { file ->
            val code = file.readText()
                .replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
                .replace(Regex("(?m)^\\s*//.*$|\\s// .*$"), "")
                .replace(Regex("\"[^\"]*\" to \"[^\"]*\""), "")
            Regex("\"[^\"\\n]*[ąćęłńóśźżĄĆĘŁŃÓŚŹŻ][^\"\\n]*\"").findAll(withoutPairs(code)).map { "${file.name}: ${it.value}" }
        }.toList()
        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun `w parach nie ma pustych ani jednakowych tekstow`() {
        val pair = Regex("\\btr\\(\\s*\"([^\"]*)\",\\s*\"([^\"]*)\",?\\s*\\)")
        val pairs = File("src/main/java").walk().filter { it.extension == "kt" }.flatMap { pair.findAll(it.readText()) }.toList()
        assertTrue("znalezione pary: ${pairs.size}", pairs.size > 25)
        assertEquals(emptyList<String>(), pairs.filter { it.groupValues[2].isBlank() || it.groupValues[1] == it.groupValues[2] }.map { it.value })
    }

    @Test
    fun `zasoby maja te same napisy w obu jezykach`() {
        fun names(dir: String) = Regex("<string name=\"(\\w+)\"(?! translatable=\"false\")>[^<]+<")
            .findAll(File("src/main/res/$dir/strings.xml").readText()).map { it.groupValues[1] }.toSet()
        assertEquals(names("values"), names("values-pl"))
        assertTrue(names("values").isNotEmpty())
    }

    /** Kod bez wywołań `tr(…)` razem z ich zawartością. */
    private fun withoutPairs(code: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < code.length) {
            val call = code.startsWith("tr(", i) && (i == 0 || !code[i - 1].isLetterOrDigit())
            if (!call) {
                out.append(code[i++])
                continue
            }
            var depth = 0
            i += 2
            do {
                if (code[i] == '(') depth++
                if (code[i] == ')') depth--
                i++
            } while (depth > 0 && i < code.length)
        }
        return out.toString()
    }
}
