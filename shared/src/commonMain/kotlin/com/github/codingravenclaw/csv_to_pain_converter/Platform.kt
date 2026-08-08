package com.github.codingravenclaw.csv_to_pain_converter

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform