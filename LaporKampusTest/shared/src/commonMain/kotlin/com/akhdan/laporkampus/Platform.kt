package com.akhdan.laporkampus

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform