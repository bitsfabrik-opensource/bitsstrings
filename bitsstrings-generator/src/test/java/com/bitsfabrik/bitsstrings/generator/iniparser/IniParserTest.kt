package com.bitsfabrik.bitsstrings.generator.iniparser

import com.bitsfabrik.bitsstrings.generator.testing.TempDirectoryTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class IniParserTest : TempDirectoryTest() {

    private fun parse(content: String) =
        IniParser(File(tempRoot, "strings.ini").apply { writeText(content.trimIndent()) }).read()

    @Test
    fun acceptsAnyNonBlankSectionTitleWithoutBrackets() {
        val titles = listOf(
            "General",
            "Login – Error Messages",
            "settings.profile",
            "Ä/Ö/Ü & 123",
            "Old -- deprecated",
            "A */ B",
            "a = b",
        )
        val file = parse(titles.joinToString("\n") { "[[$it]]" })

        assertEquals(titles, file.sections.map { it.title })
    }

    @Test
    fun trimsWhitespaceAroundTheSectionTitle() {
        val file = parse("[[  Login Screen  ]]")

        assertEquals("Login Screen", file.sections.single().title)
    }

    @Test
    fun rejectsBlankSectionTitles() {
        assertFailsWith<StringIniParsingError> { parse("[[]]") }
        assertFailsWith<StringIniParsingError> { parse("[[   ]]") }
    }

    @Test
    fun rejectsSectionTitlesWithBrackets() {
        assertFailsWith<StringIniParsingError> { parse("[[a]b]]") }
        assertFailsWith<StringIniParsingError> { parse("[[a[b]]") }
    }

    @Test
    fun stringsBelowALooseSectionTitleBelongToIt() {
        val file = parse(
            """
            [[Login – Errors]]
                [login_label_ok]
                    de = OK
            """
        )

        val section = file.sections.single()
        assertEquals("Login – Errors", section.title)
        assertEquals(listOf("login_label_ok"), section.stringDefinitions.map { it.key })
    }
}
