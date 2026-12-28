package com.foldersort.actions

import com.foldersort.folder.FolderTreeOrder
import com.intellij.openapi.actionSystem.AnActionEvent

class MoveFolderDownAction : FolderOrderFolderAction() {
    override fun update(event: AnActionEvent) {
        val project = event.project
        val folder = selectedFolder(event)
        val enabled = project != null && folder != null &&
            FolderTreeOrder(project).canMoveFolder(folder, 1)
        event.presentation.setEnabledAndVisible(enabled)
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val folder = selectedFolder(event) ?: return
        FolderTreeOrder(project).moveFolder(folder, 1)
    }
}
