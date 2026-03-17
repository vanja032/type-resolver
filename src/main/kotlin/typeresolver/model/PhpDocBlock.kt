package com.vanjasretenovic.typeresolver.model

class PhpDocBlock(
    private val tags: List<DocTag>
) {
    fun getTagsByName(name: String): List<DocTag> {
        return tags.filter { it.getName() == name }
    }
}