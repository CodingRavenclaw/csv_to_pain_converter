package com.github.codingravenclaw.csv_to_pain_converter

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return sayHello(platform.name)
    }
}