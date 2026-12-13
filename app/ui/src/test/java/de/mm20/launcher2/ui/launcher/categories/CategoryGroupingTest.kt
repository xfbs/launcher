package de.mm20.launcher2.ui.launcher.categories

import org.junit.Assert
import org.junit.Test

class CategoryGroupingTest {

    private data class App(
        val label: String,
        val tags: List<String> = emptyList(),
        val category: String? = null,
    )

    private fun group(vararg apps: App) = groupIntoCategories(
        items = apps.toList(),
        keyOf = { it.label },
        tagsOf = { it.tags },
        categoryOf = { it.category },
        otherLabel = "Other",
        labelComparator = String.CASE_INSENSITIVE_ORDER,
        itemComparator = compareBy(String.CASE_INSENSITIVE_ORDER) { it.label },
    )

    private fun List<CategoryGroup<App>>.summary() =
        map { group -> group.label to group.items.map { it.label } }

    @Test
    fun tagsTakePrecedenceOverCategory() {
        val result = group(App("Maps", tags = listOf("Travel"), category = "Maps & Navigation"))
        Assert.assertEquals(listOf("Travel" to listOf("Maps")), result.summary())
    }

    @Test
    fun appWithSeveralTagsAppearsInEachGroup() {
        val result = group(App("Signal", tags = listOf("Chat", "Privacy")))
        Assert.assertEquals(
            listOf("Chat" to listOf("Signal"), "Privacy" to listOf("Signal")),
            result.summary(),
        )
    }

    @Test
    fun fallsBackToCategoryThenOther() {
        val result = group(App("Chess", category = "Games"), App("Notes"))
        Assert.assertEquals(
            listOf("Games" to listOf("Chess"), "Other" to listOf("Notes")),
            result.summary(),
        )
    }

    @Test
    fun mergesGroupsCaseInsensitively() {
        val result = group(App("Chess", category = "Games"), App("Go", tags = listOf("games")))
        Assert.assertEquals(listOf("Games" to listOf("Chess", "Go")), result.summary())
    }

    @Test
    fun tagNamedLikeOtherMergesIntoOtherGroup() {
        val result = group(App("Notes"), App("Torch", tags = listOf("other")))
        Assert.assertEquals(listOf("Other" to listOf("Notes", "Torch")), result.summary())
        Assert.assertTrue(result.single().isOther)
    }

    @Test
    fun groupsAreSortedWithOtherLast() {
        val result = group(
            App("Notes"),
            App("Zoom", category = "Video"),
            App("Chess", category = "Games"),
        )
        Assert.assertEquals(listOf("Games", "Video", "Other"), result.map { it.label })
    }

    @Test
    fun itemsWithinGroupAreSorted() {
        val result = group(
            App("zoom", tags = listOf("Work")),
            App("Asana", tags = listOf("Work")),
            App("Mail", tags = listOf("Work")),
        )
        Assert.assertEquals(listOf("Work" to listOf("Asana", "Mail", "zoom")), result.summary())
    }

    @Test
    fun duplicateTagsDoNotDuplicateItems() {
        val result = group(App("Chess", tags = listOf("Games", "games")))
        Assert.assertEquals(listOf("Games" to listOf("Chess")), result.summary())
    }

    @Test
    fun blankTagsCountAsOther() {
        val result = group(App("Torch", tags = listOf("  ")))
        Assert.assertEquals(listOf("Other" to listOf("Torch")), result.summary())
    }
}
