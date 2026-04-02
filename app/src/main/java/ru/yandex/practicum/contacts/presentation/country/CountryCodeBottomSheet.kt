package ru.yandex.practicum.contacts.presentation.country

import androidx.compose.runtime.Composable
import ru.yandex.practicum.contacts.R
import ru.yandex.practicum.contacts.data.models.CountryCode
import ru.yandex.practicum.contacts.presentation.ui.components.CommonBottomSheet

@Composable
fun CountryCodeBottomSheet(
    selectedCodes: Set<CountryCode>,
    onCodesSelected: (Set<CountryCode>) -> Unit,
    onDismiss: () -> Unit
) {
    CommonBottomSheet(
        title = stringResource(R.string.filter_by_country_code),
        items = CountryCode.COMMON_CODES,
        selectedItems = selectedCodes,
        onItemsSelected = onCodesSelected,
        onDismiss = onDismiss
    ) { countryCode, isSelected ->
        CountryCodeOption(
            isSelected = isSelected,
            countryCode = countryCode,
            selectedCodes = selectedCodes,
            onCodesSelected = onCodesSelected
        )
    }
}

@Composable
private fun CountryCodeOption(
    isSelected: Boolean,
    countryCode: CountryCode,
    selectedCodes: Set<CountryCode>,
    onCodesSelected: (Set<CountryCode>) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { checked ->
                val newSelection = selectedCodes.toMutableSet()
                if (checked) {
                    newSelection.add(countryCode)
                } else {
                    newSelection.remove(countryCode)
                }
                onCodesSelected(newSelection)
            }
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(countryCode.code)
            Text(
                countryCode.country,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}