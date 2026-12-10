package io.github.mrk1907.lagwatch.ui.check

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.mrk1907.lagwatch.ui.theme.LagWatchTheme

@Composable
fun CheckScreen(
    modifier: Modifier = Modifier,
    viewModel: CheckViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CheckContent(
        url = uiState.url,
        onUrlChange = viewModel::onUrlChange,
        onCheckClick = viewModel::onCheckClick,
        result = uiState.result,
        isChecking = uiState.isChecking,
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
    }
}


@Preview(showBackground = true)
@Composable
private fun CheckContentPreview() {
    LagWatchTheme{
        CheckContent("https://example.com",{},{},"200 OK / 123 ms", isChecking = false)
    }
}