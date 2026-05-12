package com.example.healthkey.core.imagepicker

import androidx.compose.runtime.Composable

@Composable
actual fun rememberImagePicker(onPicked: (ByteArray) -> Unit): () -> Unit = {}
