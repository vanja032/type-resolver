package com.vanjasretenovic.typeresolver.model

class DocTag(
    private val name: String,
    private val value: String
) {
    fun getValue(): String = value
    fun getName(): String = name
}