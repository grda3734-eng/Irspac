package com.reza.irspace.ui.home
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reza.irspace.data.dto.AccountDto
import com.reza.irspace.data.dto.ChatDto
import com.reza.irspace.ui.chat.Composer
import com.reza.irspace.ui.chat.ErrorNotice
import com.reza.irspace.ui.theme.SpaceMuted
import kotlinx.coroutines.launch

private fun ChatDto.displayTitle(): String {
    val first = messages.orEmpty().firstOrNull { it.role.equals("user", true) }
        ?.let { it.content ?: it.message }?.trim()?.takeIf { it.isNotBlank() }
    return first ?: title?.takeIf { it.isNotBlank() && it != "گفتگوی جدید" }
        ?: last_message?.takeIf { it.isNotBlank() } ?: "گفتگوی جدید"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    chats: List<ChatDto>, account: AccountDto?, loading: Boolean, error: String?,
    onCreate: () -> Unit, onSend: (String) -> Unit, onOpen: (String) -> Unit,
    onDelete: (String) -> Unit, onRefresh: () -> Unit, onProfile: () -> Unit, onLogout: () -> Unit
) {
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var profile by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteTitle by remember { mutableStateOf("") }
    val filtered = remember(chats, query) {
        if (query.isBlank()) chats else chats.filter { it.displayTitle().contains(query.trim(), true) }
    }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerShape = RoundedCornerShape(topEnd = 22.dp, bottomEnd = 22.dp),
                modifier = Modifier.fillMaxHeight().widthIn(max = 360.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 22.dp, bottom = 17.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("IR SPACE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("گفتگوهای شما", color = SpaceMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    singleLine = true, placeholder = { Text("جستجو در گفتگوها…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) }, shape = RoundedCornerShape(18.dp)
                )
                FilledTonalButton(
                    onClick = { onCreate(); scope.launch { drawer.close() } },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Outlined.AddComment, null)
                    Spacer(Modifier.width(9.dp))
                    Text("چت جدید")
                }
                Text("گفتگوهای اخیر", Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    color = SpaceMuted, style = MaterialTheme.typography.labelMedium)
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    items(filtered, key = { it.id ?: it.chat_id ?: it.hashCode().toString() }) { chat ->
                        val id = chat.id ?: chat.chat_id.orEmpty()
                        NavigationDrawerItem(
                            label = { Text(chat.displayTitle(), maxLines = 1) }, selected = false,
                            onClick = { if (id.isNotBlank()) onOpen(id); scope.launch { drawer.close() } },
                            icon = { Icon(Icons.Outlined.ChatBubbleOutline, null) },
                            badge = {
                                IconButton(onClick = {
                                    if (id.isNotBlank()) { pendingDeleteId = id; pendingDeleteTitle = chat.displayTitle() }
                                }) { Icon(Icons.Outlined.DeleteOutline, "حذف گفتگو") }
                            }, shape = RoundedCornerShape(14.dp)
                        )
                    }
                    if (filtered.isEmpty()) item {
                        Text(if (query.isBlank()) "هنوز گفتگویی ندارید" else "گفتگویی پیدا نشد",
                            Modifier.padding(20.dp), color = SpaceMuted)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .45f))
                Row(Modifier.fillMaxWidth().clickable { profile = true }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape, modifier = Modifier.size(43.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(account?.email?.firstOrNull()?.uppercase() ?: "R",
                                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(account?.email ?: "حساب کاربری", maxLines = 1, style = MaterialTheme.typography.titleSmall)
                        Text("مشاهده حساب و اطلاعات", color = SpaceMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(Icons.Outlined.ChevronRight, null)
                }
                TextButton(onClick = { onLogout(); scope.launch { drawer.close() } },
                    modifier = Modifier.align(Alignment.End).padding(end = 12.dp, bottom = 9.dp)) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, null)
                    Spacer(Modifier.width(7.dp))
                    Text("خروج از حساب")
                }
            }
        }
    ) {
        // Explicit full-height column: header at top, composer at bottom.
        Column(Modifier.fillMaxSize().imePadding()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { scope.launch { drawer.open() } }) {
                    Icon(Icons.Outlined.Menu, "باز کردن منو")
                }
                Column(Modifier.weight(1f)) {
                    Text("IR SPACE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("فضای هوشمند شما", style = MaterialTheme.typography.labelSmall, color = SpaceMuted)
                }
                // Main-toolbar create-chat icon intentionally removed.
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .72f),
                        shape = RoundedCornerShape(27.dp), modifier = Modifier.size(76.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp))
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text("ادامه گفتگوی شما", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (chats.isEmpty()) "برای شروع گفتگوی تازه پیام خود را بنویسید."
                        else "برای ادامه، پیام خود را بنویسید.",
                        color = SpaceMuted, style = MaterialTheme.typography.bodyMedium
                    )
                    if (loading) { Spacer(Modifier.height(18.dp)); CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) }
                }
            }
            if (!error.isNullOrBlank()) ErrorNotice(error)
            Composer(onSend = onSend)
        }
    }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null; pendingDeleteTitle = "" },
            title = { Text("حذف گفتگو") },
            text = { Text("آیا مطمئن هستید می‌خواهید گفتگوی «$pendingDeleteTitle» را حذف کنید؟ این عمل قابل بازگشت نیست.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = pendingDeleteId
                        pendingDeleteId = null
                        pendingDeleteTitle = ""
                        if (!id.isNullOrBlank()) onDelete(id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("بله، حذف شود") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null; pendingDeleteTitle = "" }) { Text("انصراف") }
            }
        )
    }
    if (profile) {
        AlertDialog(
            onDismissRequest = { profile = false }, title = { Text("حساب کاربری") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(account?.email ?: "اطلاعات حساب در دسترس نیست")
                Text("IR SPACE", color = SpaceMuted, style = MaterialTheme.typography.bodySmall)
            } },
            confirmButton = { TextButton(onClick = { profile = false; onProfile() }) { Text("به‌روزرسانی") } },
            dismissButton = { TextButton(onClick = { profile = false }) { Text("بستن") } }
        )
    }
}
