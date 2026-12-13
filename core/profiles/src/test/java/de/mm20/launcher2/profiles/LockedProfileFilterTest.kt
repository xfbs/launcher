package de.mm20.launcher2.profiles

import org.junit.Assert
import org.junit.Test

class LockedProfileFilterTest {

    private data class Item(val name: String, val user: String?)

    private val personal = Item("calculator", "personal")
    private val work = Item("mail", "work")
    private val private = Item("bank", "private")
    private val contact = Item("contact", null)

    private val items = listOf(personal, work, private, contact)

    private fun filter(vararg lockedUsers: String) =
        items.withoutLockedUsers(lockedUsers.toSet()) { it.user }

    @Test
    fun keepsEverythingWhenNothingIsLocked() {
        Assert.assertEquals(items, filter())
    }

    @Test
    fun removesItemsOfLockedUsers() {
        Assert.assertEquals(listOf(personal, private, contact), filter("work"))
        Assert.assertEquals(listOf(personal, contact), filter("work", "private"))
    }

    @Test
    fun keepsItemsWithoutUser() {
        Assert.assertTrue(contact in filter("work", "private", "personal"))
    }
}
