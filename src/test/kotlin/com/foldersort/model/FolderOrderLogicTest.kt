package com.foldersort.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderOrderLogicTest {

    @Test
    fun `glob patterns match case-insensitively and support wildcards`() {
        assertTrue(CompiledFolderPattern("components").matches("Components"))
        assertTrue(CompiledFolderPattern("src*").matches("src-main"))
        assertTrue(CompiledFolderPattern("test?").matches("tests"))
        assertTrue(CompiledFolderPattern("*.test").matches("app.test"))
        assertFalse(CompiledFolderPattern("src").matches("src-main"))
        assertTrue(CompiledFolderPattern("a.b").matches("a.b"))
        assertFalse(CompiledFolderPattern("a.b").matches("axb"))
    }

    @Test
    fun `directory normalization handles wildcard root and separators`() {
        assertEquals("*", FolderOrderLogic.normalizeRuleDirectory(" * "))
        assertEquals("", FolderOrderLogic.normalizeRuleDirectory(""))
        assertEquals("", FolderOrderLogic.normalizeRuleDirectory("."))
        assertEquals("", FolderOrderLogic.normalizeRuleDirectory("/"))
        assertEquals("src/components", FolderOrderLogic.normalizeRuleDirectory("/src\\components/"))
    }

    @Test
    fun `global rule applies when no directory specific rule exists`() {
        val state = FolderOrderSettingsState(
            rules = listOf(FolderOrderRule("*", listOf("src", "components")))
        )
        assertEquals(listOf("src", "components"), FolderOrderLogic.effectivePatterns(state, ""))
        assertEquals(listOf("src", "components"), FolderOrderLogic.effectivePatterns(state, "src/features"))
    }

    @Test
    fun `directory specific rule overrides global rule including project root`() {
        val state = FolderOrderSettingsState(
            rules = listOf(
                FolderOrderRule("*", listOf("src", "components")),
                FolderOrderRule("", listOf("apps", "packages")),
                FolderOrderRule("src/features", listOf("auth", "billing")),
            )
        )
        assertEquals(listOf("apps", "packages"), FolderOrderLogic.effectivePatterns(state, ""))
        assertEquals(listOf("auth", "billing"), FolderOrderLogic.effectivePatterns(state, "src/features"))
        assertEquals(listOf("src", "components"), FolderOrderLogic.effectivePatterns(state, "src/other"))
    }

    @Test
    fun `empty exact rule disables global ordering for that directory`() {
        val state = FolderOrderSettingsState(
            rules = listOf(
                FolderOrderRule("*", listOf("src", "components")),
                FolderOrderRule("src/legacy", emptyList()),
            )
        )
        assertEquals(emptyList<String>(), FolderOrderLogic.effectivePatterns(state, "src/legacy"))
    }

    @Test
    fun `rank uses first matching pattern and returns unranked when nothing matches`() {
        val compiled = FolderOrderLogic.compilePatterns(listOf("src*", "src", "components"))
        assertEquals(0, FolderOrderLogic.rankCompiled(compiled, "src-main"))
        assertEquals(0, FolderOrderLogic.rankCompiled(compiled, "src"))
        assertEquals(2, FolderOrderLogic.rankCompiled(compiled, "Components"))
        assertEquals(UNRANKED, FolderOrderLogic.rankCompiled(compiled, "utils"))
    }

    @Test
    fun `compareRanks orders ranked folders first and delegates ties`() {
        val compiled = FolderOrderLogic.compilePatterns(listOf("src", "components"))
        assertEquals(-1, FolderOrderLogic.compareRanks(compiled, "src", "components"))
        assertEquals(1, FolderOrderLogic.compareRanks(compiled, "components", "src"))
        assertEquals(-1, FolderOrderLogic.compareRanks(compiled, "components", "utils"))
        assertEquals(1, FolderOrderLogic.compareRanks(compiled, "utils", "src"))
        assertEquals(1, FolderOrderLogic.compareRanks(compiled, null, "src"))
        assertEquals(-1, FolderOrderLogic.compareRanks(compiled, "src", null))
        assertNull(FolderOrderLogic.compareRanks(compiled, "utils", "docs"))
        assertNull(FolderOrderLogic.compareRanks(compiled, "utils", null))
        assertNull(FolderOrderLogic.compareRanks(compiled, "src", "src"))
    }
}
