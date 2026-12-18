package com.h6n.couture

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.style.TextAlign

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CoutureApp() }
    }
}

private val Ink = Color(0xFF20333A)
private val Teal = Color(0xFF287C78)
private val Cream = Color(0xFFF7F4EE)
private val Gold = Color(0xFFC69B5B)

@Composable
fun CoutureApp() {
    var page by remember { mutableStateOf("home") }
    var gender by remember { mutableStateOf("نساء") }
    var chosenColor by remember { mutableStateOf(Color(0xFF315C50)) }
    var language by remember { mutableStateOf("العربية") }
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Teal, secondary = Gold, background = Cream, surface = Color.White)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Scaffold(
                containerColor = Cream,
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        listOf("الرئيسية" to "home", "الموديلات" to "models", "الباترون" to "patterns", "الحاسبة" to "calculator", "التصحيح" to "fix").forEach { (label, key) ->
                            NavigationBarItem(
                                selected = page == key,
                                onClick = { page = key },
                                icon = { Text(when(key) { "home" -> "⌂"; "models" -> "✂"; "patterns" -> "📐"; "calculator" -> "▦"; else -> "✓" }, fontSize = 20.sp) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Header(language) { language = it }
                    when (page) {
                        "models" -> ModelsPage(gender, { gender = it }, chosenColor, { chosenColor = it })
                        "patterns" -> PatternsPage()\n                        "calculator" -> CalculatorPage()
                        "fix" -> FixPage()
                        else -> HomePage(
                            onModels = { page = "models" },
                            onPatterns = { page = "patterns" },
                            onCalculator = { page = "calculator" },
                            onFix = { page = "fix" },
                            onGender = { gender = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(language: String, onLanguage: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Ink).padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("H6N COUTURE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("فنّ التفصيل والأناقة المحتشمة", color = Color(0xFFD7E5E1), fontSize = 12.sp)
        }
        var expanded by remember { mutableStateOf(false) }
        Box {
            Text(language + "  ▾", color = Color.White, modifier = Modifier.clickable { expanded = true }.padding(8.dp))
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf("العربية", "Français", "English").forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { onLanguage(it); expanded = false })
                }
            }
        }
    }
}

@Composable
private fun HomePage(onModels: () -> Unit, onPatterns: () -> Unit, onCalculator: () -> Unit, onFix: () -> Unit, onGender: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE5EEE8)), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("صمّم، فصّل، وأبدع", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(6.dp))
                    Text("مساحة عمل تساعدك من اختيار الموديل إلى حساب القماش وضبط المقاس.", color = Ink, lineHeight = 22.sp)
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onModels) { Text("اكتشف الموديلات") }
                }
            }
        }
        item { Text("اختر مجموعة الأزياء", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryCard("أزياء نسائية محتشمة", "حجابات • عبايات • جلابيب", Modifier.weight(1f)) { onGender("نساء"); onModels() }
                CategoryCard("أزياء رجالية", "قندورة • جلابية • برنوس", Modifier.weight(1f)) { onGender("رجال"); onModels() }
            }
        }
        item {
            CategoryCard("اللباس التراثي الجزائري", "الوهراني • القبائلي • التلمساني • القسنطيني • الشاوي", Modifier.fillMaxWidth()) { onGender("تراث"); onModels() }
        }
        item { Text("أدوات الخياط", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryCard("حساب القماش", "تقدير أولي حسب القياسات", Modifier.weight(1f), onCalculator)
                CategoryCard("تصحيح المقاس", "حلول لمشاكل التفصيل", Modifier.weight(1f), onFix)
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("مسار العمل", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
                    Text("1. اختر القطعة  2. أدخل القياسات  3. حدّد القماش واللون  4. راجع تعليمات القص والخياطة", color = Ink, lineHeight = 23.sp)
                }
            }
        }
        item { Text("ملاحظة: المعاينة ثلاثية الأبعاد والتجربة على الصورة ومكتبة الباترونات الاحترافية مراحل تطوير لاحقة، وليست متاحة بعد في هذه النسخة.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

@Composable
private fun CategoryCard(title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Teal, fontSize = 15.sp)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private data class Garment(val name: String, val group: String, val note: String)
private val garments = listOf(
    Garment("عباية كلاسيكية", "نساء", "قصة مستقيمة • أكمام واسعة • طول كامل"),
    Garment("عباية فراشة", "نساء", "اتساع جانبي • حركة مريحة"),
    Garment("جلابية نسائية", "نساء", "ياقة بسيطة • أساور اختيارية"),
    Garment("فستان محتشم", "نساء", "خصر مريح • تنورة واسعة"),
    Garment("حجاب طويل", "نساء", "خيارات أطوال وأقمشة انسيابية"),
    Garment("قندورة جزائرية", "رجال", "قصة تقليدية • فتحة صدر"),
    Garment("جلابية رجالية", "رجال", "قصة مريحة • جيوب اختيارية"),
    Garment("برنوس", "رجال", "قطعة خارجية واسعة • غطاء رأس"),
    Garment("القندورة الوهرانية", "تراث", "قندورة تقليدية من تراث وهران • تُراجع تفاصيل التطريز والقصة حسب المنطقة والحرفة"),
    Garment("البلوزة الوهرانية", "تراث", "لباس نسائي تقليدي وهراني • خيارات للصدر والأكمام والتطريز"),
    Garment("اللباس القبائلي التقليدي", "تراث", "فستان قبائلي بألوان وزخارف تقليدية • حزام وتفاصيل حسب المنطقة"),
    Garment("القفطان التلمساني", "تراث", "لباس احتفالي تقليدي • تطريز وخامات تحتاج مرجعاً حرفياً"),
    Garment("الشدة التلمسانية", "تراث", "طقم عروس تقليدي متعدد القطع • يُعرض كملف تراثي مستقل"),
    Garment("القندورة القسنطينية", "تراث", "قندورة تقليدية مطرزة • تُوثق اختلافات القص والتزيين"),
    Garment("الملحفة الشاوية", "تراث", "لباس تقليدي نسائي من الأوراس • طريقة اللف والتثبيت تختلف"),
    Garment("الحايك الجزائري", "تراث", "لباس تقليدي خارجي • دليل لفّ وطيّ وحفظ القماش"),
    Garment("الفوطة القبائلية", "تراث", "قطعة نسيج تقليدية • مقاسات وطرق ربط متنوعة"),
    Garment("البرنوس التقليدي", "تراث", "لباس خارجي جزائري • خيارات الصوف والوبر والغطاء")
)

@Composable
private fun ModelsPage(gender: String, onGender: (String) -> Unit, chosenColor: Color, onColor: (Color) -> Unit) {
    var selected by remember { mutableStateOf(garments.first()) }
    val palette = listOf(Color(0xFF172E29), Color(0xFFB7A18A), Color(0xFFE8DCC7), Color(0xFF263C68), Color(0xFF7B303B), Color(0xFF222222), Color(0xFFF4F0E8))
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("كتالوج الموديلات", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("نساء", "رجال", "تراث").forEach { g ->
                    FilterChip(selected = gender == g, onClick = { onGender(g) }, label = { Text(if (g == "تراث") "التراث الجزائري" else "أزياء $g") })
                }
            }
        }
        items(garments.filter { it.group == gender }) { item ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (selected == item) Color(0xFFE7F0EB) else Color.White), modifier = Modifier.fillMaxWidth().clickable { selected = item }) {
                Column(Modifier.padding(15.dp)) {
                    Text(item.name, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
                    Text(item.note, color = Color.DarkGray, fontSize = 13.sp)
                    if (selected == item) Text("تم اختيار هذا الموديل", color = Teal, fontSize = 12.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("اختيار لون القماش", fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        palette.forEach { color ->
                            Box(Modifier.size(34.dp).background(color, RoundedCornerShape(50)).clickable { onColor(color) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).background(chosenColor, RoundedCornerShape(7.dp)))
                        Spacer(Modifier.width(8.dp))
                        Text("اللون المختار • معاينة لونية أولية", fontSize = 12.sp, color = Ink)
                    }
                }
            }
        }
        item { Text("الخطوة التالية: إضافة رسم أمامي وخلفي قابل لتعديل الأكمام والياقة والطول والاتساع، ثم ربط كل موديل بباترون موثّق.", color = Color.Gray, fontSize = 12.sp, lineHeight = 18.sp) }
    }
}

@Composable
private fun CalculatorPage() {
    var chest by remember { mutableStateOf("") }
    var length by remember { mutableStateOf("") }
    var sleeve by remember { mutableStateOf("") }
    var width by remember { mutableStateOf("") }
    var garment by remember { mutableStateOf("عباية / جلابية") }
    var result by remember { mutableStateOf<Double?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("حاسبة القماش والقياسات", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item { Text("أدخل القياسات بالسنتيمتر. النتيجة تقديرية وتحتاج مراجعة الخياط حسب عرض القماش والموديل.", color = Color.Gray, fontSize = 13.sp) }
        item {
            Text("نوع القطعة", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("عباية / جلابية", "قندورة", "فستان").forEach { v ->
                    FilterChip(selected = garment == v, onClick = { garment = v; result = null }, label = { Text(v) })
                }
            }
        }
        item { MeasureField("محيط الصدر", chest) { chest = it; result = null } }
        item { MeasureField("طول القطعة", length) { length = it; result = null } }
        item { MeasureField("طول الكم", sleeve) { sleeve = it; result = null } }
        item { MeasureField("عرض القماش (سم)", width) { width = it; result = null } }
        item {
            Button(onClick = {
                val l = length.toDoubleOrNull()
                val w = width.toDoubleOrNull()
                val c = chest.toDoubleOrNull()
                val s = sleeve.toDoubleOrNull()
                result = if (l != null && w != null && c != null && s != null && l > 0 && w > 0 && c > 0 && s > 0) {
                    val base = if (w >= 140) l * 2 + s * 0.35 else l * 2.4 + s * 0.5
                    (base / 100.0) + if (garment == "فستان") 0.5 else 0.3
                } else null
            }, modifier = Modifier.fillMaxWidth()) { Text("احسب كمية القماش") }
        }
        item {
            result?.let {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE5EEE8))) {
                    Column(Modifier.padding(16.dp)) {
                        Text("التقدير الأولي", fontWeight = FontWeight.Bold, color = Ink)
                        Text(String.format("%.1f متر تقريباً", it), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Teal)
                        Text("أضف هامشاً للتطريز والانكماش وتصحيح القص. لا تعتمد النتيجة وحدها للشراء النهائي.", fontSize = 12.sp, color = Ink)
                    }
                }
            }
        }
    }
}

