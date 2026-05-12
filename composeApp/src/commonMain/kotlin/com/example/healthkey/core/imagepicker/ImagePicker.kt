package com.example.healthkey.core.imagepicker

import androidx.compose.runtime.Composable

@Composable
expect fun rememberImagePicker(onPicked: (ByteArray) -> Unit): () -> Unit
