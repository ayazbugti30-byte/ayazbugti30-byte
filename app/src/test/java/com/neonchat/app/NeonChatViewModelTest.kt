package com.neonchat.app

import com.neonchat.app.data.NeonChatRepository
import com.neonchat.app.model.DeliveryStatus
import com.neonchat.app.model.MessageType
import com.neonchat.app.viewmodel.ChatFilter
import com.neonchat.app.viewmodel.NeonChatViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NeonChatViewModelTest {

    private fun createVm(): NeonChatViewModel {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("neon_chat_store", 0).edit().clear().commit()
        return NeonChatViewModel(NeonChatRepository(context))
    }

    @Test
    fun pinLockHidesAndUnlocksChatsWithPin1234() {
        val vm = createVm()
        // chat_hamza is seeded as locked
        vm.selectFilter(ChatFilter.LOCKED)
        assertTrue(vm.uiState.value.showPinDialog)
        assertFalse(vm.uiState.value.lockedChatsUnlocked)

        vm.submitPin("0000")
        assertNotNull(vm.uiState.value.pinError)
        assertFalse(vm.uiState.value.lockedChatsUnlocked)

        vm.submitPin("1234")
        assertNull(vm.uiState.value.pinError)
        assertTrue(vm.uiState.value.lockedChatsUnlocked)
        assertEquals(ChatFilter.LOCKED, vm.uiState.value.activeFilter)
    }

    @Test
    fun chatListActionsClearBlockFavoriteShortcutListAndDelete() {
        val vm = createVm()
        val id = "chat_zara"

        vm.toggleAddChatShortcut(id)
        assertTrue(vm.uiState.value.store.threads.first { it.id == id }.hasShortcut)

        vm.assignThreadToList(id, "VIP")
        assertEquals("VIP", vm.uiState.value.store.threads.first { it.id == id }.customListName)
        assertTrue(vm.uiState.value.store.customLists.contains("VIP"))

        vm.toggleBlockPeer(id)
        assertTrue(vm.uiState.value.store.threads.first { it.id == id }.isBlockedByMe)
        vm.sendTextMessage(id, "Should not deliver while blocked")
        assertFalse(
            vm.uiState.value.store.threads.first { it.id == id }.messages.any {
                it.text == "Should not deliver while blocked"
            }
        )

        vm.toggleBlockPeer(id)
        assertFalse(vm.uiState.value.store.threads.first { it.id == id }.isBlockedByMe)
        vm.sendTextMessage(id, "Delivered after unblock")
        assertTrue(
            vm.uiState.value.store.threads.first { it.id == id }.messages.any {
                it.text == "Delivered after unblock" && it.deliveryStatus == DeliveryStatus.SENT
            }
        )

        val msgId = vm.uiState.value.store.threads.first { it.id == id }.messages.last().id
        vm.deleteMessagePermanently(id, msgId)
        val deletedMsg = vm.uiState.value.store.threads.first { it.id == id }.messages.last()
        assertEquals(MessageType.DELETED, deletedMsg.type)
        assertEquals("Message permanently deleted", deletedMsg.text)

        vm.clearChat(id)
        assertTrue(vm.uiState.value.store.threads.first { it.id == id }.messages.isEmpty())

        vm.deleteChat(id)
        assertFalse(vm.uiState.value.store.threads.any { it.id == id })
    }
}
