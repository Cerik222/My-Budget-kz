package kz.qarjyflow.ui.components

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.AppError
import kz.qarjyflow.domain.model.Category

/** Санаттың қазақша атауы (strings_nurdaulet.xml). */
@Composable
fun Category.label(): String = stringResource(
    when (this) {
        Category.FOOD -> R.string.label_cat_food
        Category.TRANSPORT -> R.string.label_cat_transport
        Category.HOUSING -> R.string.label_cat_housing
        Category.HEALTH -> R.string.label_cat_health
        Category.EDUCATION -> R.string.label_cat_education
        Category.ENTERTAINMENT -> R.string.label_cat_entertainment
        Category.SHOPPING -> R.string.label_cat_shopping
        Category.OTHER_EXPENSE -> R.string.label_cat_other_expense
        Category.SALARY -> R.string.label_cat_salary
        Category.SCHOLARSHIP -> R.string.label_cat_scholarship
        Category.GIFT -> R.string.label_cat_gift
        Category.OTHER_INCOME -> R.string.label_cat_other_income
    }
)

/** Санатқа сәйкес Material белгішесі. */
fun Category.icon(): ImageVector = when (this) {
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

/** AppError-ды пайдаланушыға түсінікті қазақша мәтінге айналдыру. */
@Composable
fun AppError.message(): String = stringResource(
    when (this) {
        AppError.NO_INTERNET -> R.string.error_no_internet
        AppError.TIMEOUT -> R.string.error_timeout
        AppError.SERVER -> R.string.error_server
        AppError.EMPTY_RESPONSE -> R.string.error_empty_response
        AppError.UNKNOWN -> R.string.error_unknown
    }
)
