package com.example.greetingcard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

data class User(
    val contactName: String,
    val contactAddress: String
)
@Composable
fun ContactList(navController: NavHostController) {

    val contactList = remember {
        mutableStateListOf(
            User("Bob", "Los Angeles"),
            User("Sam", "Jakarta"),
            User("Budi", "Bekasi")
        )
    }
    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFc7c6b3))) {
        Column () {
            Row(modifier=Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Dashboard")
            }
            Row(modifier = Modifier.weight(1f)) {
//                LazyColumn {
//                    items() { user ->
//                        ContactRow(user = user)
//                   }
//                }
                Column {
                    Row {
                        Text("Name ")
                        Text("\tAddress")
                    }
                    Row {
                        Text("Bob ")
                        Text("\tLos Angeles")
                    }
                    Row {
                        Text("Sam ")
                        Text("\tJakarta")
                    }
                    Row {
                        Text("Budi ")
                        Text("\tBekasi")
                    }
                }
            }
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),horizontalArrangement = Arrangement.End) {
                FloatingActionButton(onClick = {navController.navigate("Add Contact")}) {
                    Text("Add")
                }
            }
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),horizontalArrangement = Arrangement.End) {
                FloatingActionButton(onClick = {navController.navigate("Edit Contact")}) {
                    Text("Edit")
                }
            }
        }
    }
}

