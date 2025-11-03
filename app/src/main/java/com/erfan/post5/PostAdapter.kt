package com.erfan.post5

// src/main/java/com/erfan/post5/PostAdapter.kt

import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.recyclerview.widget.RecyclerView
import com.erfan.post5.databinding.ItemPostBinding

class PostAdapter(
    private val postList: MutableList<Post>,
    private val onOptionClick: (Post, Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(private val binding: ItemPostBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.tvUsername.text = post.username
            binding.tvCaption.text = post.caption

            // Pilih sumber gambar
            post.imageUri?.let {
                binding.ivPostImage.setImageURI(it)
            } ?: post.imageDrawable?.let {
                binding.ivPostImage.setImageResource(it)
            }

            // Ganti dengan gambar profil yang sesuai jika ada
            binding.ivProfile.setImageResource(R.drawable.ic_profile_placeholder)

            binding.ivMoreOptions.setOnClickListener {
                onOptionClick(post, adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        holder.bind(postList[position])
    }

    override fun getItemCount(): Int = postList.size
}