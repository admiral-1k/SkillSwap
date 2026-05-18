package com.example.skillswap.utils

object Validation {
    fun isEmail(value: String) = value.contains("@") && value.contains(".")
    fun isStrongPassword(value: String) = value.length >= 6
    fun required(value: String) = value.trim().isNotEmpty()
}
