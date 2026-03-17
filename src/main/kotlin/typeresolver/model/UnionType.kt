package com.vanjasretenovic.typeresolver.model

class UnionType(
    val types: List<PhpType>
) : PhpType(types.joinToString { it.name })