package com.geekdroid.infinitenewsreader.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geekdroid.infinitenewsreader.presentation.theme.ChipSelected
import com.geekdroid.infinitenewsreader.presentation.theme.ChipUnselected
import com.geekdroid.infinitenewsreader.presentation.theme.NewsWhite


@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text  = label.replaceFirstChar { it.uppercase() },
        color = if (isSelected) NewsWhite else NewsWhite.copy(alpha = 0.5f),
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        fontSize   = 13.sp,
        modifier   = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) ChipSelected else ChipUnselected)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}