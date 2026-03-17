import com.vanjasretenovic.typeresolver.model.DocTag
import com.vanjasretenovic.typeresolver.model.PhpDocBlock
import com.vanjasretenovic.typeresolver.model.PhpVariable
import com.vanjasretenovic.typeresolver.model.TypeFactory
import com.vanjasretenovic.typeresolver.model.TypeResolver
import com.vanjasretenovic.typeresolver.model.UnionType

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

class PhpDocTypeResolverTest {

    private val typeFactory = TypeFactory()
    private val resolver = TypeResolver(typeFactory)

    @Test
    fun `should infer standard type from unnamed var tag`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(DocTag("var", "User"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("User", type.name)
    }

    @Test
    fun `should infer union type from unnamed var tag`() {
        val variable = PhpVariable(
            "\$id",
            PhpDocBlock(
                listOf(DocTag("var", "string|int"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertInstanceOf(UnionType::class.java, type)
        type as UnionType
        assertEquals(2, type.types.size)
        assertEquals("string", type.types[0].name)
        assertEquals("int", type.types[1].name)
    }

    @Test
    fun `should infer type from named var tag when variable matches`() {
        val variable = PhpVariable(
            "\$log",
            PhpDocBlock(
                listOf(DocTag("var", "Logger \$log"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("Logger", type.name)
    }

    @Test
    fun `should return mixed when named tag does not match variable`() {
        val variable = PhpVariable(
            "\$guest",
            PhpDocBlock(
                listOf(DocTag("var", "Admin \$adm"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("mixed", type.name)
    }

    @Test
    fun `should infer type from matching named tag among multiple tags`() {
        val variable = PhpVariable(
            "\$name",
            PhpDocBlock(
                listOf(
                    DocTag("var", "int \$id"),
                    DocTag("var", "string \$name")
                )
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("string", type.name)
    }

    @Test
    fun `should return mixed when variable has no doc block`() {
        val variable = PhpVariable("\$user", null)

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("mixed", type.name)
    }

    @Test
    fun `should return mixed when doc block has no var tags`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(
                    DocTag("param", "User \$user"),
                    DocTag("return", "User")
                )
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("mixed", type.name)
    }

    @Test
    fun `should prefer named tag over unnamed tag`() {
        val variable = PhpVariable(
            "\$name",
            PhpDocBlock(
                listOf(
                    DocTag("var", "int"),
                    DocTag("var", "string \$name")
                )
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("string", type.name)
    }

    @Test
    fun `should use first unnamed tag when no named tag matches`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(
                    DocTag("var", "User"),
                    DocTag("var", "Admin")
                )
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("User", type.name)
    }

    @Test
    fun `should ignore named tag for different variable and use unnamed fallback`() {
        val variable = PhpVariable(
            "\$guest",
            PhpDocBlock(
                listOf(
                    DocTag("var", "User"),
                    DocTag("var", "Admin \$adm")
                )
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("User", type.name)
    }

    @Test
    fun `should handle extra whitespace in var tag`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(DocTag("var", "   User    \$user   "))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("User", type.name)
    }

    @Test
    fun `should handle extra whitespace in union type`() {
        val variable = PhpVariable(
            "\$id",
            PhpDocBlock(
                listOf(DocTag("var", " string | int "))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertInstanceOf(UnionType::class.java, type)
        type as UnionType
        assertEquals(2, type.types.size)
        assertEquals("string", type.types[0].name)
        assertEquals("int", type.types[1].name)
    }

    @Test
    fun `should return mixed for empty var tag`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(DocTag("var", "   "))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("mixed", type.name)
    }

    @Test
    fun `should return mixed for invalid union definition`() {
        val variable = PhpVariable(
            "\$id",
            PhpDocBlock(
                listOf(DocTag("var", " | "))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("mixed", type.name)
    }

    @Test
    fun `should support custom class names`() {
        val variable = PhpVariable(
            "\$service",
            PhpDocBlock(
                listOf(DocTag("var", "MyCustomService"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("MyCustomService", type.name)
    }

    @Test
    fun `should support namespaced class names`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(DocTag("var", "App\\Model\\User"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("App\\Model\\User", type.name)
    }

    @Test
    fun `should infer union type from named var tag`() {
        val variable = PhpVariable(
            "\$id",
            PhpDocBlock(
                listOf(DocTag("var", "string|int \$id"))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertInstanceOf(UnionType::class.java, type)
        type as UnionType
        assertEquals(2, type.types.size)
        assertEquals("string", type.types[0].name)
        assertEquals("int", type.types[1].name)
    }

    @Test
    fun `should handle extra whitespace in named union type`() {
        val variable = PhpVariable(
            "\$id",
            PhpDocBlock(
                listOf(DocTag("var", "  string | int   \$id  "))
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertInstanceOf(UnionType::class.java, type)
        type as UnionType
        assertEquals(2, type.types.size)
        assertEquals("string", type.types[0].name)
        assertEquals("int", type.types[1].name)
    }

    @Test
    fun `should return mixed when only mismatched named tags exist`() {
        val variable = PhpVariable(
            "\$user",
            PhpDocBlock(
                listOf(
                    DocTag("var", "Admin \$admin"),
                    DocTag("var", "Logger \$log")
                )
            )
        )

        val type = resolver.inferTypeFromDoc(variable)

        assertEquals("mixed", type.name)
    }
}