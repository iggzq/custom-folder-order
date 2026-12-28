package com.foldersort.settings

import com.foldersort.model.FolderOrderLogic
import com.foldersort.model.FolderOrderRule
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.table.JBTable
import java.awt.BorderLayout
import java.awt.FlowLayout
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.table.DefaultTableModel

class FolderOrderConfigurable(private val project: Project) : SearchableConfigurable {

    private var enabledCheckBox: JCheckBox? = null
    private var table: JBTable? = null
    private var tableModel: DefaultTableModel? = null

    override fun getId(): String = ID

    override fun getDisplayName(): String = "Custom Folder Order"

    override fun createComponent(): JComponent {
        val enabled = JCheckBox("Enable custom folder ordering")
        val help = JLabel(
            "<html>" +
                "<b>Directory</b>: <code>*</code> applies to every directory, an empty value applies to the project root, " +
                "or enter a project-relative path such as <code>src/components</code>.<br>" +
                "<b>Folder Order</b>: comma-separated folder names or wildcard patterns (<code>*</code>, <code>?</code>), " +
                "matched case-insensitively. A directory-specific rule overrides the <code>*</code> rule for that directory." +
                "</html>"
        )

        val model = object : DefaultTableModel(arrayOf("Directory", "Folder Order"), 0) {
            override fun isCellEditable(row: Int, column: Int): Boolean = true
        }
        val ruleTable = JBTable(model)
        ruleTable.fillsViewportHeight = true
        ruleTable.setShowGrid(false)

        val addButton = JButton("Add Rule")
        val removeButton = JButton("Remove")
        val upButton = JButton("Move Up")
        val downButton = JButton("Move Down")

        addButton.addActionListener {
            stopEditing()
            model.addRow(arrayOf(if (model.rowCount == 0) "*" else "", ""))
            val newRow = model.rowCount - 1
            ruleTable.setRowSelectionInterval(newRow, newRow)
            ruleTable.editCellAt(newRow, 0)
            ruleTable.requestFocusInWindow()
        }
        removeButton.addActionListener {
            stopEditing()
            val selectedRows = ruleTable.selectedRows.sortedDescending()
            selectedRows.forEach { model.removeRow(it) }
        }
        upButton.addActionListener {
            stopEditing()
            moveSelectedRow(ruleTable, model, -1)
        }
        downButton.addActionListener {
            stopEditing()
            moveSelectedRow(ruleTable, model, 1)
        }

        val buttonPanel = JPanel(FlowLayout(FlowLayout.LEFT, 8, 0))
        buttonPanel.add(addButton)
        buttonPanel.add(removeButton)
        buttonPanel.add(upButton)
        buttonPanel.add(downButton)

        val topPanel = JPanel(BorderLayout(0, 4))
        topPanel.add(enabled, BorderLayout.NORTH)
        topPanel.add(help, BorderLayout.CENTER)

        val root = JPanel(BorderLayout(0, 8))
        root.add(topPanel, BorderLayout.NORTH)
        root.add(JBScrollPane(ruleTable), BorderLayout.CENTER)
        root.add(buttonPanel, BorderLayout.SOUTH)

        enabledCheckBox = enabled
        table = ruleTable
        tableModel = model
        reset()
        return root
    }

    override fun isModified(): Boolean {
        val state = FolderOrderSettings.getInstance(project).state
        val checkBox = enabledCheckBox ?: return false
        if (checkBox.isSelected != state.enabled) return true
        val currentRules = state.rules.map { rule ->
            FolderOrderRule(
                FolderOrderLogic.normalizeRuleDirectory(rule.directory),
                FolderOrderLogic.cleanPatterns(rule.folders)
            )
        }
        return readRules() != currentRules
    }

    override fun apply() {
        val settings = FolderOrderSettings.getInstance(project)
        val checkBox = enabledCheckBox ?: return
        settings.updateFromConfigurable(checkBox.isSelected, readRules())
    }

    override fun reset() {
        val state = FolderOrderSettings.getInstance(project).state
        enabledCheckBox?.isSelected = state.enabled
        val model = tableModel ?: return
        model.rowCount = 0
        state.rules.forEach { rule ->
            model.addRow(arrayOf<Any>(rule.directory, rule.folders.joinToString(", ")))
        }
    }

    override fun disposeUIResources() {
        enabledCheckBox = null
        table = null
        tableModel = null
    }

    private fun stopEditing() {
        val ruleTable = table ?: return
        val editor = ruleTable.cellEditor
        if (editor != null) {
            editor.stopCellEditing()
        }
    }

    private fun readRules(): List<FolderOrderRule> {
        val model = tableModel ?: return emptyList()
        stopEditing()
        val rules = ArrayList<FolderOrderRule>(model.rowCount)
        for (row in 0 until model.rowCount) {
            val rawDirectory = model.getValueAt(row, 0)?.toString()?.trim().orEmpty()
            val foldersText = model.getValueAt(row, 1)?.toString().orEmpty()
            val folders = foldersText.split(',').map { it.trim() }.filter { it.isNotEmpty() }
            if (rawDirectory.isEmpty() && folders.isEmpty()) continue
            rules.add(FolderOrderRule(FolderOrderLogic.normalizeRuleDirectory(rawDirectory), folders))
        }
        return rules
    }

    private fun moveSelectedRow(ruleTable: JBTable, model: DefaultTableModel, offset: Int) {
        val selectedRow = ruleTable.selectedRow
        val targetRow = selectedRow + offset
        if (selectedRow < 0 || targetRow !in 0 until model.rowCount) return
        val rows = (0 until model.rowCount).map { row ->
            (0 until model.columnCount).map { column -> model.getValueAt(row, column) }
        }.toMutableList()
        val moved = rows.removeAt(selectedRow)
        rows.add(targetRow, moved)
        model.rowCount = 0
        rows.forEach { values -> model.addRow(values.toTypedArray()) }
        ruleTable.setRowSelectionInterval(targetRow, targetRow)
    }

    companion object {
        const val ID: String = "com.foldersort.settings.FolderOrderConfigurable"
    }
}
