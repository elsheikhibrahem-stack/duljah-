package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.prayer.PrayerCalculationMethod
import com.example.prayer.PrayerScheduleCalculator
import com.example.prayer.PresetCity
import com.example.ui.theme.DuljahThemeTokens
import java.util.Locale

@Composable
fun PresetCitiesDialog(
    selectedCityName: String,
    onSelectCity: (PresetCity) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    var query by remember { mutableStateOf("") }
    val filteredCities = remember(query) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            PrayerScheduleCalculator.PRESET_CITIES
        } else {
            PrayerScheduleCalculator.PRESET_CITIES.filter {
                it.name.contains(trimmed, ignoreCase = true) ||
                    it.country.contains(trimmed, ignoreCase = true)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "اختيار مدينة محفوظة",
                color = colors.text,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("ابحث باسم المدينة أو الدولة") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedLabelColor = colors.gold,
                        unfocusedLabelColor = colors.muted,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                        cursorColor = colors.gold,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_search_input"),
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(filteredCities, key = { "${it.name}_${it.country}" }) { city ->
                        val isSelected = city.name == selectedCityName
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) colors.gold.copy(alpha = 0.14f) else colors.surfaceAlt,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) colors.gold else colors.border,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectCity(city)
                                    onDismiss()
                                }
                                .testTag("preset_city_item_${city.name}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) colors.gold else colors.text,
                                    )
                                    Text(
                                        text = "${city.country} · ${city.recommendedMethod.arabicName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = colors.gold)
            }
        },
    )
}

@Composable
fun ManualLocationDialog(
    initialCityName: String,
    initialLatitude: Double,
    initialLongitude: Double,
    onSave: (String, Double, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    var cityInput by remember(initialCityName) { mutableStateOf(initialCityName) }
    var latInput by remember(initialLatitude) {
        mutableStateOf(String.format(Locale.US, "%.4f", initialLatitude))
    }
    var lonInput by remember(initialLongitude) {
        mutableStateOf(String.format(Locale.US, "%.4f", initialLongitude))
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "إدخال الإحداثيات يدوياً",
                color = colors.text,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val dialogFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.gold,
                    unfocusedBorderColor = colors.border,
                    focusedLabelColor = colors.gold,
                    unfocusedLabelColor = colors.muted,
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                    cursorColor = colors.gold,
                )
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    label = { Text("اسم المدينة أو المنطقة") },
                    singleLine = true,
                    colors = dialogFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_city_input"),
                )
                OutlinedTextField(
                    value = latInput,
                    onValueChange = {
                        latInput = it
                        errorMsg = null
                    },
                    label = { Text("خط العرض (Latitude: -90..90)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = dialogFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_lat_input"),
                )
                OutlinedTextField(
                    value = lonInput,
                    onValueChange = {
                        lonInput = it
                        errorMsg = null
                    },
                    label = { Text("خط الطول (Longitude: -180..180)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = dialogFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_lon_input"),
                )
                errorMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lat = latInput.trim().replace(',', '.').toDoubleOrNull()
                    val lon = lonInput.trim().replace(',', '.').toDoubleOrNull()
                    if (lat == null || lat !in -89.9..89.9) {
                        errorMsg = "يرجى إدخال خط عرض صحيح بين -89.9 و 89.9"
                    } else if (lon == null || lon !in -180.0..180.0) {
                        errorMsg = "يرجى إدخال خط طول صحيح بين -180 و 180"
                    } else {
                        onSave(cityInput, lat, lon)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.gold,
                    contentColor = colors.onGold,
                ),
                modifier = Modifier.testTag("save_manual_location_button"),
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = colors.muted)
            }
        },
    )
}

@Composable
fun CalculationMethodDialog(
    selectedMethod: PrayerCalculationMethod,
    onSelectMethod: (PrayerCalculationMethod) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "طريقة حساب المواقيت",
                color = colors.text,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(PrayerCalculationMethod.entries, key = { it.key }) { method ->
                    val selected = method == selectedMethod
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onSelectMethod(method)
                                onDismiss()
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("calc_method_${method.key}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = {
                                onSelectMethod(method)
                                onDismiss()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colors.gold,
                                unselectedColor = colors.muted,
                            ),
                        )
                        Text(
                            text = method.arabicName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) colors.gold else colors.text,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = colors.gold)
            }
        },
    )
}

@Composable
fun OffsetMinutesDialog(
    title: String,
    subtitle: String,
    initialMinutes: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = DuljahThemeTokens.colors
    var minutesInput by remember(initialMinutes) { mutableStateOf(initialMinutes.toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(title, color = colors.text, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                Spacer(modifier = Modifier.height(2.dp))
                OutlinedTextField(
                    value = minutesInput,
                    onValueChange = {
                        minutesInput = it.filter { ch -> ch.isDigit() }
                        errorMsg = null
                    },
                    label = { Text("عدد الدقائق (0 إلى 180)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.border,
                        focusedLabelColor = colors.gold,
                        unfocusedLabelColor = colors.muted,
                        focusedTextColor = colors.text,
                        unfocusedTextColor = colors.text,
                        cursorColor = colors.gold,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offset_minutes_input"),
                )
                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = colors.danger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = minutesInput.toIntOrNull()
                    if (value == null || value !in 0..180) {
                        errorMsg = "أدخل عدداً صحيحاً من 0 إلى 180 دقيقة"
                    } else {
                        onSave(value)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.gold,
                    contentColor = colors.onGold,
                ),
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = colors.muted)
            }
        },
    )
}
