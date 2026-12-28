package com.foldersort.ui

import com.foldersort.folder.FolderTreeOrder
import com.foldersort.util.ProjectPaths
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import javax.swing.DefaultListModel
import javax.swing.DropMode
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel

class ArrangeSubfoldersDialog(
    private val project: Project,
    private val directory: VirtualFile,
) : DialogWrapper(project) {

    private val treeOrder = FolderTreeOrder(project)
    private val originalOrder: List<String> = treeOrder.orderedSubfolderNames(directory)
    private val listModel = DefaultListModel<String>()
    private val folderList = JBList(listModel)
    private val moveToTopButton = JButton("Move to Top")
    private val moveUpButton = JButton("Move Up")
    private val moveDownButton = JButton("Move Down")
    private val moveToBottomButton = JButton("Move to Bottom")

    init {
        originalOrder.forEach { listModel.addElement(it) }
        title = "Arrange Subfolders - ${directory.name.ifEmpty { "/" }}"
        setupList()
        setupButtons()
        setOKButtonText("Save Order")
        init()
        setOKActionEnabled(originalOrder.isNotEmpty())
        if (listModel.size() > 0) {
            folderList.selectedIndex = 0
        }
        updateButtonState()
    }

    override fun createCenterPanel(): JComponent {
        val folderPath = ProjectPaths.relativeDirectoryKey(project, directory)
            .ifEmpty { project.name }
        val header = JLabel(
            "<html>Folder: <b>${escapeHtml(folderPath)}</b><br>" +
                "Drag and drop folders or use the buttons to change their order, then click <b>Save Order</b>.</html>"
        )
        val buttonPanel = JPanel(FlowLayout(FlowLayout.LEFT, 6, 0))
        buttonPanel.add(moveToTopButton)
        buttonPanel.add(moveUpButton)
        buttonPanel.add(moveDownButton)
        buttonPanel.add(moveToBottomButton)

        val panel = JPanel(BorderLayout(0, 8))
        panel.add(header, BorderLayout.NORTH)
        panel.add(JBScrollPane(folderList), BorderLayout.CENTER)
        panel.add(buttonPanel, BorderLayout.SOUTH)
        panel.preferredSize = Dimension(460, 380)
        return panel
    }

    override fun getPreferredFocusedComponent(): JComponent? = folderList

    override fun doOKAction() {
        val newOrder = (0 until listModel.size()).map { listModel.getElementAt(it) }
        if (newOrder != originalOrder) {
            treeOrder.saveSubfolderOrder(directory, newOrder)
        }
        super.doOKAction()
    }

    private fun setupList() {
        folderList.dropMode = DropMode.INSERT
        folderList.dragEnabled = true
        folderList.transferHandler = ReorderTransferHandler(folderList, listModel) { updateButtonState() }
        folderList.addListSelectionListener { updateButtonState() }
    }

    private fun setupButtons() {
        moveToTopButton.addActionListener { moveSelectedTo(0) }
        moveUpButton.addActionListener { moveSelectedBy(-1) }
        moveDownButton.addActionListener { moveSelectedBy(1) }
        moveToBottomButton.addActionListener { moveSelectedTo(listModel.size() - 1) }
    }

    private fun moveSelectedBy(delta: Int) {
        val index = folderList.selectedIndex
        if (index < 0) return
        moveSelectedTo(index + delta)
    }

    private fun moveSelectedTo(newIndex: Int) {
        val index = folderList.selectedIndex
        if (index < 0 || listModel.size() == 0) return
        val target = newIndex.coerceIn(0, listModel.size() - 1)
        if (target == index) return
        val value = listModel.remove(index)
        listModel.add(target, value)
        folderList.selectedIndex = target
        folderList.ensureIndexIsVisible(target)
        updateButtonState()
    }

    private fun updateButtonState() {
        val index = folderList.selectedIndex
        val size = listModel.size()
        moveToTopButton.isEnabled = index > 0
        moveUpButton.isEnabled = index > 0
        moveDownButton.isEnabled = index in 0 until size - 1
        moveToBottomButton.isEnabled = index in 0 until size - 1
    }

    private fun escapeHtml(value: String): String =
        value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
