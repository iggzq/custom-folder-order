package com.foldersort.util

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory

object ProjectPaths {
    fun relativeDirectoryKey(project: Project, directory: VirtualFile): String {
        val basePath = project.basePath
        val baseDir = if (basePath != null) LocalFileSystem.getInstance().findFileByPath(basePath) else null
        if (baseDir != null) {
            val relativePath = VfsUtilCore.getRelativePath(directory, baseDir, '/')
            if (relativePath != null) return relativePath
        }
        return directory.path
    }

    fun relativeDirectoryKey(project: Project, directory: PsiDirectory): String =
        relativeDirectoryKey(project, directory.virtualFile)
}
