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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.mrk1907.lagwatch.data.HttpChecker
import io.github.mrk1907.lagwatch.ui.theme.LagWatchTheme
import kotlinx.coroutines.launch
import java.io.IOException

@Composable
fun CheckScreen(modifier: Modifier = Modifier) {
    var url by rememberSaveable{ mutableStateOf("https://") }
    var result by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val checker = remember { HttpChecker() }

    CheckContent(
        url = url,
        onUrlChange = { url = it },
        onCheckClick = {
            result = "チェック中…"
            scope.launch {
                result = try {
                    val r = checker.check(url)
                    "${r.statusCode} / ${r.latencyMs} ms"
                } catch (e: IOException) {
                    "エラー：${e.message}"
                } catch (e: IllegalArgumentException) {
                    "URLが不正です"
                }
            }
        },
        result = result,
        modifier = modifier,
    )
}

@Composable
fun CheckContent(
    url: String,
    onUrlChange: (String) -> Unit,
    onCheckClick: () -> Unit,
    result: String?,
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
            enabled = url.isNotBlank(),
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
        CheckContent("https://example.com",{},{},"200 OK / 123 ms")
    }
}