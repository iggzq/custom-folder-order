package com.foldersort.projectview

import com.foldersort.model.CompiledFolderPattern
import com.foldersort.model.FolderOrderLogic
import com.foldersort.model.FolderOrderSettingsState
import com.foldersort.settings.FolderOrderSettings
import com.foldersort.util.ProjectPaths
import com.intellij.ide.projectView.ProjectViewNode
import com.intellij.ide.projectView.impl.GroupByTypeComparator
import com.intellij.ide.util.treeView.NodeDescriptor
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFileSystemItem
import java.util.Comparator
import java.util.concurrent.ConcurrentHashMap

class FolderOrderComparator(
    private val project: Project,
    paneId: String,
) : Comparator<NodeDescriptor<*>> {

    private val delegate: Comparator<NodeDescriptor<*>> = @Suppress("UNCHECKED_CAST")
    (GroupByTypeComparator(project, paneId) as Comparator<NodeDescriptor<*>>)

    @Volatile
    private var cachedState: FolderOrderSettingsState? = null
    private val compiledPatternsByDirectory = ConcurrentHashMap<String, List<CompiledFolderPattern>>()

    override fun compare(first: NodeDescriptor<*>, second: NodeDescriptor<*>): Int {
        if (first === second) return 0
        val customResult = compareCustomOrder(first, second)
        if (customResult != null && customResult != 0) return customResult
        return delegate.compare(first, second)
    }

    private fun compareCustomOrder(first: NodeDescriptor<*>, second: NodeDescriptor<*>): Int? {
        val state = FolderOrderSettings.getInstance(project).state
        if (!state.enabled) return null

        val firstFolder = folderInfo(first)
        val secondFolder = folderInfo(second)

        val directoryKey = when {
            firstFolder != null && secondFolder != null ->
                if (firstFolder.parentKey == secondFolder.parentKey) firstFolder.parentKey else return null
            firstFolder != null -> firstFolder.parentKey
            secondFolder != null -> secondFolder.parentKey
            else -> return null
        }

        val patterns = compiledPatternsFor(state, directoryKey)
        if (patterns.isEmpty()) return null

        return FolderOrderLogic.compareRanks(patterns, firstFolder?.name, secondFolder?.name)
    }

    private fun compiledPatternsFor(
        state: FolderOrderSettingsState,
        directoryKey: String,
    ): List<CompiledFolderPattern> {
        if (cachedState !== state) {
            synchronized(this) {
                if (cachedState !== state) {
                    compiledPatternsByDirectory.clear()
                    cachedState = state
                }
            }
        }
        return compiledPatternsByDirectory.computeIfAbsent(directoryKey) {
            val patterns = FolderOrderLogic.effectivePatterns(state, directoryKey)
            FolderOrderLogic.compilePatterns(patterns)
        }
    }

    private data class FolderInfo(val name: String, val parentKey: String)

    private fun folderInfo(node: NodeDescriptor<*>): FolderInfo? {
        if (node !is ProjectViewNode<*>) return null
        val directoryFile = when (val value = node.value) {
            is PsiDirectory -> value.virtualFile
            is PsiFileSystemItem -> value.virtualFile?.takeIf { it.isDirectory } ?: return null
            is VirtualFile -> value.takeIf { it.isDirectory } ?: return null
            else -> return null
        }
        val parent = directoryFile.parent ?: return null
        return FolderInfo(directoryFile.name, ProjectPaths.relativeDirectoryKey(project, parent))
    }
}
