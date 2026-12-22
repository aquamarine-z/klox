package io.github.aquamarinez.craftinginterpreters.lox


internal interface LoxCallable {
    fun call(interpreter: Interpreter?, arguments: MutableList<Any?>?): Any?
    fun arity(): Int
}