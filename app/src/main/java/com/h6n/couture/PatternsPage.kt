package com.h6n.couture

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.max

private val PatternInk = Color(0xFF20333A)\nprivate val PatternTeal = Color(0xFF287C78)\n\nprivate data class DraftMeasurement(val label: String, val value: String, val update: (String) -> Unit)

private data class DraftPiece(val name: String, val width: Double, val height: Double, val note: String)

@Composable
fun PatternsPage() {
    var garment by remember { mutableStateOf("عباية مستقيمة") }
    var chest by remember { mutableStateOf("100") }
    var waist by remember { mutableStateOf("86") }
    var hip by remember { mutableStateOf("106") }
    var shoulder by remember { mutableStateOf("40") }
    var neck by remember { mutableStateOf("38") }
    var garmentLength by remember { mutableStateOf("140") }
    var backLength by remember { mutableStateOf("42") }
    var sleeveLength by remember { mutableStateOf("58") }
    var bicep by remember { mutableStateOf("34") }
    var wrist by remember { mutableStateOf("18") }
    var ease by remember { mutableStateOf("12") }
    var fabricWidth by remember { mutableStateOf("150") }
    var calculated by remember { mutableStateOf(false) }

    val fields = listOf(
        DraftMeasurement("محيط الصدر", chest) { chest = it; calculated = false },
        DraftMeasurement("محيط الخصر", waist) { waist = it; calculated = false },
        DraftMeasurement("محيط الأرداف", hip) { hip = it; calculated = false },
        DraftMeasurement("عرض الكتفين كاملاً", shoulder) { shoulder = it; calculated = false },
        DraftMeasurement("محيط الرقبة", neck) { neck = it; calculated = false },
        DraftMeasurement("طول الظهر إلى الخصر", backLength) { backLength = it; calculated = false },
        DraftMeasurement("طول القطعة", garmentLength) { garmentLength = it; calculated = false },
        DraftMeasurement("طول الكم", sleeveLength) { sleeveLength = it; calculated = false },
        DraftMeasurement("محيط العضد", bicep) { bicep = it; calculated = false },
        DraftMeasurement("محيط المعصم", wrist) { wrist = it; calculated = false },
        DraftMeasurement("عرض القماش", fabricWidth) { fabricWidth = it; calculated = false }
    )
    val numbers = listOf(chest, waist, hip, shoulder, neck, backLength, garmentLength, sleeveLength, bicep, wrist, fabricWidth).map { it.toDoubleOrNull() }
    val valid = numbers.all { it != null && it > 0.0 } && ease.toDoubleOrNull() != null && ease.toDoubleOrNull()!! >= 0.0
    val c = chest.toDoubleOrNull() ?: 0.0
    val w = waist.toDoubleOrNull() ?: 0.0
    val h = hip.toDoubleOrNull() ?: 0.0
    val sh = shoulder.toDoubleOrNull() ?: 0.0
    val n = neck.toDoubleOrNull() ?: 0.0
    val len = garmentLength.toDoubleOrNull() ?: 0.0
    val sl = sleeveLength.toDoubleOrNull() ?: 0.0
    val arm = bicep.toDoubleOrNull() ?: 0.0
    val wr = wrist.toDoubleOrNull() ?: 0.0
    val fw = fabricWidth.toDoubleOrNull() ?: 0.0
    val e = ease.toDoubleOrNull() ?: 0.0
    val bodyQuarter = (max(c, max(w, h)) + e) / 4.0
    val armhole = c / 6.0 + 7.0
    val neckWidth = n / 5.0 + 0.5
    val sleeveHalfWidth = arm / 2.0 + 3.0
    val cuffHalf = wr / 2.0 + 2.0
    val pieces = listOf(
        DraftPiece("الأمام على نصف الجسم", bodyQuarter, len, "يوضع خط المنتصف على ثنية القماش. عمق فتحة الرقبة الأمامية التقريبي: ${fmt(n / 5.0 + 2.0)} سم."),
        DraftPiece("الخلف على نصف الجسم", bodyQuarter, len, "يوضع خط المنتصف على ثنية القماش. عمق رقبة الخلف التقريبي 2.5 سم."),
        DraftPiece("الكم", sleeveHalfWidth, sl, "عرض نصف باترون الكم محسوب من العضد مع راحة حركة. ارتفاع رأس الكم يحتاج تجربة على فتحة الإبط."),
        DraftPiece("مرد/تشطيب الرقبة", neckWidth + 2.0, neckWidth + 2.0, "يُضبط شكله على فتحة الرقبة الفعلية بعد رسم الأمام والخلف.")
    )
    val clothMeters = if (fw >= 140.0) (len * 2.0 + sl * 0.75 + 35.0) / 100.0 else (len * 2.3 + sl + 45.0) / 100.0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("مولّد الباترونات الأساسية", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PatternInk)
            Text("أدخل القياسات بالسنتيمتر ثم أنشئ مسودة أبعاد للقطعة. ابدأ بعينة قماش قبل القص النهائي.", color = Color.Gray, fontSize = 13.sp)
        }
        item {
            Text("نوع الموديل", fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("عباية مستقيمة", "جلابية", "قندورة بسيطة", "فستان واسع").forEach { option ->
                    FilterChip(selected = garment == option, onClick = { garment = option; calculated = false }, label = { Text(option) })
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("قياسات الجسم", fontWeight = FontWeight.Bold, color = PatternInk, fontSize = 17.sp)
                    fields.forEach { field ->
                        OutlinedTextField(
                            value = field.value,
                            onValueChange = field.update,
                            label = { Text(field.label + " (سم)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                    OutlinedTextField(
                        value = ease,
                        onValueChange = { ease = it; calculated = false },
                        label = { Text("راحة الحركة المضافة (سم) — افتراضياً 12") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Button(
                        onClick = { calculated = valid },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = valid
                    ) { Text("أنشئ مسودة الباترون") }
                    if (!valid) Text("أدخل أرقاماً موجبة لكل القياسات، وراحة حركة صفر أو أكثر.", color = Color(0xFFB3261E), fontSize = 12.sp)
                }
            }
        }
        if (calculated) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F0EB)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("نتيجة المسودة — $garment", fontWeight = FontWeight.Bold, color = PatternInk, fontSize = 18.sp)
                        Text("عرض ربع الجسم مع الراحة: ${fmt(bodyQuarter)} سم", color = PatternInk)
                        Text("عمق حفرة الإبط التقديري: ${fmt(armhole)} سم", color = PatternInk)
                        Text("عرض الكتف لكل جهة: ${fmt(sh / 2.0)} سم", color = PatternInk)
                        Text("عرض الرقبة: ${fmt(neckWidth)} سم", color = PatternInk)
                        Text("بدل الخياطة المقترح: 1.5 سم | ثنية الأسفل: 3–4 سم", color = PatternInk)
                    }
                }
            }
            item { Text("أجزاء الباترون", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PatternInk) }
            items(pieces.size) { index ->
                val piece = pieces[index]
                Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(piece.name, fontWeight = FontWeight.Bold, color = PatternTeal, fontSize = 16.sp)
                        Text("العرض المبدئي: ${fmt(piece.width)} سم  •  الطول: ${fmt(piece.height)} سم", color = PatternInk)
                        Text(piece.note, color = Color.DarkGray, fontSize = 12.sp)
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(15.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("تقدير استهلاك القماش", fontWeight = FontWeight.Bold, color = PatternInk)
                        Text("${fmt(clothMeters)} متر تقريباً", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = PatternTeal)
                        Text("التقدير مبدئي فقط؛ يتغير مع عرض القماش، اتساع القصة، التطريز، الجيوب، اتجاه النقشة وتوزيع القطع.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            item {
                Text("ترتيب العمل", fontWeight = FontWeight.Bold, color = PatternInk)
                Text("1) ارسم الأمام والخلف على ورق الباترون. 2) أضف بدل الخياطة والثنيات. 3) طابق طول الكتفين والجوانب وفتحة الإبط. 4) قص عينة تجريبية. 5) جرّب الحركة والجلوس وارسم التصحيحات قبل القماش الأصلي.", color = PatternInk, lineHeight = 22.sp)
            }
        }
        item {
            Text("تنبيه مهني: هذه مسودة حسابية تعليمية وليست باتروناً صناعياً مُختبراً أو ملفاً بالحجم الطبيعي للطباعة. القندورة الوهرانية والبلوزة الوهرانية واللباس القبائلي والقفطان والشدة والملحفة تحتاج باترونات محلية مستقلة ومراجعة حرفي؛ لا نعتبر هذه المعادلات بديلاً عنها.", color = Color(0xFF8A5A18), fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

private fun fmt(value: Double): String = String.format(Locale.US, "%.1f", value)
