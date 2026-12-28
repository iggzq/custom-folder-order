package com.foldersort.actions

import com.foldersort.settings.FolderOrderSettings
import com.intellij.openapi.actionSystem.AnActionEvent

class ResetFolderOrderAction : FolderOrderFolderAction() {
    override fun update(event: AnActionEvent) {
        val project = event.project
        val folder = selectedFolder(event)
        val parentKey = if (project != null && folder != null) parentDirectoryKey(project, folder) else null
        val enabled = project != null && parentKey != null &&
            FolderOrderSettings.getInstance(project).hasDirectoryRule(parentKey)
        event.presentation.setEnabledAndVisible(enabled)
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val folder = selectedFolder(event) ?: return
        val parentKey = parentDirectoryKey(project, folder) ?: return
        FolderOrderSettings.getInstance(project).resetDirectoryRule(parentKey)
    }
}
