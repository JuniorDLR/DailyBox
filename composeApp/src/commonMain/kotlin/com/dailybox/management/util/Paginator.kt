package com.dailybox.management.util

interface Paginator<Key, Item> {
    suspend fun loadNextItems()
    fun reset()
}
