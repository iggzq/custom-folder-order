package com.foldersort.actions

import com.foldersort.ui.ArrangeSubfoldersDialog
import com.intellij.openapi.actionSystem.AnActionEvent

class ArrangeSubfoldersAction : FolderOrderFolderAction() {
    override fun update(event: AnActionEvent) {
        val project = event.project
        val folder = selectedFolder(event)
        event.presentation.setEnabledAndVisible(project != null && folder != null)
    }

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.project ?: return
        val folder = selectedFolder(event) ?: return
        ArrangeSubfoldersDialog(project, folder).show()
    }
}
