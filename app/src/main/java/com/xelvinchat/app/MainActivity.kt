package com.xelvinchat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { MaterialTheme(colorScheme = lightColorScheme(primary=Color(0xFF7950BA), secondary=Color(0xFFB58A32), background=Color(0xFFF9F5FF))) { Xelvin() } }
 }
}
@Composable fun Xelvin() {
 val auth = remember { FirebaseAuth.getInstance() }
 var user by remember { mutableStateOf(auth.currentUser) }
 DisposableEffect(auth) { val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }; auth.addAuthStateListener(listener); onDispose { auth.removeAuthStateListener(listener) } }
 var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var message by remember { mutableStateOf("") }; var busy by remember { mutableStateOf(false) }
 var tab by remember { mutableStateOf("Home") }
 if (user == null) {
  Surface(Modifier.fillMaxSize()) { Column(Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp), verticalArrangement=Arrangement.Center, horizontalAlignment=Alignment.CenterHorizontally) {
   Text("XelvinChat", style=MaterialTheme.typography.headlineLarge); Text("Where stories unfold live!"); Spacer(Modifier.height(24.dp))
   OutlinedTextField(email,{email=it},label={Text("Email")},singleLine=true,modifier=Modifier.fillMaxWidth())
   OutlinedTextField(password,{password=it},label={Text("Password")},singleLine=true,visualTransformation=PasswordVisualTransformation(),modifier=Modifier.fillMaxWidth())
   Button(enabled=!busy && email.isNotBlank() && password.isNotBlank(),onClick={busy=true; auth.signInWithEmailAndPassword(email.trim(),password).addOnCompleteListener { busy=false; message=if(it.isSuccessful) "" else it.exception?.localizedMessage ?: "Login failed" }},modifier=Modifier.fillMaxWidth()){Text("Sign in")}
   OutlinedButton(enabled=!busy && email.isNotBlank() && password.length>=6,onClick={busy=true; auth.createUserWithEmailAndPassword(email.trim(),password).addOnCompleteListener { busy=false; message=if(it.isSuccessful) "" else it.exception?.localizedMessage ?: "Registration failed" }},modifier=Modifier.fillMaxWidth()){Text("Create account")}
   TextButton(enabled=!busy,onClick={busy=true; auth.signInAnonymously().addOnCompleteListener { busy=false; message=if(it.isSuccessful) "" else it.exception?.localizedMessage ?: "Guest login failed" }}){Text("Continue as guest")}
   if(busy) CircularProgressIndicator(); if(message.isNotBlank()) Text(message,color=MaterialTheme.colorScheme.error)
  } }
 } else {
  Scaffold(bottomBar={ NavigationBar(containerColor=Color.White){ listOf("Home","Party","Chat","Mine").forEach { item -> NavigationBarItem(selected=tab==item,onClick={tab=item},icon={Text(when(item){"Home"->"⌂";"Party"->"♫";"Chat"->"✉";else->"●"},color=Color(0xFFB58A32))},label={Text(item)}) } } }) { padding ->
   Column(Modifier.padding(padding).fillMaxSize().padding(20.dp)) {
    Text("XelvinChat",style=MaterialTheme.typography.headlineMedium); Spacer(Modifier.height(20.dp)); Text(tab,style=MaterialTheme.typography.titleLarge)
    if(tab=="Mine") { Text(user?.email ?: "Guest account"); Button(onClick={auth.signOut();tab="Home";message="";password=""}){Text("Sign out")} } else { Text("This section is not connected to the backend yet.") }
   }
  }
 }
}
