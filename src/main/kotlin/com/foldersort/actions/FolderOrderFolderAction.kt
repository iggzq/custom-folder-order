package com.foldersort.actions

import com.foldersort.util.ProjectPaths
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile

abstract class FolderOrderFolderAction : AnAction() {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

    protected fun selectedFolder(event: AnActionEvent): VirtualFile? =
        FolderSelectionResolver.resolve(event)

    protected fun parentDirectoryKey(project: Project, directory: VirtualFile): String? {
        val parent = directory.parent ?: return null
        return ProjectPaths.relativeDirectoryKey(project, parent)
    }
}
