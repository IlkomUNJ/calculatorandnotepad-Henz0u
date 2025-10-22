package com.example.greetingcard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun EditContactScreen(navController: NavHostController) {
    var name by remember { mutableStateOf("Bob") }
    var address by remember { mutableStateOf("Los Angeles") }
    var phone by remember { mutableStateOf("123456789") }
    var email by remember { mutableStateOf("Bob@gmail.com") }

    Box (modifier = Modifier.fillMaxSize().background(Color(0xFFc7c6b3))){
        Column {
            Row (modifier=Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.Center){
                Text("Edit Contact")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {name = it},
                    label = { Text("Name")}
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                OutlinedTextField(
                    value = address,
                    onValueChange = {address = it},
                    label = { Text("Address")}
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = {phone = it},
                    label = { Text("Phone")}
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {email = it},
                    label = { Text("Email")}
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Button(onClick = {}) {
                    Text("Edit Contact")
                }
            }
            Button(onClick = {
                navController.popBackStack() // This goes back to the previous screen
            }) {
                Text("Go Back")
            }
        }
    }
}
