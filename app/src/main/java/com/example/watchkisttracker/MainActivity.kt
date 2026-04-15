package com.example.watchkisttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.watchkisttracker.ui.theme.WatchkistTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WatchkistTrackerTheme {
                val stateHolder = remember { WatchlistStateHolder() }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WatchlistScreen(
                        uiState = stateHolder.uiState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        onSearchChange = stateHolder::onSearchChange,
                        onFilterChange = stateHolder::onFilterChange,
                        onNextStatusClick = stateHolder::onNextStatusClick
                    )
                }
            }
        }
    }
}

enum class WatchStatus(val label: String) {
    Planned("Planned"),
    Watching("Watching"),
    Done("Done");

    fun next(): WatchStatus {
        return when (this) {
            Planned -> Watching
            Watching -> Done
            Done -> Planned
        }
    }
}

enum class StatusFilter(val label: String) {
    All("All"),
    Planned("Planned"),
    Watching("In Progress"),
    Done("Done")
}

@Immutable
data class WatchItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val status: WatchStatus
)

@Immutable
data class SummaryUi(
    val total: Int,
    val planned: Int,
    val watching: Int,
    val done: Int
)

@Immutable
data class WatchlistUiState(
    val appTitle: String = "Watchlist Tracker",
    val searchQuery: String = "",
    val selectedFilter: StatusFilter = StatusFilter.All,
    val allItems: List<WatchItem> = emptyList(),
    val visibleItems: List<WatchItem> = emptyList(),
    val summary: SummaryUi = SummaryUi(0, 0, 0, 0)
)

class WatchlistStateHolder {
    private val initialItems = listOf(
        WatchItem(1, "Attack on Titan", "Anime • 2013", WatchStatus.Done),
        WatchItem(2, "Breaking Bad", "Series • 2008", WatchStatus.Watching),
        WatchItem(3, "The Witcher 3", "Game • RPG", WatchStatus.Planned),
        WatchItem(4, "Interstellar", "Movie • 2014", WatchStatus.Done),
        WatchItem(5, "Dune", "Book • Sci-Fi", WatchStatus.Watching),
        WatchItem(6, "Cyberpunk 2077", "Game • Action RPG", WatchStatus.Planned),
        WatchItem(7, "Dark", "Series • Sci-Fi", WatchStatus.Planned),
        WatchItem(8, "Your Name", "Anime Movie • 2016", WatchStatus.Done)
    )

    var uiState by mutableStateOf(
        createState(
            searchQuery = "",
            filter = StatusFilter.All,
            items = initialItems
        )
    )
        private set

    fun onSearchChange(newValue: String) {
        uiState = createState(
            searchQuery = newValue,
            filter = uiState.selectedFilter,
            items = uiState.allItems
        )
    }

    fun onFilterChange(newFilter: StatusFilter) {
        uiState = createState(
            searchQuery = uiState.searchQuery,
            filter = newFilter,
            items = uiState.allItems
        )
    }

    fun onNextStatusClick(itemId: Int) {
        val updatedItems = uiState.allItems.map { item ->
            if (item.id == itemId) {
                item.copy(status = item.status.next())
            } else {
                item
            }
        }

        uiState = createState(
            searchQuery = uiState.searchQuery,
            filter = uiState.selectedFilter,
            items = updatedItems
        )
    }

    private fun createState(
        searchQuery: String,
        filter: StatusFilter,
        items: List<WatchItem>
    ): WatchlistUiState {
        val filteredBySearch = items.filter { item ->
            item.title.contains(searchQuery.trim(), ignoreCase = true)
        }

        val visibleItems = filteredBySearch.filter { item ->
            when (filter) {
                StatusFilter.All -> true
                StatusFilter.Planned -> item.status == WatchStatus.Planned
                StatusFilter.Watching -> item.status == WatchStatus.Watching
                StatusFilter.Done -> item.status == WatchStatus.Done
            }
        }

        val summary = SummaryUi(
            total = visibleItems.size,
            planned = visibleItems.count { it.status == WatchStatus.Planned },
            watching = visibleItems.count { it.status == WatchStatus.Watching },
            done = visibleItems.count { it.status == WatchStatus.Done }
        )

        return WatchlistUiState(
            appTitle = "Watchlist Tracker",
            searchQuery = searchQuery,
            selectedFilter = filter,
            allItems = items,
            visibleItems = visibleItems,
            summary = summary
        )
    }
}

@Composable
fun WatchlistScreen(
    uiState: WatchlistUiState,
    modifier: Modifier = Modifier,
    onSearchChange: (String) -> Unit,
    onFilterChange: (StatusFilter) -> Unit,
    onNextStatusClick: (Int) -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Text(
            text = uiState.appTitle,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        FilterSection(
            selectedFilter = uiState.selectedFilter,
            onFilterChange = onFilterChange
        )

        Spacer(modifier = Modifier.height(16.dp))

        SummaryCard(summary = uiState.summary)

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.visibleItems.isEmpty()) {
            EmptyState(modifier = Modifier.fillMaxWidth())
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.visibleItems, key = { it.id }) { item ->
                    WatchItemCard(
                        item = item,
                        onNextStatusClick = { onNextStatusClick(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterSection(
    selectedFilter: StatusFilter,
    onFilterChange: (StatusFilter) -> Unit
) {
    val filters = StatusFilter.entries

    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        filters.forEachIndexed { index, filter ->
            SegmentedButton(
                selected = selectedFilter == filter,
                onClick = { onFilterChange(filter) },
                shape = androidx.compose.material3.SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = filters.size
                ),
                label = {
                    Text(filter.label)
                }
            )
        }
    }
}

@Composable
fun SummaryCard(summary: SummaryUi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryItem("Total", summary.total.toString())
                SummaryItem("Planned", summary.planned.toString())
                SummaryItem("In Progress", summary.watching.toString())
                SummaryItem("Done", summary.done.toString())
            }
        }
    }
}

@Composable
fun SummaryItem(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun WatchItemCard(
    item: WatchItem,
    onNextStatusClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Status: ${item.status.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.padding(6.dp))

            Button(onClick = onNextStatusClick) {
                Text("Next status")
            }
        }
    }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nothing found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try changing the search or filter",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WatchlistScreenPreview() {
    WatchkistTrackerTheme {
        WatchlistScreen(
            uiState = WatchlistStateHolder().uiState,
            onSearchChange = {},
            onFilterChange = {},
            onNextStatusClick = {}
        )
    }
}