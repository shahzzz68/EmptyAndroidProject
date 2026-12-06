package com.example.emptyandroidproject

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

// Debug builds log a debug token ("DebugAppCheckProvider") to register in the Firebase console.
fun installAppCheck() {
  Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
}
