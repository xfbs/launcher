package de.mm20.launcher2.ui.launcher.categories

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.search.SearchService
import de.mm20.launcher2.searchable.SavableSearchableRepository
import de.mm20.launcher2.searchable.VisibilityLevel
import de.mm20.launcher2.services.tags.TagsService
import de.mm20.launcher2.ui.R
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import java.text.Collator

data class AppCategory(
    /**
     * Stable identifier, derived from the (case-insensitive) label.
     */
    val key: String,
    val label: String,
    val apps: List<Application>,
    val isOther: Boolean = false,
)

/**
 * Groups all visible apps into categories:
 * - an app with tags appears in a section for each of its tags,
 * - an app without tags is grouped by the category declared in its manifest,
 * - everything else ends up in "Other".
 * Sections with the same name (e.g. a tag "Games" and the Android category "Games") are merged.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AppCategoriesVM : ViewModel(), KoinComponent {

    private val searchService: SearchService by inject()
    private val searchableRepository: SavableSearchableRepository by inject()
    private val tagsService: TagsService by inject()
    private val context: Context = get()

    private val hiddenAppKeys = searchableRepository.getKeys(
        maxVisibility = VisibilityLevel.SearchOnly,
        includeTypes = listOf("app"),
    )

    /**
     * Map from item key to the tags of that item.
     */
    private val tagsByKey: Flow<Map<String, List<String>>> =
        tagsService.getAllTags().flatMapLatest { tags ->
            if (tags.isEmpty()) return@flatMapLatest flowOf(emptyMap())
            combine(tags.map { tag ->
                tagsService.getTaggedItems(tag).map { items -> tag to items.map { it.key } }
            }) { pairs ->
                val result = mutableMapOf<String, MutableList<String>>()
                for ((tag, keys) in pairs) {
                    for (key in keys) result.getOrPut(key) { mutableListOf() }.add(tag)
                }
                result
            }
        }

    val categories: StateFlow<List<AppCategory>?> = combine(
        searchService.getAllApps(),
        hiddenAppKeys,
        tagsByKey,
    ) { allApps, hiddenKeys, tags ->
        val hidden = hiddenKeys.toSet()
        // Private space apps are deliberately left out, as they are meant to stay out of sight.
        val apps = (allApps.standardProfileApps + allApps.workProfileApps)
            .filter { it.key !in hidden }
        groupApps(apps, tags)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private fun groupApps(
        apps: List<Application>,
        tags: Map<String, List<String>>,
    ): List<AppCategory> {
        val otherLabel = context.getString(R.string.app_categories_other)
        // Insertion order of apps is preserved, so apps stay sorted as getAllApps() returns them.
        val groups = linkedMapOf<String, Pair<String, MutableList<Application>>>()
        val other = mutableListOf<Application>()

        fun add(label: String, app: Application) {
            val key = label.trim().lowercase()
            val list = groups.getOrPut(key) { label.trim() to mutableListOf() }.second
            if (list.none { it.key == app.key }) list.add(app)
        }

        for (app in apps) {
            val appTags = tags[app.key]
            when {
                !appTags.isNullOrEmpty() -> appTags.forEach { add(it, app) }
                app.category != ApplicationInfo.CATEGORY_UNDEFINED -> {
                    val title = ApplicationInfo.getCategoryTitle(context, app.category)
                    if (title != null) add(title.toString(), app) else other.add(app)
                }

                else -> other.add(app)
            }
        }

        val collator = Collator.getInstance()
        val result = groups.map { (key, value) ->
            AppCategory(key = key, label = value.first, apps = value.second)
        }.sortedWith { a, b -> collator.compare(a.label, b.label) }

        return if (other.isEmpty()) result else result + AppCategory(
            key = "\u0000other",
            label = otherLabel,
            apps = other,
            isOther = true,
        )
    }
}
