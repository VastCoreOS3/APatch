package me.bmax.apatch.ui.component.searchbar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchBar

/**
 * Shared search bar. It manages its own expanded state and clears the query when
 * the bar collapses, keeping behavior identical across all pages
 * (SuperUser / APM / KPM).
 *
 * @param query the current search text.
 * @param onQueryChange callback invoked when the text changes.
 * @param onSearch callback invoked when the IME search action is triggered.
 * @param placeholder hint text shown while the bar is collapsed and empty.
 * @param modifier the [Modifier] to be applied to the search bar container.
 */
@Composable
fun AppSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onSearch: () -> Unit = {},
    placeholder: String = "",
    content: @Composable ColumnScope.() -> Unit = {}
) {
    var expanded by remember { mutableStateOf(false) }

    val onExpandedChange: (Boolean) -> Unit = {
        expanded = it
        if (!it) onQueryChange("")
    }

    BackHandler(enabled = expanded) {
        onExpandedChange(false)
    }

    SearchBar(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        inputField = {
            InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = { onSearch() },
                expanded = expanded,
                label = placeholder,
                onExpandedChange = onExpandedChange,
            )
        },
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        content = content,
    )
}
