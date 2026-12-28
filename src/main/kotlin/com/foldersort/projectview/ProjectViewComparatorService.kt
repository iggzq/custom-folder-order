package com.foldersort.projectview

import com.intellij.ide.projectView.ProjectView
import com.intellij.ide.projectView.impl.AbstractProjectViewPane
import com.intellij.ide.projectView.impl.ProjectViewListener
import com.intellij.ide.projectView.impl.ProjectViewPane
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import java.util.Collections
import java.util.WeakHashMap

/**
 * Keeps the custom folder comparator installed on the Project View pane.
 *
 * The platform resets the pane comparator whenever view settings change, and creates the
 * pane lazily. Listening to the pane lifecycle lets us re-install the comparator right before
 * every tree update, without patching IntelliJ Platform internals.
 */
@Service(Service.Level.PROJECT)
class ProjectViewComparatorService(private val project: Project) {

    companion object {
        fun getInstance(project: Project): ProjectViewComparatorService = project.service()
    }

    private val initializedPanes: MutableSet<AbstractProjectViewPane> =
        Collections.newSetFromMap(WeakHashMap())

    init {
        project.messageBus.connect().subscribe(ProjectViewListener.TOPIC, object : ProjectViewListener {
            override fun paneShown(current: AbstractProjectViewPane, previous: AbstractProjectViewPane?) {
                installAndRefreshIfNeeded(current)
            }

            override fun paneUpdateScheduled(pane: AbstractProjectViewPane) {
                installComparator(pane)
            }
        })
    }

    fun installOnCurrentPane() {
        val pane = ProjectView.getInstance(project).getProjectViewPaneById(ProjectViewPane.ID) ?: return
        installAndRefreshIfNeeded(pane)
    }

    private fun installAndRefreshIfNeeded(pane: AbstractProjectViewPane) {
        if (!installComparator(pane)) return
        val firstShow = synchronized(initializedPanes) { initializedPanes.add(pane) }
        if (firstShow) {
            pane.updateFromRoot(false)
        }
    }

    private fun installComparator(pane: AbstractProjectViewPane): Boolean {
        if (pane.id != ProjectViewPane.ID) return false
        if (pane.tree == null) return false
        pane.installComparator(FolderOrderComparator(project, pane.id))
        return true
    }
}
