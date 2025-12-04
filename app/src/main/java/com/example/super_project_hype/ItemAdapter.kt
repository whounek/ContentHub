package com.example.super_project_hype

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class ItemAdapter(
    private var items: List<ContentItem>,
    private val onItemClick: (ContentItem) -> Unit,
    private val onFavoriteClick: (ContentItem) -> Unit,
    private val onDeleteClick: ((ContentItem) -> Unit)? = null, // Новая опция
    private val currentUserId: Long,
    private val dbHelper: DatabaseHelper,
    private val showDeleteButton: Boolean = false // Флаг для показа кнопки удаления
) : RecyclerView.Adapter<ItemAdapter.ContentViewHolder>() {

    inner class ContentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.contentTitle)
        val description: TextView = view.findViewById(R.id.contentDescription)
        val author: TextView = view.findViewById(R.id.contentAuthor)
        val views: TextView = view.findViewById(R.id.contentViews)
        val category: TextView = view.findViewById(R.id.contentCategory)
        val favoriteBtn: ImageButton = view.findViewById(R.id.favoriteBtn)
        val deleteBtn: ImageButton? = view.findViewById(R.id.deleteBtn) // Новая кнопка
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_content, parent, false)
        return ContentViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContentViewHolder, position: Int) {
        val item = items[position]

        holder.title.text = item.title
        holder.description.text = item.description
        holder.author.text = "Автор: ${item.author}"
        holder.views.text = "Просмотров: ${item.viewsCount}"
        holder.category.text = item.categoryName

        // Проверяем, в избранном ли контент
        val isFavorite = dbHelper.isContentInFavorites(currentUserId, item.id)
        updateFavoriteButton(holder.favoriteBtn, isFavorite)

        // Показываем кнопку удаления только если:
        // 1. Флаг showDeleteButton = true
        // 2. Пользователь является создателем поста
        val showDelete = showDeleteButton && item.userCreatorId == currentUserId
        holder.deleteBtn?.visibility = if (showDelete) View.VISIBLE else View.GONE

        // Клик по элементу
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        // Кнопка избранного
        holder.favoriteBtn.setOnClickListener {
            onFavoriteClick(item)
            val newIsFavorite = dbHelper.isContentInFavorites(currentUserId, item.id)
            updateFavoriteButton(holder.favoriteBtn, newIsFavorite)
        }

        // Кнопка удаления
        holder.deleteBtn?.setOnClickListener {
            onDeleteClick?.invoke(item)
        }
    }

    private fun updateFavoriteButton(button: ImageButton, isFavorite: Boolean) {
        val context = button.context
        if (isFavorite) {
            button.setImageResource(android.R.drawable.btn_star_big_on)
            button.setColorFilter(ContextCompat.getColor(context, android.R.color.holo_orange_dark))
        } else {
            button.setImageResource(android.R.drawable.btn_star_big_off)
            val colorRes = if (context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                android.R.color.darker_gray
            } else {
                android.R.color.darker_gray
            }
            button.setColorFilter(ContextCompat.getColor(context, colorRes))
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateItems(newItems: List<ContentItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}