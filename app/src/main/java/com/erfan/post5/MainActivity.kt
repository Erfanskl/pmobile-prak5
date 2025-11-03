package com.erfan.post5

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

import androidx.recyclerview.widget.LinearLayoutManager
import com.erfan.post5.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PostAdapter
    private val postList = mutableListOf<Post>()
    private var selectedImageUri: Uri? = null

    // Launcher untuk memilih gambar dari galeri
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            data?.data?.let { uri ->
                selectedImageUri = uri
                // Menampilkan pratinjau gambar di dialog
                val dialogView = (lastDialog?.findViewById<ImageView>(R.id.iv_preview_image))
                dialogView?.setImageURI(uri)
                dialogView?.visibility = android.view.View.VISIBLE
            }
        }
    }

    private var lastDialog: AlertDialog? = null // Untuk referensi ke dialog yang sedang aktif

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadInitialData()

        binding.fabAddPost.setOnClickListener {
            showAddEditDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = PostAdapter(postList) { post, position ->
            showPostOptions(post, position)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun loadInitialData() {
        // Contoh data awal
        postList.add(Post(1, "paijo", "Pemandangan pantai ", imageDrawable = R.drawable.pantai))
        postList.add(Post(2, "erf_04", "WENAK ", imageDrawable = R.drawable.makanan))
        postList.add(Post(3, "creeper", "Tanaman kaktus ", imageDrawable = R.drawable.kaktus))
        adapter.notifyDataSetChanged()
    }

    private fun showAddEditDialog(post: Post? = null, position: Int = -1) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_edit_post, null)
        val usernameEditText = dialogView.findViewById<EditText>(R.id.et_username)
        val captionEditText = dialogView.findViewById<EditText>(R.id.et_caption)
        val addImageButton = dialogView.findViewById<Button>(R.id.btn_add_image)
        val previewImageView = dialogView.findViewById<ImageView>(R.id.iv_preview_image)

        selectedImageUri = null // Reset gambar setiap kali dialog dibuka

        val dialogTitle = if (post == null) "Tambah Post Baru" else "Edit Post"

        // Jika mode edit, isi data yang ada
        if (post != null) {
            usernameEditText.setText(post.username)
            captionEditText.setText(post.caption)
            // Tampilkan gambar yang ada
            post.imageUri?.let {
                previewImageView.setImageURI(it)
                previewImageView.visibility = android.view.View.VISIBLE
                selectedImageUri = it // Simpan URI yang ada
            } ?: post.imageDrawable?.let {
                previewImageView.setImageResource(it)
                previewImageView.visibility = android.view.View.VISIBLE
            }
        }

        addImageButton.setOnClickListener {
            openGallery()
        }

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(dialogTitle)
            .setView(dialogView)
            .setPositiveButton("Simpan", null) // Set null agar dialog tidak langsung tertutup
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val username = usernameEditText.text.toString().trim()
                val caption = captionEditText.text.toString().trim()

                if (username.isEmpty() || caption.isEmpty()) {
                    Toast.makeText(this, "Username dan caption tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (post == null && selectedImageUri == null) {
                    Toast.makeText(this, "Silakan pilih gambar", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                if (position == -1) { // Mode Tambah
                    val newId = (postList.maxOfOrNull { it.id } ?: 0) + 1
                    val newPost = Post(newId, username, caption, imageUri = selectedImageUri)
                    postList.add(0, newPost) // Tambah di awal daftar
                    adapter.notifyItemInserted(0)
                    binding.recyclerView.scrollToPosition(0)
                } else { // Mode Edit
                    val updatedPost = postList[position]
                    updatedPost.username = username
                    updatedPost.caption = caption
                    selectedImageUri?.let { updatedPost.imageUri = it } // Update gambar jika ada yang baru
                    adapter.notifyItemChanged(position)
                }
                dialog.dismiss()
            }
        }

        lastDialog = dialog
        dialog.show()
    }

    private fun showPostOptions(post: Post, position: Int) {
        val options = arrayOf("Edit", "Hapus")
        MaterialAlertDialogBuilder(this)
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> { // Edit
                        showAddEditDialog(post, position)
                    }
                    1 -> { // Hapus
                        showDeleteConfirmation(post, position)
                    }
                }
            }
            .show()
    }

    private fun showDeleteConfirmation(post: Post, position: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Post")
            .setMessage("Apakah Anda yakin ingin menghapus post dari ${post.username}?")
            .setPositiveButton("Hapus") { _, _ ->
                val deletedPost = postList.removeAt(position)
                adapter.notifyItemRemoved(position)

                Snackbar.make(binding.root, "Post dari ${deletedPost.username} dihapus", Snackbar.LENGTH_LONG)
                    .setAction("UNDO") {
                        postList.add(position, deletedPost)
                        adapter.notifyItemInserted(position)
                    }.show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }
}

