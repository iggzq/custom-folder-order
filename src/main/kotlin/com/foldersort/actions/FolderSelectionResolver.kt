package com.foldersort.actions

import com.intellij.ide.projectView.ProjectView
import com.intellij.ide.projectView.ProjectViewNode
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.ide.util.treeView.NodeDescriptor
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.PlatformCoreDataKeys
import com.intellij.openapi.actionSystem.PlatformDataKeys
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFileSystemItem
import com.intellij.util.ui.tree.TreeUtil
import javax.swing.JTree
import javax.swing.SwingUtilities

/**
 * Resolves the folder selected in the Project View popup.
 *
 * WebStorm's Project View data context can expose the selection through different keys
 * depending on the pane implementation and tree caching state, so try the common sources
 * in order and fall back to the context JTree node.
 */
internal object FolderSelectionResolver {

    fun resolve(event: AnActionEvent): VirtualFile? {
        val project = event.project ?: return null

        (event.getData(CommonDataKeys.PSI_ELEMENT) as? PsiDirectory)?.let { return it.virtualFile }

        val psiArray = event.getData(PlatformCoreDataKeys.PSI_ELEMENT_ARRAY)
        if (psiArray != null && psiArray.size == 1) {
            (psiArray[0] as? PsiDirectory)?.let { return it.virtualFile }
        }

        val fileArray = event.getData(CommonDataKeys.VIRTUAL_FILE_ARRAY)
        if (fileArray != null && fileArray.size == 1) {
            val only = fileArray[0]
            if (only.isDirectory) return only
        }

        val file = event.getData(CommonDataKeys.VIRTUAL_FILE)
        if (file != null && file.isDirectory) return file

        val pane = ProjectView.getInstance(project).currentProjectViewPane
        if (pane != null) {
            @Suppress("DEPRECATION")
            val selected = pane.getSelectedPSIElements()
            if (selected.size == 1) {
                (selected[0] as? PsiDirectory)?.let { return it.virtualFile }
            }
        }

        return resolveFromContextTree(event)
    }

    private fun resolveFromContextTree(event: AnActionEvent): VirtualFile? {
        val contextComponent = event.getData(PlatformDataKeys.CONTEXT_COMPONENT) ?: return null
        val tree = contextComponent as? JTree
            ?: SwingUtilities.getAncestorOfClass(JTree::class.java, contextComponent) as? JTree
            ?: return null
        val path = tree.selectionPath ?: tree.leadSelectionPath ?: return null
        return directoryFromTreeNode(path.lastPathComponent)
    }

    private fun directoryFromTreeNode(node: Any?): VirtualFile? {
        val userObject = TreeUtil.getUserObject(node) ?: return null
        return when (userObject) {
            is ProjectViewNode<*> -> virtualFileOfValue(userObject.value)
            is AbstractTreeNode<*> -> virtualFileOfValue(userObject.value)
            is NodeDescriptor<*> -> virtualFileOfValue(userObject.element)
            else -> null
        }
    }

    private fun virtualFileOfValue(value: Any?): VirtualFile? = when (value) {
        is PsiDirectory -> value.virtualFile
        is PsiFileSystemItem -> value.virtualFile?.takeIf { it.isDirectory }
        is VirtualFile -> value.takeIf { it.isDirectory }
        else -> null
    }
}
