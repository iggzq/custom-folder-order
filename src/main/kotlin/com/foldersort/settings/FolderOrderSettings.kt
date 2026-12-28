package com.foldersort.settings

import com.foldersort.model.ALL_DIRECTORIES
import com.foldersort.model.FolderOrderLogic
import com.foldersort.model.FolderOrderRule
import com.foldersort.model.FolderOrderSettingsState
import com.intellij.ide.projectView.ProjectView
import com.intellij.openapi.components.SerializablePersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
@State(name = "CustomFolderOrderSettings", storages = [Storage("customFolderOrder.xml")])
class FolderOrderSettings(private val project: Project) :
    SerializablePersistentStateComponent<FolderOrderSettingsState>(FolderOrderSettingsState()) {

    companion object {
        fun getInstance(project: Project): FolderOrderSettings = project.service()
    }

    fun updateFromConfigurable(enabled: Boolean, rules: List<FolderOrderRule>) {
        updateState { FolderOrderSettingsState(enabled = enabled, rules = rules) }
        refreshProjectView()
    }

    fun replaceRule(directory: String, folders: List<String>) {
        val normalizedDirectory = FolderOrderLogic.normalizeRuleDirectory(directory)
        val cleanedFolders = FolderOrderLogic.cleanPatterns(folders)
        updateState { current ->
            val remaining = current.rules.filterNot {
                FolderOrderLogic.normalizeRuleDirectory(it.directory) == normalizedDirectory
            }
            val rules = if (cleanedFolders.isEmpty()) {
                remaining
            } else {
                remaining + FolderOrderRule(normalizedDirectory, cleanedFolders)
            }
            current.copy(rules = rules)
        }
        refreshProjectView()
    }

    fun hasDirectoryRule(directory: String): Boolean {
        val normalizedDirectory = FolderOrderLogic.normalizeRuleDirectory(directory)
        if (normalizedDirectory == ALL_DIRECTORIES) return false
        return state.rules.any {
            it.directory.trim() != ALL_DIRECTORIES &&
                FolderOrderLogic.normalizeRuleDirectory(it.directory) == normalizedDirectory &&
                FolderOrderLogic.cleanPatterns(it.folders).isNotEmpty()
        }
    }

    fun resetDirectoryRule(directory: String): Boolean {
        val normalizedDirectory = FolderOrderLogic.normalizeRuleDirectory(directory)
        if (normalizedDirectory == ALL_DIRECTORIES) return false
        var removed = false
        updateState { current ->
            val remaining = current.rules.filterNot {
                val isExactRule = it.directory.trim() != ALL_DIRECTORIES &&
                    FolderOrderLogic.normalizeRuleDirectory(it.directory) == normalizedDirectory
                if (isExactRule) removed = true
                isExactRule
            }
            if (removed) current.copy(rules = remaining) else current
        }
        if (removed) refreshProjectView()
        return removed
    }

    private fun refreshProjectView() {
        ProjectView.getInstance(project).refresh()
    }
}
