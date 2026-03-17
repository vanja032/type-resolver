# PHP DocBlock Type Resolver

A lightweight static analysis tool that infers the type of a PHP variable using its `@var` DocBlock annotation.

The goal of this project is to simulate a simplified type inference mechanism similar to what IDEs like **PhpStorm** perform when analyzing PHP code.

---

## Example

### Simple type

```php
/** @var User */
$user
```

**Result:** `User`

### Union types

```php
/** @var string|int */
$id
```

**Result:** `string|int`

### Named tag

```php
/** @var Logger $log */
$log
```

**Result:** `Logger`

If the tag references another variable, it is ignored.

---

## Resolution Rules

The resolver follows these rules:

### 1. Named `@var` tags have priority

```php
@var Type $variable
```

If the variable name matches, this type is returned immediately.

### 2. Unnamed tags are used as fallback

```php
@var Type
```

If no named tag matches, the first unnamed tag is used.

### 3. Mismatched named tags are ignored

If the variable name does not match the current variable, the tag is skipped.

### 4. Final fallback

If no valid type is found, the resolver returns:

```
mixed
```

---

## Architecture

The project is intentionally small and focused.

### Core Components

- **PhpVariable** — represents a PHP variable
- **PhpDocBlock** — represents the documentation block
- **DocTag** — represents a single documentation tag
- **PhpType** — represents a resolved type
- **UnionType** — represents union types (`string|int`)
- **TypeFactory** — creates `PhpType` objects
- **TypeResolver** — contains the main type inference logic

---

## Testing

The project contains unit tests covering:

- standard types
- union types
- named and unnamed tags
- mismatched variable names
- multiple `@var` tags
- whitespace handling
- invalid or empty annotations
- custom and namespaced types

Tests demonstrate the expected behavior of the resolver.

Run tests with:

```bash
./gradlew test
```

---

## Possible Improvements

Potential future extensions:

- support for more complex PHPDoc types (generics, arrays)
- full PHPDoc parsing
- caching resolved types for large-scale analysis

---

## Author

**Vanja Sretenović**