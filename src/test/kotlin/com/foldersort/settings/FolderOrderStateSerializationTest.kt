package com.foldersort.settings

import com.foldersort.model.FolderOrderRule
import com.foldersort.model.FolderOrderSettingsState
import com.intellij.util.xmlb.XmlSerializer
import org.junit.Assert.assertEquals
import org.junit.Test

class FolderOrderStateSerializationTest {

    @Test
    fun `settings state survives xml round trip`() {
        val state = FolderOrderSettingsState(
            enabled = false,
            rules = listOf(
                FolderOrderRule("*", listOf("src", "components", "hooks")),
                FolderOrderRule("", listOf("apps", "packages")),
                FolderOrderRule("src/features", listOf("auth")),
            )
        )

        val element = XmlSerializer.serialize(state)
        val restored = XmlSerializer.deserialize(element, FolderOrderSettingsState::class.java)

        assertEquals(state, restored)
    }
}
