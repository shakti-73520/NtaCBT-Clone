package com.memoneet.qbank.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.memoneet.qbank.ui.theme.MemoColors

data class DropdownOption(
    val id: String,
    val label: String,
    val count: Int? = null,
    val groupTag: String? = null
)

@Composable
fun HierarchyDropdownField(
    title: String,
    defaultLabel: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    options: List<DropdownOption>,
    selectedIds: Set<String>,
    onToggleOption: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val summaryText = when {
        selectedIds.isEmpty() -> defaultLabel
        selectedIds.size == 1 -> options.firstOrNull { it.id in selectedIds }?.label ?: "1 selected"
        else -> "${selectedIds.size} selected"
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = MemoColors.ShadowTint,
                    spotColor = MemoColors.ShadowTint
                )
                .clickable(enabled = enabled) { expanded = true },
            shape = RoundedCornerShape(18.dp),
            color = MemoColors.CardWhite
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(iconBg, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = MemoColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = summaryText,
                        color = if (selectedIds.isEmpty()) MemoColors.TextSecondary else MemoColors.PrimaryBlue,
                        fontSize = 13.sp,
                        fontWeight = if (selectedIds.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(MemoColors.PillBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand $title",
                        tint = MemoColors.PrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (expanded) {
            DropdownChecklistPopup(
                title = title,
                options = options,
                selectedIds = selectedIds,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                onToggleOption = onToggleOption,
                onSelectAll = onSelectAll,
                onClear = onClear,
                onDismiss = {
                    expanded = false
                    searchQuery = ""
                }
            )
        }
    }
}

@Composable
fun CompactFilterRow(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    options: List<DropdownOption>,
    selectedIds: Set<String>,
    onToggleOption: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val valueText = when {
        selectedIds.isEmpty() -> "Any"
        selectedIds.size == 1 -> options.firstOrNull { it.id in selectedIds }?.label ?: "1 selected"
        else -> "${selectedIds.size} selected"
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = MemoColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (selectedIds.isEmpty()) MemoColors.SoftTintBg else MemoColors.TintBlue
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = valueText,
                        color = if (selectedIds.isEmpty()) MemoColors.TextSecondary else MemoColors.PrimaryBlue,
                        fontSize = 12.sp,
                        fontWeight = if (selectedIds.isEmpty()) FontWeight.Medium else FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = if (selectedIds.isEmpty()) MemoColors.TextSecondary else MemoColors.PrimaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (expanded) {
            DropdownChecklistPopup(
                title = label,
                options = options,
                selectedIds = selectedIds,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                onToggleOption = onToggleOption,
                onSelectAll = onSelectAll,
                onClear = onClear,
                onDismiss = {
                    expanded = false
                    searchQuery = ""
                }
            )
        }
    }
}

@Composable
private fun DropdownChecklistPopup(
    title: String,
    options: List<DropdownOption>,
    selectedIds: Set<String>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onToggleOption: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val showSearch = options.size > 10
    val groupTags = remember(options) {
        options.mapNotNull { it.groupTag }.distinct()
    }
    var selectedGroupTag by remember { mutableStateOf<String?>(null) }

    val filteredOptions = remember(options, searchQuery, selectedGroupTag) {
        options.filter { opt ->
            val matchesGroup = selectedGroupTag == null || opt.groupTag == selectedGroupTag
            val matchesSearch = !showSearch || searchQuery.isBlank() ||
                opt.label.contains(searchQuery.trim(), ignoreCase = true)
            matchesGroup && matchesSearch
        }
    }

    Popup(
        alignment = Alignment.TopCenter,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .shadow(18.dp, RoundedCornerShape(20.dp), ambientColor = MemoColors.ShadowTint, spotColor = MemoColors.ShadowTint),
            shape = RoundedCornerShape(20.dp),
            color = MemoColors.CardWhite,
            border = BorderStroke(1.dp, MemoColors.DividerLight)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$title (${options.size})",
                        color = MemoColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        TextButton(onClick = onSelectAll) {
                            Text("Select All", color = MemoColors.PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = onClear) {
                            Text("Clear", color = MemoColors.AccentAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = MemoColors.TextSecondary)
                        }
                    }
                }

                if (showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search $title...", fontSize = 13.sp, color = MemoColors.TextSecondary) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MemoColors.TextSecondary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = MemoColors.TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MemoColors.PrimaryBlue,
                            unfocusedBorderColor = MemoColors.DividerLight,
                            focusedTextColor = MemoColors.TextPrimary,
                            unfocusedTextColor = MemoColors.TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    )
                }

                if (groupTags.size > 1) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item {
                            val allSel = selectedGroupTag == null
                            Surface(
                                modifier = Modifier.clickable { selectedGroupTag = null },
                                shape = RoundedCornerShape(16.dp),
                                color = if (allSel) MemoColors.PrimaryBlue else MemoColors.SoftTintBg
                            ) {
                                Text(
                                    text = "All",
                                    color = if (allSel) Color.White else MemoColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        items(groupTags) { tag ->
                            val isSel = selectedGroupTag == tag
                            Surface(
                                modifier = Modifier.clickable { selectedGroupTag = if (isSel) null else tag },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSel) MemoColors.PrimaryBlue else MemoColors.SoftTintBg
                            ) {
                                Text(
                                    text = tag,
                                    color = if (isSel) Color.White else MemoColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MemoColors.DividerLight)

                if (filteredOptions.isEmpty()) {
                    Text(
                        text = "No matching options",
                        color = MemoColors.TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                    ) {
                        items(filteredOptions, key = { it.id }) { opt ->
                            val checked = opt.id in selectedIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleOption(opt.id) }
                                    .background(if (checked) MemoColors.TintBlue.copy(alpha = 0.45f) else Color.Transparent)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onToggleOption(opt.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MemoColors.PrimaryBlue,
                                        uncheckedColor = MemoColors.TextSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = opt.label,
                                    color = MemoColors.TextPrimary,
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (opt.count != null) {
                                    Text(
                                        text = "${opt.count}",
                                        color = MemoColors.TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
