package com.example.healthkey.core.storage

import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import kotlinx.coroutines.tasks.await

actual suspend fun uploadProfilePhotoToStorage(uid: String, bytes: ByteArray): String {
    val ref = Firebase.storage.reference.child("profile_photos/$uid.jpg")
    ref.putBytes(bytes).await()
    return ref.downloadUrl.await().toString()
}
