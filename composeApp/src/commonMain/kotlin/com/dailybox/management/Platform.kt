package com.dailybox.management

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform