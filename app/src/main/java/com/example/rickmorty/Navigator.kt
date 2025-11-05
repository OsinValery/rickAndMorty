package com.example.rickmorty

import androidx.navigation.NavController

class Navigator {
    lateinit var navigator: NavController

    val mainPage =  "mainPage"
    val characterPage = "characterPage"
    val characterPagePattern = "$characterPage/{character}"

    fun init(value: NavController) {
        navigator = value
    }

    fun configurePath(pattern: String, values: Map<String, Any>): String {
        var curPattern = pattern
        for (key in values.keys) {
            curPattern = curPattern.replace("{$key}", values[key].toString(), false)
        }
        return curPattern
    }
}