package com.reza.irspace.ui.settings

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.reza.irspace.data.dto.AccountDto
import com.reza.irspace.data.dto.UsageDto
import com.reza.irspace.data.settings.AppAppearance

@Composable
fun SettingsScreen(
    account: AccountDto?,
    usage: UsageDto?,
    appearance: AppAppearance,
    onAppearance: (AppAppearance) -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    var showAppearance by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "بازگشت") }
            Text("تنظیمات", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(18.dp))
        Text("حساب کاربری", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        SettingsRow(Icons.Outlined.Person, "اطلاعات حساب کاربری", account?.email?.let { "$it • لمس برای تازه‌سازی" } ?: "اطلاعات هنوز دریافت نشده • لمس برای تازه‌سازی") { onRefresh() }
        SettingsRow(Icons.Outlined.Palette, "تغییر ظاهر", appearanceLabel(appearance)) { showAppearance = true }
        SettingsRow(Icons.Outlined.Description, "توافق‌نامه خدمات", "شرایط استفاده از IR SPACE") { showTerms = true }
        SettingsRow(Icons.AutoMirrored.Outlined.HelpOutline, "راهنما و بازخورد", "راهنمای استفاده و ارسال بازخورد") { showHelp = true }
        SettingsRow(Icons.Outlined.Language, "زبان اصلی", "فارسی") { /* Persian is the only complete translation in this build. */ }

        Spacer(Modifier.height(18.dp))
        Text("مصرف حساب", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("پیام امروز: ${usage?.messagesUsed ?: 0} از ${usage?.dailyMessageLimit ?: 40}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 8.dp))
        Text("تصویر امروز: ${usage?.imagesUsed ?: 0} از ${usage?.dailyImageLimit ?: 2}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp))
        Text("حداکثر گفتگوهای فعال: ${usage?.chatsLimit ?: 7}", style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null); Spacer(Modifier.width(8.dp)); Text("خروج از حساب")
        }
        OutlinedButton(onClick = { showDelete = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
            Icon(Icons.Outlined.DeleteForever, null); Spacer(Modifier.width(8.dp)); Text("حذف حساب کاربری")
        }
    }

    if (showAppearance) AlertDialog(
        onDismissRequest = { showAppearance = false }, title = { Text("تغییر ظاهر") },
        text = { Column {
            AppAppearance.values().forEach { item ->
                Row(Modifier.fillMaxWidth().clickable { onAppearance(item); showAppearance = false }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = appearance == item, onClick = { onAppearance(item); showAppearance = false })
                    Text(appearanceLabel(item))
                }
            }
        } },
        confirmButton = { TextButton(onClick = { showAppearance = false }) { Text("بستن") } }
    )

    if (showDelete) AlertDialog(
        onDismissRequest = { showDelete = false },
        title = { Text("حذف دائمی حساب؟") },
        text = { Text("این عملیات حساب کاربری، گفتگوها و پیام‌های وابسته را از سرور حذف می‌کند و قابل بازگشت نیست.") },
        confirmButton = { TextButton(onClick = { showDelete = false; onDeleteAccount() }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("حذف دائمی") } },
        dismissButton = { TextButton(onClick = { showDelete = false }) { Text("انصراف") } }
    )

    if (showTerms) AlertDialog(
        onDismissRequest = { showTerms = false }, title = { Text("توافق‌نامه خدمات") },
        text = { Text("با استفاده از IR SPACE می‌پذیرید که پاسخ‌های هوش مصنوعی ممکن است نادرست یا ناقص باشند. از ارسال اطلاعات محرمانه خودداری کنید. استفاده از سرویس تابع محدودیت‌های روزانه و شرایط فنی بک‌اند است. این متن خلاصه داخل برنامه است و جایگزین نسخه حقوقی کامل منتشرشده توسط مالک سرویس نیست.") },
        confirmButton = { TextButton(onClick = { showTerms = false }) { Text("متوجه شدم") } }
    )

    if (showHelp) AlertDialog(
        onDismissRequest = { showHelp = false }, title = { Text("راهنما و بازخورد") },
        text = { Text("برای شروع، پیام خود را در صفحه اصلی بنویسید. هر حساب حداکثر ۷ گفتگوی فعال و روزانه ۴۰ پیام متنی دارد. هر پیام حداکثر ۴۰۰۰ نویسه است. سرویس تولید تصویر هنوز در بک‌اند فعال نشده است. برای ارسال بازخورد، از دکمه زیر و برنامه اشتراک‌گذاری دستگاه استفاده کنید.") },
        confirmButton = {
            TextButton(onClick = {
                showHelp = false
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "بازخورد درباره IR SPACE")
                    putExtra(Intent.EXTRA_TEXT, "بازخورد من درباره IR SPACE:\n")
                }
                context.startActivity(Intent.createChooser(intent, "ارسال بازخورد"))
            }) { Text("ارسال بازخورد") }
        },
        dismissButton = { TextButton(onClick = { showHelp = false }) { Text("بستن") } }
    )
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp), color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun appearanceLabel(value: AppAppearance): String = when (value) {
    AppAppearance.SYSTEM -> "پیروی از تنظیمات دستگاه"
    AppAppearance.DARK -> "تیره"
    AppAppearance.LIGHT -> "روشن"
}
