package com.vanjasretenovic.typeresolver.model

class TypeResolver(
    private val typeFactory: TypeFactory
) {
    private companion object {
        val WHITESPACE_REGEX = Regex("\\s+")
    }

    fun inferTypeFromDoc(variable: PhpVariable): PhpType {
        val docBlock = variable.getDocBlock() ?: return mixed()
        val tags = docBlock.getTagsByName("var")
        if (tags.isEmpty()) return mixed()

        var unnamedType: String? = null

        for (tag in tags) {
            val parsedTag = parseDocTag(tag.getValue()) ?: continue

            if (parsedTag.variableName == variable.getName()) return buildVariableType(parsedTag.variableType)
            if (parsedTag.variableName == null && unnamedType == null) unnamedType = parsedTag.variableType
        }

        return unnamedType?.let { buildVariableType(it) } ?: mixed()
    }

    private fun parseDocTag(tag: String): ParsedDocTag? {
        val trimmedTag = tag.trim()
        if (trimmedTag.isBlank()) return null
        val parts = trimmedTag.split(WHITESPACE_REGEX)

        val variableName = parts.last()

        return if (variableName.startsWith("$")) {
            val variableType = parts.dropLast(1).joinToString(" ").trim()
            if(variableType.isBlank()) null
            else ParsedDocTag(variableType, variableName)
        }
        else ParsedDocTag(trimmedTag, null)
    }

    private fun buildVariableType(typeName: String): PhpType {
        val parts = typeName
            .split("|")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        if (parts.isEmpty()) return mixed()

        return when (parts.size) {
            1 -> typeFactory.createType(parts[0])
            else -> typeFactory.createUnionType(parts.map { typeFactory.createType(it) })
        }
    }

    private fun mixed(): PhpType = typeFactory.createType("mixed")
}

data class ParsedDocTag(
    val variableType: String,
    val variableName: String?
)