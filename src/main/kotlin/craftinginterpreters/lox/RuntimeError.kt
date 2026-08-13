package io.github.aquamarinez.craftinginterpreters.lox

class RuntimeError(val token: Token?, message: String?) : RuntimeException(message) 