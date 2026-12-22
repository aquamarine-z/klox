package io.github.aquamarinez.craftinginterpreters.lox

internal class LoxFunction(private val declaration: Stmt.Function, private val closure: Environment) : LoxCallable {

    override fun call(interpreter: Interpreter?, arguments: MutableList<Any?>?): Any? {

        val environment = Environment(closure)
        if (arguments.isNullOrEmpty()) {
            return null
        }
        for (param in declaration.params.withIndex()) {
            environment.define(param.value.lexeme, arguments[param.index])
        }
        try {
            interpreter?.executeBlock(declaration.body.toMutableList(), environment)
        } catch (returnValue: Return) {
            return returnValue.value
        }

        return null

    }

    override fun arity(): Int {
        return declaration.params.size
    }

    override fun toString(): String {
        return "<fn " + declaration.name.lexeme + ">"
    }
}