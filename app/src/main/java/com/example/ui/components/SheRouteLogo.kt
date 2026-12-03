package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun SheRouteLogo(
    size: Dp = 48.dp,
    logoSize: Dp = size,
    modifier: Modifier = Modifier
) {
    val actualSize = if (logoSize != 48.dp) logoSize else size

    Box(
        modifier = modifier.size(actualSize),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.sheroute_logo),
            contentDescription = "SheRoute Official Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}
