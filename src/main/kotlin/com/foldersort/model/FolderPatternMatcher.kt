package com.foldersort.model

const val UNRANKED: Int = Int.MAX_VALUE

class CompiledFolderPattern(pattern: String) {
    private val regex: Regex = compileGlob(pattern)

    fun matches(folderName: String): Boolean = regex.matches(folderName)
}

fun compileGlob(pattern: String): Regex {
    val regex = StringBuilder()
    for (ch in pattern.trim()) {
        when (ch) {
            '*' -> regex.append(".*")
            '?' -> regex.append('.')
            else -> regex.append(Regex.escape(ch.toString()))
        }
    }
    return Regex(regex.toString(), RegexOption.IGNORE_CASE)
}
