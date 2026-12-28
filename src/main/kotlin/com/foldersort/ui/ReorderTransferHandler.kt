package com.foldersort.ui

import java.awt.datatransfer.DataFlavor
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable
import javax.swing.DefaultListModel
import javax.swing.JComponent
import javax.swing.JList
import javax.swing.TransferHandler

/**
 * Reorders items in a single-selection JList via drag and drop.
 */
internal class ReorderTransferHandler(
    private val list: JList<String>,
    private val model: DefaultListModel<String>,
    private val onChanged: () -> Unit,
) : TransferHandler() {

    override fun getSourceActions(c: JComponent?): Int = MOVE

    override fun createTransferable(c: JComponent?): Transferable? {
        val index = list.selectedIndex
        if (index < 0) return null
        return StringSelection(index.toString())
    }

    override fun canImport(support: TransferSupport): Boolean =
        support.isDrop && support.isDataFlavorSupported(DataFlavor.stringFlavor)

    override fun importData(support: TransferSupport): Boolean {
        if (!canImport(support)) return false
        val dropLocation = support.dropLocation as? JList.DropLocation ?: return false
        val sourceIndex = (support.transferable.getTransferData(DataFlavor.stringFlavor) as? String)
            ?.toIntOrNull() ?: return false
        if (sourceIndex !in 0 until model.size()) return false
        var targetIndex = dropLocation.index
        if (targetIndex < 0) targetIndex = model.size()
        val element = model.remove(sourceIndex)
        if (targetIndex > sourceIndex) targetIndex--
        targetIndex = targetIndex.coerceIn(0, model.size())
        model.add(targetIndex, element)
        list.selectedIndex = targetIndex
        list.ensureIndexIsVisible(targetIndex)
        onChanged()
        return true
    }
}
