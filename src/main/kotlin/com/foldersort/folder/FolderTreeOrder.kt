package com.foldersort.folder

import com.foldersort.model.FolderOrderLogic
import com.foldersort.settings.FolderOrderSettings
import com.foldersort.util.ProjectPaths
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.text.StringUtil
import com.intellij.openapi.vfs.VirtualFile

class FolderTreeOrder(private val project: Project) {

    private val settings: FolderOrderSettings
        get() = FolderOrderSettings.getInstance(project)

    fun orderedSubfolderNames(directory: VirtualFile): List<String> {
        val directoryKey = ProjectPaths.relativeDirectoryKey(project, directory)
        val patterns = FolderOrderLogic.effectivePatterns(settings.state, directoryKey)
        val compiledPatterns = FolderOrderLogic.compilePatterns(patterns)
        return directory.children
            .filter { it.isDirectory }
            .map { it.name }
            .sortedWith { first, second ->
                val firstRank = FolderOrderLogic.rankCompiled(compiledPatterns, first)
                val secondRank = FolderOrderLogic.rankCompiled(compiledPatterns, second)
                if (firstRank != secondRank) firstRank.compareTo(secondRank)
                else StringUtil.naturalCompare(first, second)
            }
    }

    fun canMoveFolder(directory: VirtualFile, offset: Int): Boolean {
        val parent = directory.parent ?: return false
        val names = orderedSubfolderNames(parent)
        val index = names.indexOf(directory.name)
        return index >= 0 && index + offset in names.indices
    }

    fun moveFolder(directory: VirtualFile, offset: Int): Boolean {
        val parent = directory.parent ?: return false
        val names = orderedSubfolderNames(parent).toMutableList()
        val index = names.indexOf(directory.name)
        val target = index + offset
        if (index < 0 || target !in names.indices) return false
        val moved = names.removeAt(index)
        names.add(target, moved)
        saveSubfolderOrder(parent, names)
        return true
    }

    fun saveSubfolderOrder(directory: VirtualFile, orderedFolderNames: List<String>) {
        settings.replaceRule(ProjectPaths.relativeDirectoryKey(project, directory), orderedFolderNames)
    }
}
