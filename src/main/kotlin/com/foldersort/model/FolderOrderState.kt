package com.foldersort.model

import com.intellij.util.xmlb.annotations.Property

const val ALL_DIRECTORIES: String = "*"

data class FolderOrderRule(
    @Property val directory: String = ALL_DIRECTORIES,
    @Property val folders: List<String> = emptyList(),
)

data class FolderOrderSettingsState(
    @Property val enabled: Boolean = true,
    @Property val rules: List<FolderOrderRule> = emptyList(),
)
