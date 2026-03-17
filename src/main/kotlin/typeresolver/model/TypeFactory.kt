package com.vanjasretenovic.typeresolver.model

class TypeFactory {
    fun createType(typeName: String): PhpType = PhpType(typeName)
    fun createUnionType(types: List<PhpType>): UnionType = UnionType(types)
}