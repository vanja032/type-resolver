package com.vanjasretenovic.typeresolver.model

class PhpVariable(
    private val name: String,
    private val docBlock: PhpDocBlock?
) {
    fun getName(): String = name
    fun getDocBlock(): PhpDocBlock? = docBlock
}