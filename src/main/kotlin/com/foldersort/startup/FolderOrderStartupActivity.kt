package com.foldersort.startup

import com.foldersort.projectview.ProjectViewComparatorService
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class FolderOrderStartupActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        val comparatorService = ProjectViewComparatorService.getInstance(project)
        ApplicationManager.getApplication().invokeLater {
            if (!project.isDisposed) {
                comparatorService.installOnCurrentPane()
            }
        }
    }
}
