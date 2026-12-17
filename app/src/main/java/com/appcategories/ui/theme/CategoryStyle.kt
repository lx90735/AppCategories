package com.appcategories.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.appcategories.data.AppCategory

val AppCategory.icon: ImageVector
    get() = when (this) {
        AppCategory.SHOPPING -> Icons.Filled.ShoppingBag
        AppCategory.SOCIAL -> Icons.Filled.Forum
        AppCategory.PHOTO -> Icons.Filled.PhotoCamera
        AppCategory.VIDEO -> Icons.Filled.Movie
        AppCategory.MUSIC -> Icons.Filled.MusicNote
        AppCategory.NEWS -> Icons.Filled.Newspaper
        AppCategory.READING -> Icons.Filled.MenuBook
        AppCategory.FINANCE -> Icons.Filled.AccountBalanceWallet
        AppCategory.TRAVEL -> Icons.Filled.DirectionsBus
        AppCategory.TOOLS -> Icons.Filled.Build
        AppCategory.EDUCATION -> Icons.Filled.School
        AppCategory.HEALTH -> Icons.Filled.FitnessCenter
        AppCategory.GAME -> Icons.Filled.SportsEsports
        AppCategory.OFFICE -> Icons.Filled.WorkOutline
        AppCategory.LIFE -> Icons.Filled.Spa
        AppCategory.OTHER -> Icons.Filled.Category
        AppCategory.UNSORTED -> Icons.Filled.QuestionMark
    }

val AppCategory.color: Color
    get() = Color(colorHex)
