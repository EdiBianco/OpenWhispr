package com.edib.openwhispr

import org.junit.Assert.assertEquals
import org.junit.Test

class SmartInsertTest {
    private fun fit(text: String, before: String?, space: Boolean = true, caps: Boolean = true) =
        SmartInsert.fit(text, before, space, caps)

    @Test
    fun unknownContextLeavesTextAlone() = assertEquals("Hello.", fit("Hello.", null))

    @Test
    fun emptyFieldCapitalizesWithoutSpace() = assertEquals("Hello there.", fit("hello there.", ""))

    @Test
    fun afterSentenceAddsSpaceAndCapitalizes() {
        assertEquals(" Next one.", fit("next one.", "First one."))
        assertEquals(" Next one.", fit("Next one.", "He said \"stop.\""))
    }

    @Test
    fun midSentenceLowercases() {
        assertEquals(" and then we left.", fit("And then we left.", "We ate,"))
        assertEquals("and then", fit("And then", "We ate, "))
    }

    @Test
    fun midSentenceKeepsIAndAcronyms() {
        assertEquals(" I think so", fit("I think so", "and"))
        assertEquals(" I'm sure", fit("I'm sure", "and"))
        assertEquals(" API keys", fit("API keys", "the"))
        assertEquals(" it works", fit("It works", "and"))
    }

    @Test
    fun newLineCapitalizesWithoutSpace() = assertEquals("Second line", fit("second line", "first line\n"))

    @Test
    fun noSpaceAfterOpenersOrBeforePunctuation() {
        assertEquals("hello", fit("Hello", "("))
        assertEquals(", right", fit(", right", "yes"))
        assertEquals("日本語", fit("日本語", "こんにちは"))
    }

    @Test
    fun togglesAreIndependent() {
        assertEquals(" And then", fit("And then", "We ate,", caps = false))
        assertEquals("and then", fit("And then", "We ate,", space = false))
    }
}
