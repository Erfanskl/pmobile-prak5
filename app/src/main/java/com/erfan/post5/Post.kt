package com.erfan.post5

// src/main/java/com/erfan/post5/Post.kt

import android.net.Uri

data class Post(
    var id: Int,
    var username: String,
    var caption: String,
    var imageUri: Uri? = null, // Gunakan Uri untuk gambar dari galeri
    var imageDrawable: Int? = null // Atau Int untuk gambar dari drawable (contoh)
)