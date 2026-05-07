package com.falchi.vhandpan

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform