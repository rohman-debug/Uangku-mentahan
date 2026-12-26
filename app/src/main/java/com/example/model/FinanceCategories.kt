package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPurple

data class CategoryInfo(
    val name: String,
    val icon: ImageVector,
    val color: Color
)

object FinanceCategories {
    val all: List<CategoryInfo> = listOf(
        CategoryInfo("Uang Sendiri", Icons.Rounded.AccountBalanceWallet, NeonCyan),
        CategoryInfo("Uang Orang Lain", Icons.Rounded.Group, NeonPurple),
        CategoryInfo("Tabungan Luar", Icons.Rounded.Savings, NeonGreen),
        CategoryInfo("Tabungan ATM", Icons.Rounded.AccountBalance, NeonAmber)
    )

    private val map = all.associateBy { it.name.lowercase() }

    fun infoFor(category: String): CategoryInfo {
        return map[category.trim().lowercase()] ?: CategoryInfo(
            name = category.ifBlank { all.first().name },
            icon = Icons.Rounded.AccountBalanceWallet,
            color = NeonCyan
        )
    }
}
