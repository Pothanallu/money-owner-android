package com.pothan.personalfinance.presentation.transaction

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubcategoryDropdown(
    subcategories: List<SubcategoryEntity>,
    selectedSubcategory: SubcategoryEntity?,
    onSubcategorySelected: (SubcategoryEntity) -> Unit,
    label: String
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (subcategories.isNotEmpty()) {
                expanded = !expanded
            }
        }
    ) {

        OutlinedTextField(
            value = selectedSubcategory?.name ?: "",

            onValueChange = {},

            readOnly = true,

            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),

            label = {
                Text(label)
            },

            placeholder = {
                Text(
                    if (subcategories.isEmpty()) {
                        "Select a category first"
                    } else {
                        "Select $label"
                    }
                )
            },

            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },

            enabled = subcategories.isNotEmpty()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            subcategories.forEach { subcategory ->

                DropdownMenuItem(
                    text = {
                        Text(subcategory.name)
                    },

                    onClick = {

                        onSubcategorySelected(subcategory)

                        expanded = false
                    }
                )
            }
        }
    }
}