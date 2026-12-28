package com.krevbot.brewratio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF171717)
private val Paper = Color(0xFFF5F3EE)
private val Mid = Color(0xFF686868)
private val Line = Color(0xFFB9B6AF)
private val Accent = Color(0xFF514638)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(245, 243, 238)
        window.navigationBarColor = android.graphics.Color.rgb(245, 243, 238)
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { BrewRatioApp() }
    }
}

@Composable
private fun BrewRatioApp() {
    var coffeeText by remember { mutableStateOf("30") }
    var ratio by remember { mutableStateOf(12.0) }
    var customRatioText by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("16") }
    var retentionText by remember { mutableStateOf("1.6") }
    var reverseMode by remember { mutableStateOf(false) }
    var customMode by remember { mutableStateOf(false) }

    val coffee = coffeeText.toDoubleOrNull()?.takeIf { it > 0.0 }
    val retention = retentionText.toDoubleOrNull()?.takeIf { it >= 0.0 } ?: 1.6
    val selectedRatio = if (customMode) customRatioText.toDoubleOrNull()?.takeIf { it > 0.0 } else ratio
    val target = targetText.toDoubleOrNull()?.takeIf { it > 0.0 }
    val result = if (coffee != null && selectedRatio != null) runCatching {
        BrewMath.calculate(coffee, selectedRatio, retention)
    }.getOrNull() else null
    val reverseCoffee = if (target != null && selectedRatio != null && selectedRatio > retention) runCatching {
        BrewMath.coffeeForTargetBeverage(target, selectedRatio, retention)
    }.getOrNull() else null

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Paper, contentColor = Ink) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("BREW RATIO", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("A little science. A better cup.", fontSize = 14.sp, color = Mid)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("BREWER")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Chemex", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Text("·  8-cup", color = Mid, fontSize = 15.sp)
                        Spacer(Modifier.weight(1f))
                        Text("DEFAULT", color = Mid, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Text("More brewing methods coming later.", color = Mid, fontSize = 12.sp)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel(if (reverseMode) "TARGET FINISHED COFFEE" else "COFFEE BEANS")
                    if (!reverseMode) NumberField(coffeeText, { coffeeText = it }, "grams") else NumberField(targetText, { targetText = it }, "US fl oz")
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel("COFFEE-TO-WATER RATIO")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(12.0, 14.0, 16.0).forEach { preset ->
                            val selected = !customMode && ratio == preset
                            Box(
                                Modifier.weight(1f).background(if (selected) Ink else Color.Transparent, RoundedCornerShape(10.dp))
                                    .clickable { ratio = preset; customMode = false }.padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("1:${preset.toInt()}", color = if (selected) Paper else Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            Modifier.weight(1f).background(if (customMode) Ink else Color.Transparent, RoundedCornerShape(10.dp))
                                .clickable { customMode = true; if (customRatioText.isBlank()) customRatioText = ratio.toInt().toString() }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Custom", color = if (customMode) Paper else Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (customMode) NumberField(customRatioText, { customRatioText = it }, "water per 1 g coffee")
                }
                if (!reverseMode) {
                    ResultCard("WATER TO USE", result?.let { BrewMath.formatGrams(it.waterGrams) } ?: "—", "grams",
                        result?.let { "${BrewMath.formatOunces(it.waterGrams / BrewMath.GRAMS_PER_US_FL_OZ)} US fl oz water" } ?: "Enter a valid coffee weight and ratio.")
                    ResultCard("ESTIMATED BREWED COFFEE", result?.let { BrewMath.formatOunces(it.beverageOunces) } ?: "—", "US fl oz",
                        result?.let { "${BrewMath.formatGrams(it.beverageGrams)} g beverage · approx. ${BrewMath.formatGrams(it.retainedWaterGrams)} g held by grounds" } ?: "")
                    MugCard(result?.beverageOunces ?: 0.0, target ?: 16.0)
                } else {
                    ResultCard("COFFEE BEANS NEEDED", reverseCoffee?.let { BrewMath.formatGrams(it) } ?: "—", "grams",
                        "Based on target volume and retention estimate.")
                    ResultCard("WATER TO USE", reverseCoffee?.let { BrewMath.formatGrams(it * selectedRatio!!) } ?: "—", "grams",
                        reverseCoffee?.let { "${BrewMath.formatOunces(it * selectedRatio!! / BrewMath.GRAMS_PER_US_FL_OZ)} US fl oz water" } ?: "Check target, ratio, and retention.")
                }
                Row(Modifier.fillMaxWidth().clickable { reverseMode = !reverseMode }.padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center) {
                    Text(if (reverseMode) "← Calculate from coffee weight" else "Calculate from desired cup size →",
                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    SectionLabel("BREW CALIBRATION")
                    Text("Estimated water held by grounds", fontSize = 13.sp)
                    NumberField(retentionText, { retentionText = it }, "g water / g coffee")
                    Text("Starts at 1.6 g/g, based on a measured Chemex brew. This is a personal estimate, not a universal constant. Adjust as you collect more results.",
                        color = Mid, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Text("Offline · Made for the morning ritual", Modifier.fillMaxWidth(), color = Mid, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 10.sp, color = Mid, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
}

@Composable
private fun NumberField(value: String, onValueChange: (String) -> Unit, unit: String) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), color = Color.White, border = BorderStroke(1.dp, Line)) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = { if (it.length <= 8 && it.matches(Regex("^\\d*\\.?\\d*$"))) onValueChange(it) },
                singleLine = true,
                textStyle = TextStyle(fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = Ink),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            Text(unit, color = Mid, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ResultCard(title: String, value: String, unit: String, detail: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            SectionLabel(title)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(value, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(unit, color = Mid, fontSize = 13.sp, modifier = Modifier.padding(bottom = 5.dp))
            }
            Text(detail, color = Mid, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun MugCard(estimatedOz: Double, targetOz: Double) {
    val filled = if (targetOz > 0.0) (estimatedOz / targetOz).coerceIn(0.0, 1.0) else 0.0
    val enough = estimatedOz >= targetOz
    Surface(color = Color.Transparent, border = BorderStroke(1.dp, Line), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TRAVEL MUG", fontSize = 10.sp, color = Mid, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Spacer(Modifier.weight(1f))
                Text("${targetOz.toInt()} oz target", fontSize = 12.sp, color = Mid)
            }
            Box(Modifier.fillMaxWidth().height(9.dp).background(Color(0xFFE0DED8), RoundedCornerShape(20.dp))) {
                Box(Modifier.fillMaxWidth(filled.toFloat()).height(9.dp).background(Accent, RoundedCornerShape(20.dp)))
            }
            Text(if (enough) "Estimated yield meets your target." else
                "About ${BrewMath.formatOunces(targetOz - estimatedOz)} oz short of your target.",
                fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
