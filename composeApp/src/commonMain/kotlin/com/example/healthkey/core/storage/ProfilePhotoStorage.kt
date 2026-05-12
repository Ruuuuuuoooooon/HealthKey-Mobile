package com.example.healthkey.core.storage

expect suspend fun uploadProfilePhotoToStorage(uid: String, bytes: ByteArray): String
