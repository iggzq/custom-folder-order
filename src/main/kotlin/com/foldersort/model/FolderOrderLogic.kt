package com.foldersort.model

object FolderOrderLogic {
    fun normalizeRuleDirectory(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed == ALL_DIRECTORIES) return ALL_DIRECTORIES
        val normalized = trimmed.replace('\\', '/').trim('/')
        return if (normalized == ".") "" else normalized
    }

    fun cleanPatterns(folders: List<String>): List<String> =
        folders.map { it.trim() }.filter { it.isNotEmpty() }

    fun effectivePatterns(state: FolderOrderSettingsState, directoryKey: String): List<String> {
        val key = normalizeRuleDirectory(directoryKey)
        if (key != ALL_DIRECTORIES) {
            val exact = state.rules.firstOrNull {
                it.directory.trim() != ALL_DIRECTORIES && normalizeRuleDirectory(it.directory) == key
            }
            if (exact != null) return cleanPatterns(exact.folders)
        }
        val global = state.rules.firstOrNull {
            it.directory.trim() == ALL_DIRECTORIES
        }
        return global?.let { cleanPatterns(it.folders) } ?: emptyList()
    }

    fun compilePatterns(patterns: List<String>): List<CompiledFolderPattern> =
        patterns.map { CompiledFolderPattern(it) }

    fun rankCompiled(compiledPatterns: List<CompiledFolderPattern>, folderName: String): Int {
        compiledPatterns.forEachIndexed { index, pattern ->
            if (pattern.matches(folderName)) return index
        }
        return UNRANKED
    }

    fun rank(patterns: List<String>, folderName: String): Int =
        rankCompiled(compilePatterns(patterns), folderName)

    fun compareRanks(
        compiledPatterns: List<CompiledFolderPattern>,
        firstName: String?,
        secondName: String?,
    ): Int? {
        val firstRank = firstName?.let { rankCompiled(compiledPatterns, it) } ?: UNRANKED
        val secondRank = secondName?.let { rankCompiled(compiledPatterns, it) } ?: UNRANKED
        if (firstRank == UNRANKED && secondRank == UNRANKED) return null
        if (firstRank != secondRank) return firstRank.compareTo(secondRank)
        return null
    }
}
