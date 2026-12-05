package com.reza.irspace.ui.chat

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.reza.irspace.data.dto.MessageDto
import com.reza.irspace.ui.theme.SpaceMuted

@Composable
fun ChatScreen(state: ChatViewModel.State, onSend: (String) -> Unit, onBack: () -> Unit) {
    val list = rememberLazyListState()
    val messages = state.active?.messages.orEmpty()
    LaunchedEffect(messages.size, state.sending) {
        val target = messages.size - 1
        if (target >= 0) list.animateScrollToItem(target)
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "بازگشت")
            }
            Column(Modifier.weight(1f)) {
                Text(state.active?.title?.takeIf { it.isNotBlank() } ?: "گفتگوی جدید", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text("IR SPACE • گفتگو", style = MaterialTheme.typography.labelSmall, color = SpaceMuted)
            }
        }
        LazyColumn(
            state = list,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            itemsIndexed(messages, key = { index, message -> message.id?.takeIf { it.isNotBlank() } ?: "message-${message.role}-$index" }) { _, message ->
                MessageRow(message)
            }
            if (state.sending) item(key = "typing") { TypingIndicator() }
        }
        AnimatedVisibility(!state.error.isNullOrBlank(), enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 3 }) {
            ErrorNotice(state.error.orEmpty())
        }
        Composer(enabled = !state.sending, onSend = onSend)
    }
}

@Composable
private fun MessageRow(message: MessageDto) {
    val isUser = message.role.equals("user", ignoreCase = true)
    val content = message.content ?: message.message.orEmpty()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(if (isUser) 0.88f else 0.99f)) {
            Text(if (isUser) "شما" else "IR SPACE", style = MaterialTheme.typography.labelSmall, color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(7.dp))
            if (isUser) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(topStart = 19.dp, topEnd = 19.dp, bottomStart = 19.dp, bottomEnd = 6.dp)
                ) {
                    Text(content, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            } else {
                // پیام AI عمداً بدون Surface، پس‌زمینه و حاشیه است.
                MarkdownMessage(content, Modifier.fillMaxWidth())
                if (content.isNotBlank()) {
                    Row(Modifier.fillMaxWidth().padding(top = 5.dp), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { clipboard.setText(AnnotatedString(content)) }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "کپی پاسخ", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                        }
                        IconButton(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, content)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری پاسخ"))
                        }, modifier = Modifier.size(38.dp)) {
                            Icon(Icons.Outlined.Share, contentDescription = "اشتراک‌گذاری پاسخ", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingIndicator() {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(9.dp))
            Text("در حال آماده‌سازی پاسخ…", color = SpaceMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ErrorNotice(message: String) {
    if (message.isNotBlank()) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(message, Modifier.padding(13.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
}
