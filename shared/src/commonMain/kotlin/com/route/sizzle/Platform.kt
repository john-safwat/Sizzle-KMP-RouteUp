package com.route.sizzle

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
