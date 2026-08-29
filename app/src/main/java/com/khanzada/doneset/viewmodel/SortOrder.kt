package com.khanzada.doneset.viewmodel

/**
 * Task sort order options — persisted in SharedPreferences.
 * [displayName] is shown in the Settings screen UI.
 */
enum class SortOrder(val displayName: String) {
    DATE_NEWEST("Date Created (Newest)"),
    DATE_OLDEST("Date Created (Oldest)"),
    TITLE_AZ("Title (A–Z)")
}
