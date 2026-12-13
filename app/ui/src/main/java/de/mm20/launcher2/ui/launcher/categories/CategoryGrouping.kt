package de.mm20.launcher2.ui.launcher.categories

internal data class CategoryGroup<T>(
    /**
     * Stable identifier, derived from the case-insensitive label.
     */
    val key: String,
    val label: String,
    val items: List<T>,
    val isOther: Boolean = false,
)

/**
 * Groups items into categories:
 * - an item with tags is added to a group for each of its tags,
 * - an item without tags is grouped by its declared category, if it has one,
 * - all remaining items are grouped under [otherLabel].
 *
 * Groups with the same name, compared case-insensitively, are merged. This includes a tag that is
 * named like [otherLabel]. Groups are sorted by label with [labelComparator], with the other group
 * last. Items within a group are sorted with [itemComparator].
 */
internal fun <T> groupIntoCategories(
    items: List<T>,
    keyOf: (T) -> String,
    tagsOf: (T) -> List<String>,
    categoryOf: (T) -> String?,
    otherLabel: String,
    labelComparator: Comparator<String>,
    itemComparator: Comparator<T>,
): List<CategoryGroup<T>> {
    val otherKey = normalize(otherLabel)
    val groups = linkedMapOf<String, Pair<String, LinkedHashMap<String, T>>>()

    fun add(label: String, item: T) {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return add(otherLabel, item)
        val key = normalize(trimmed)
        val label = if (key == otherKey) otherLabel else trimmed
        groups.getOrPut(key) { label to linkedMapOf() }.second.putIfAbsent(keyOf(item), item)
    }

    for (item in items) {
        val tags = tagsOf(item)
        val category = categoryOf(item)
        when {
            tags.isNotEmpty() -> tags.forEach { add(it, item) }
            category != null -> add(category, item)
            else -> add(otherLabel, item)
        }
    }

    val result = groups.map { (key, value) ->
        CategoryGroup(
            key = key,
            label = value.first,
            items = value.second.values.sortedWith(itemComparator),
            isOther = key == otherKey,
        )
    }
    val (other, named) = result.partition { it.isOther }
    return named.sortedWith { a, b -> labelComparator.compare(a.label, b.label) } + other
}

private fun normalize(label: String) = label.trim().lowercase()
