package io.github.aquamarinez.craftinginterpreters.lox

class RuntimeError(val token: Token?, message: String?) : RuntimeException(message)
internal class Return(val value: Any?) : java.lang.RuntimeException(null, null, false, false)