package kz.qarjyflow.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kz.qarjyflow.R
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.Currencies
import kz.qarjyflow.domain.model.TransactionType
import kz.qarjyflow.ui.AppViewModelProvider
import kz.qarjyflow.ui.home.bakytbekIcon
import kz.qarjyflow.ui.home.bakytbekLabelRes
import kz.qarjyflow.ui.theme.QarjyTheme

/**
 * Операция қосу экраны маршруты.
 * ИЕСІ: Бақытбек. onBack сақталғаннан кейін алдыңғы экранға қайтарады.
 */
@Composable
fun AddTransactionRoute(
    onBack: () -> Unit,
    viewModel: AddTransactionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AddTransactionEvent.Saved -> onBack()
            }
        }
    }

    AddTransactionScreen(
        uiState = uiState,
        onBack = onBack,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onCurrencyChange = viewModel::onCurrencyChange,
        onCategoryChange = viewModel::onCategoryChange,
        onNoteChange = viewModel::onNoteChange,
        onSaveClick = viewModel::save
    )
}

/** Операция қосу экраны (state hoisting, экран бұрылғанда күй сақталады). */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(
    uiState: AddTransactionUiState,
    onBack: () -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onCategoryChange: (Category) -> Unit,
    onNoteChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currencyMenuExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.add_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Кіріс / Шығыс ауыстырғышы
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilterChip(
                    selected = uiState.type == TransactionType.EXPENSE,
                    onClick = { onTypeChange(TransactionType.EXPENSE) },
                    label = { Text(stringResource(R.string.add_type_expense)) },
                    leadingIcon = if (uiState.type == TransactionType.EXPENSE) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = uiState.type == TransactionType.INCOME,
                    onClick = { onTypeChange(TransactionType.INCOME) },
                    label = { Text(stringResource(R.string.add_type_income)) },
                    leadingIcon = if (uiState.type == TransactionType.INCOME) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }

            // 2. Сома өрісі (цифрлық пернетақта + қате мәтіні)
            val amountErrorText = when (uiState.amountError) {
                AmountError.EMPTY -> stringResource(R.string.add_amount_error_empty)
                AmountError.NOT_POSITIVE -> stringResource(R.string.add_amount_error_positive)
                null -> null
            }
            OutlinedTextField(
                value = uiState.amountInput,
                onValueChange = onAmountChange,
                label = { Text(stringResource(R.string.add_amount_label)) },
                placeholder = { Text(stringResource(R.string.add_amount_placeholder)) },
                singleLine = true,
                isError = amountErrorText != null,
                supportingText = amountErrorText?.let { text -> { Text(text) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Валюта таңдау (уақытша жергілікті тізім, Нұрасыл CurrencyPicker қосқанша)
            ExposedDropdownMenuBox(
                expanded = currencyMenuExpanded,
                onExpandedChange = { currencyMenuExpanded = !currencyMenuExpanded }
            ) {
                OutlinedTextField(
                    value = uiState.currency,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.add_currency_label)) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = currencyMenuExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = currencyMenuExpanded,
                    onDismissRequest = { currencyMenuExpanded = false }
                ) {
                    Currencies.supported.forEach { code ->
                        DropdownMenuItem(
                            text = { Text(code) },
                            onClick = {
                                onCurrencyChange(code)
                                currencyMenuExpanded = false
                            }
                        )
                    }
                }
            }

            // 4. Санаттар тізімі (FilterChip)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.add_category_label),
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Category.forType(uiState.type).forEach { category ->
                        FilterChip(
                            selected = uiState.category == category,
                            onClick = { onCategoryChange(category) },
                            label = { Text(stringResource(category.bakytbekLabelRes())) },
                            leadingIcon = {
                                Icon(
                                    imageVector = category.bakytbekIcon(),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        )
                    }
                }
                if (uiState.categoryError) {
                    Text(
                        text = stringResource(R.string.add_category_error_mismatch),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // 5. Ескертпе
            OutlinedTextField(
                value = uiState.note,
                onValueChange = onNoteChange,
                label = { Text(stringResource(R.string.add_note_label)) },
                placeholder = { Text(stringResource(R.string.add_note_placeholder)) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 6. Сақтау батырмасы
            Button(
                onClick = onSaveClick,
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(text = stringResource(R.string.add_save_button))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddTransactionScreenPreview() {
    QarjyTheme {
        AddTransactionScreen(
            uiState = AddTransactionUiState(
                type = TransactionType.EXPENSE,
                amountInput = "4500",
                currency = "KZT",
                category = Category.FOOD,
                note = "Түскі ас"
            ),
            onBack = {},
            onTypeChange = {},
            onAmountChange = {},
            onCurrencyChange = {},
            onCategoryChange = {},
            onNoteChange = {},
            onSaveClick = {}
        )
    }
}
