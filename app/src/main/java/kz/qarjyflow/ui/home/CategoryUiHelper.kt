package kz.qarjyflow.ui.home

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.Category

/**
 * Санат атауы мен белгішесі (уақытша көмекші, Нұрдаулеттің Labels.kt дайын болғанша).
 */
@StringRes
fun Category.bakytbekLabelRes(): Int = when (this) {
    Category.FOOD -> R.string.cat_food
    Category.TRANSPORT -> R.string.cat_transport
    Category.HOUSING -> R.string.cat_housing
    Category.HEALTH -> R.string.cat_health
    Category.EDUCATION -> R.string.cat_education
    Category.ENTERTAINMENT -> R.string.cat_entertainment
    Category.SHOPPING -> R.string.cat_shopping
    Category.OTHER_EXPENSE -> R.string.cat_other_expense
    Category.SALARY -> R.string.cat_salary
    Category.SCHOLARSHIP -> R.string.cat_scholarship
    Category.GIFT -> R.string.cat_gift
    Category.OTHER_INCOME -> R.string.cat_other_income
}

fun Category.bakytbekIcon(): ImageVector = when (this) {
    Category.FOOD -> Icons.Filled.Restaurant
    Category.TRANSPORT -> Icons.Filled.DirectionsBus
    Category.HOUSING -> Icons.Filled.Home
    Category.HEALTH -> Icons.Filled.LocalHospital
    Category.EDUCATION -> Icons.Filled.School
    Category.ENTERTAINMENT -> Icons.Filled.Movie
    Category.SHOPPING -> Icons.Filled.ShoppingBag
    Category.OTHER_EXPENSE -> Icons.Filled.MoreHoriz
    Category.SALARY -> Icons.Filled.Payments
    Category.SCHOLARSHIP -> Icons.Filled.School
    Category.GIFT -> Icons.Filled.CardGiftcard
    Category.OTHER_INCOME -> Icons.Filled.AccountBalanceWallet
}
