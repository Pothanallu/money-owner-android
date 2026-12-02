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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodDropdown(
    selectedMethod: String,
    onMethodSelected: (String) -> Unit
) {

    val paymentMethods = listOf(
        "UPI",
        "Cash",
        "Debit Card",
        "Credit Card",
        "Bank Transfer",
        "Net Banking",
        "Cheque",
        "Other"
    )

    var expanded by remember {
        mutableStateOf(false)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            expanded = !expanded
        }
    ) {

        OutlinedTextField(

            value = selectedMethod,

            onValueChange = {},

            readOnly = true,

            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),

            label = {
                Text("Payment Method")
            },

            placeholder = {
                Text("Select payment method")
            },

            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            }
        )

        ExposedDropdownMenu(

            expanded = expanded,

            onDismissRequest = {
                expanded = false
            }
        ) {

            paymentMethods.forEach { method ->

                DropdownMenuItem(

                    text = {
                        Text(method)
                    },

                    onClick = {

                        onMethodSelected(method)

                        expanded = false
                    }
                )
            }
        }
    }
}