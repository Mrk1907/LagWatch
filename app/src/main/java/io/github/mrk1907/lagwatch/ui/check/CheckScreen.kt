package io.github.mrk1907.lagwatch.ui.check

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.mrk1907.lagwatch.data.CheckRecord
import io.github.mrk1907.lagwatch.ui.theme.LagWatchTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.lazy.items

@Composable
fun CheckScreen(
    modifier: Modifier = Modifier,
    viewModel: CheckViewModel = viewModel(factory = CheckViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CheckContent(
        url = uiState.url,
        onUrlChange = viewModel::onUrlChange,
        onCheckClick = viewModel::onCheckClick,
        result = uiState.result,
        isChecking = uiState.isChecking,
        history = uiState.history,
        modifier = modifier,
    )
}

@Composable
fun CheckContent(
    url: String,
    onUrlChange: (String) -> Unit,
    onCheckClick: () -> Unit,
    result: String?,
    isChecking: Boolean,
    history: List<CheckRecord>,
    modifier: Modifier = Modifier,
){
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = url,
            onValueChange = onUrlChange,
            label = { Text("URL") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = onCheckClick,
            enabled = url.isNotBlank() && !isChecking, // チェック中は押せない
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("チェック")
        }
        Text(result ?: "結果はここに表示されます")

        HorizontalDivider()
        Text("履歴", style = MaterialTheme.typography.titleMedium)

        if (history.isEmpty()){
            Text("まだ履歴はありません")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(history, key = {it.id}) { record ->
                    HistoryRow(record)
                }
            }
        }
    }
}

private val timeFormatter =
    DateTimeFormatter.ofPattern("MM/dd HH:mm:ss").withZone(ZoneId.systemDefault())

@Composable
private fun HistoryRow(record: CheckRecord) {
    Column {
        Text(
            text = "${timeFormatter.format(Instant.ofEpochMilli(record.checkedAt))}  ${record.toDisplayText()}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = record.url,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CheckContentPreview() {
    LagWatchTheme{
        CheckContent(
            url = "https://example.com",
            onUrlChange = {},
            onCheckClick = {},
            result = "200 / 123 ms",
            isChecking = false,
            history = listOf(
                CheckRecord(id = 2, url = "https://example.com", checkedAt = 0, statusCode = 200, latencyMs = 123),
                CheckRecord(id = 1, url = "https://nonexistent.invalid", checkedAt = 0, errorMessage = "ホストが見つかりません"),
            ),
        )
    }
}