@Composable
private fun MeasureField(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
}

@Composable
private fun FixPage() {
    val problems = listOf(
        "القطعة ضيقة" to "راجع محيط الجسم وبدل الخياطة. يمكن تحرير الجوانب إذا كان القماش يسمح بوجود احتياط.",
        "القطعة واسعة" to "حدّد مقدار الزيادة بالتناظر على الجانبين، ثم جرّب بالدبابيس قبل إعادة الخياطة.",
        "الطول زائد أو ناقص" to "قِس من نقطة ثابتة بالحذاء أو بدون حذاء حسب الاستعمال، وحدّد خط الثنية قبل القص.",
        "تجاعيد عند الكتف" to "افحص ميل الكتف وتوازن الأمام والخلف، ولا تقص قبل تحديد مصدر الشد.",
        "الأكمام غير مريحة" to "راجع دوران العضد وارتفاع رأس الكم واتساع فتحة الإبط.",
        "الياقة لا تستقر" to "راجع قياس الرقبة وشكل فتحة الرقبة وتطابق طول الياقة مع الفتحة."
    )
    var expanded by remember { mutableStateOf(-1) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("مساعد تصحيح أخطاء التفصيل", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink) }
        item { Text("اختر المشكلة لعرض فحوصات أولية. تختلف المعالجة حسب نوع القماش والباترون.", color = Color.Gray, fontSize = 13.sp) }
        items(problems.size) { index ->
            val item = problems[index]
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { expanded = if (expanded == index) -1 else index }) {
                Column(Modifier.padding(15.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.first, fontWeight = FontWeight.Bold, color = Teal)
                        Text(if (expanded == index) "−" else "+", color = Teal, fontSize = 20.sp)
                    }
                    if (expanded == index) {
                        Spacer(Modifier.height(8.dp))
                        Text(item.second, color = Ink, lineHeight = 22.sp)
                    }
                }
            }
        }
        item { Text("سنضيف لاحقاً تشخيصاً مصوّراً خطوة بخطوة مع أمثلة قبل/بعد لكل عيب.", color = Color.Gray, fontSize = 12.sp) }
    }
}
