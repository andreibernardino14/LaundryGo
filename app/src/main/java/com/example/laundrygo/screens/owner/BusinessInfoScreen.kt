package com.example.laundrygo.screens.owner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessInfoScreen(navController: NavController) {

    var submitMethod by remember { mutableStateOf("now") }
    var entityType by remember { mutableStateOf("sole") }
    var agreed by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = {
                        navController.navigate("owner_pending")
                    },
                    modifier = Modifier.weight(1f),
                    enabled = agreed
                ) {
                    Text("Next")
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Text("Business Information", fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            // Submit Method
            Text("Submit business information*", fontWeight = FontWeight.Medium)

            RadioRow("Submit Now", submitMethod == "now") {
                submitMethod = "now"
            }
            RadioRow("Phone Number", submitMethod == "phone") {
                submitMethod = "phone"
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Entity Information
            Text("Entity Information*", fontWeight = FontWeight.Medium)

            RadioRow("Sole proprietorship", entityType == "sole") {
                entityType = "sole"
            }
            RadioRow("Corporation / Partnership / Cooperative", entityType == "corp") {
                entityType = "corp"
            }
            RadioRow("One Person Corporation", entityType == "opc") {
                entityType = "opc"
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Business Name") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Address") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            UploadField("Primary Business Document")
            UploadField("Government ID (Front)")
            UploadField("Government ID (Back)")

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                Checkbox(
                    checked = agreed,
                    onCheckedChange = { agreed = it }
                )
                Text(
                    "I agree to the Terms and Conditions and Data Privacy Policy",
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
fun RadioRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick)
            .padding(vertical = 6.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
fun UploadField(label: String) {
    OutlinedButton(
        onClick = {},
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Upload $label")
    }
}
