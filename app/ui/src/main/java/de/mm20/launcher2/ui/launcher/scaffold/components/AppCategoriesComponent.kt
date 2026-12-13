package de.mm20.launcher2.ui.launcher.scaffold.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import de.mm20.launcher2.ui.launcher.categories.AppCategoriesVM
import de.mm20.launcher2.ui.launcher.scaffold.LauncherScaffoldState
import de.mm20.launcher2.ui.launcher.search.common.grid.GridItem
import de.mm20.launcher2.ui.launcher.search.common.grid.GridResults
import de.mm20.launcher2.ui.locals.LocalGridSettings

/**
 * A page that shows all apps, grouped by category (tags, falling back to the Android app category).
 */
internal object AppCategoriesComponent : ScaffoldComponent() {

    private val listState = LazyListState()

    override val isAtTop: State<Boolean?> = derivedStateOf {
        !listState.canScrollBackward
    }

    override val isAtBottom: State<Boolean?> = derivedStateOf {
        !listState.canScrollForward
    }

    @Composable
    override fun Component(
        modifier: Modifier,
        insets: PaddingValues,
        state: LauncherScaffoldState
    ) {
        val viewModel: AppCategoriesVM = viewModel()
        val categories by viewModel.categories.collectAsStateWithLifecycle()
        val gridSettings = LocalGridSettings.current

        val scrollConnection = remember(state) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    state.onComponentScroll(-consumed.y)
                    return super.onPostScroll(consumed, available, source)
                }
            }
        }

        Box(
            modifier = modifier,
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .nestedScroll(scrollConnection)
                    .widthIn(max = 916.dp)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp),
                state = listState,
                contentPadding = insets,
                userScrollEnabled = !state.isDragged,
            ) {
                for (category in categories.orEmpty()) {
                    GridResults(
                        key = "category-${category.key}",
                        items = category.items,
                        before = {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 16.dp,
                                    bottom = 4.dp,
                                ),
                            )
                        },
                        itemContent = {
                            GridItem(
                                item = it,
                                showLabels = gridSettings.showLabels,
                            )
                        },
                        columns = gridSettings.columnCount,
                    )
                }
            }
        }
    }

    override suspend fun onDismiss(state: LauncherScaffoldState) {
        super.onDismiss(state)
        listState.scrollToItem(0)
    }
}
