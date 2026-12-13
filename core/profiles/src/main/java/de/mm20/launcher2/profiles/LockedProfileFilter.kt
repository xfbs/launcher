package de.mm20.launcher2.profiles

import android.os.UserHandle
import de.mm20.launcher2.search.AppShortcut
import de.mm20.launcher2.search.Application
import de.mm20.launcher2.search.SavableSearchable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Removes apps and app shortcuts that belong to a locked profile (a paused work profile or a
 * closed private space).
 *
 * Use this only for lists that are displayed. Lists that are edited and saved back must keep these
 * items, otherwise they would be lost while the profile is locked.
 */
fun <T : SavableSearchable> Flow<List<T>>.withoutLockedProfiles(
    profileManager: ProfileManager,
): Flow<List<T>> = combine(profileManager.lockedUsers) { items, lockedUsers ->
    items.withoutLockedUsers(lockedUsers, ::userOf)
}

private fun userOf(item: SavableSearchable): UserHandle? = when (item) {
    is Application -> item.user
    is AppShortcut -> item.user
    else -> null
}

/**
 * Returns the items whose user is not in [lockedUsers]. Items without a user are always kept.
 */
internal fun <T, U> List<T>.withoutLockedUsers(lockedUsers: Set<U>, userOf: (T) -> U?): List<T> {
    if (lockedUsers.isEmpty()) return this
    return filter { item -> userOf(item)?.let { it in lockedUsers } != true }
}
