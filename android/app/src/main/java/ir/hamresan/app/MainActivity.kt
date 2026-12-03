package ir.hamresan.app

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class Messenger(val id: String, val title: String, val subtitle: String)
private val targets = listOf(
    Messenger("eitaa", "ایتا", "انتشار در کانال ایتا"),
    Messenger("soroush", "سروش‌پلاس", "انتشار در کانال سروش‌پلاس"),
    Messenger("rubika", "روبیکا", "انتشار در کانال روبیکا"),
    Messenger("bale", "بله", "انتشار در کانال بله")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HamResanApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HamResanApp() {
    var text by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf("eitaa", "soroush", "rubika", "bale")) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("آماده ساخت پست") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) {
        imageUri = it
        if (it != null) status = "تصویر انتخاب شد؛ ارسال رسانه پس از اتصال API فعال می‌شود."
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF315C9B))) {
        CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            Scaffold(topBar = {
                CenterAlignedTopAppBar(title = { Text("هم‌رسان", textAlign = TextAlign.Center) })
            }) { padding ->
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("انتشار یک‌جا، در چهار پیام‌رسان", style = MaterialTheme.typography.headlineSmall)
                    Text("نسخه MVP • پنل انتشار چندکاناله", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("متن پست", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = text, onValueChange = { text = it },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp),
                                placeholder = { Text("متن پستت را اینجا بنویس…") },
                                supportingText = { Text("${text.length} کاراکتر") }
                            )
                            OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                                Text(if (imageUri == null) "انتخاب تصویر" else "تصویر انتخاب شده • تغییر تصویر")
                            }
                            if (imageUri != null) Text("فایل انتخاب شده: ${imageUri?.lastPathSegment ?: "تصویر"}")
                        }
                    }
                    Text("مقصدهای انتشار", style = MaterialTheme.typography.titleLarge)
                    targets.forEach { target ->
                        Card {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(target.title, style = MaterialTheme.typography.titleMedium)
                                    Text(target.subtitle, style = MaterialTheme.typography.bodySmall)
                                }
                                Checkbox(
                                    checked = target.id in selected,
                                    onCheckedChange = { checked ->
                                        selected = if (checked) selected + target.id else selected - target.id
                                    }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            status = when {
                                text.isBlank() && imageUri == null -> "برای انتشار، متن یا تصویر اضافه کن."
                                selected.isEmpty() -> "حداقل یک مقصد انتخاب کن."
                                else -> "پیش‌نویس آماده است. برای ارسال واقعی باید APIهای مجاز پیام‌رسان‌ها به سرور متصل شوند."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("آماده‌سازی انتشار") }
                    OutlinedButton(onClick = { status = "زمان‌بندی در نسخه بعدی فعال می‌شود." }, modifier = Modifier.fillMaxWidth()) {
                        Text("زمان‌بندی انتشار (به‌زودی)")
                    }
                    Text(status, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "امنیت: رمز یا کد ورود پیام‌رسان‌ها را در اپ وارد نکن. اتصال باید با API رسمی/مجاز و نگهداری امن توکن در سرور انجام شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
