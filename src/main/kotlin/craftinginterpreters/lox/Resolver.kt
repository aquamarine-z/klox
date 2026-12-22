package io.github.aquamarinez.craftinginterpreters.lox

import io.github.aquamarinez.craftinginterpreters.lox.Expr.Assign
import io.github.aquamarinez.craftinginterpreters.lox.Stmt.While


import java.util.*

private enum class FunctionType {
    NONE,
    FUNCTION
}
internal class Resolver(private val interpreter: Interpreter?) : Expr.Visitor<Any?>, Stmt.Visitor<Any?> {
    private var currentFunction = FunctionType.NONE
    override fun visitBlockStmt(stmt: Stmt.Block): Void? {
        beginScope()
        resolve(stmt.statements.toMutableList())
        endScope()
        return null
    }

    override fun visitIfStmt(stmt: Stmt.If): Void? {
        resolve(stmt.condition)
        resolve(stmt.thenBranch)
        if (stmt.elseBranch != null) resolve(stmt.elseBranch)
        return null
    }

    override fun visitWhileStmt(stmt: While): Void? {
        resolve(stmt.condition)
        resolve(stmt.body)
        return null
    }

    private fun beginScope() {
        scopes.push(HashMap<String?, Boolean?>())
    }

    private val scopes = Stack<MutableMap<String?, Boolean?>?>()
    fun resolve(statements: MutableList<Stmt>) {
        for (statement in statements) {
            resolve(statement)
        }
    }
    override fun visitClassStmt(stmt: Stmt.Class): Void? {
        declare(stmt.name)
        define(stmt.name)
        return null
    }
    override fun visitExpressionStmt(stmt: Stmt.Expression): Void? {
        resolve(stmt.expression)
        return null
    }

    override fun visitPrintStmt(stmt: Stmt.Print): Any? {
        resolve(stmt.expression)
        return null
    }

    override fun visitVarStmt(stmt: Stmt.Var): Void? {

        declare(stmt.name)
        if (stmt.initializer != null) {
            resolve(stmt.initializer)
        }

        define(stmt.name)
        return null
    }


    override fun visitBinaryExpr(expr: Expr.Binary): Any? {
        resolve(expr.left)
        resolve(expr.right)
        return null
    }

    override fun visitLogicalExpr(expr: Expr.Logical): Any? {
        resolve(expr.left)
        resolve(expr.right)
        return null
    }

    override fun visitGroupingExpr(expr: Expr.Grouping): Any? {
        resolve(expr.expression)
        return null
    }

    override fun visitLiteralExpr(expr: Expr.Literal): Any? {
        return null
    }

    override fun visitUnaryExpr(expr: Expr.Unary): Any? {
        resolve(expr.right)
        return null
    }

    override fun visitVariableExpr(expr: Expr.Variable): Void? {
        if (!scopes.isEmpty() &&
            scopes.peek()!![expr.name.lexeme] == false
        ) {
            Lox.error(
                expr.name,
                "Can't read local variable in its own initializer."
            )
        }

        resolveLocal(expr, expr.name)
        return null
    }

    override fun visitAssignExpr(expr: Assign): Void? {
        resolve(expr.value)
        resolveLocal(expr, expr.name)
        return null
    }

    override fun visitCallExpr(expr: Expr.Call): Void? {
        resolve(expr.callee)

        for (argument in expr.arguments) {
            resolve(argument)
        }

        return null
    }
    override fun visitFunctionStmt(stmt: Stmt.Function): Void? {
        declare(stmt.name)
        define(stmt.name)

        resolveFunction(stmt, FunctionType.FUNCTION);
        return null
    }

    override fun visitReturnStmt(stmt: Stmt.Return): Void? {

        if (stmt.expression != null) {
            resolve(stmt.expression)
        }
        if (currentFunction == FunctionType.NONE) {
            Lox.error(stmt.keyword, "Can't return from top-level code.");
        }

        return null
    }

    private fun resolveFunction(function: Stmt.Function,type: FunctionType) {
        val enclosingFunction: FunctionType = currentFunction
        currentFunction = type

        beginScope()
        for (param in function.params) {
            declare(param)
            define(param)
        }
        resolve(function.body.toMutableList())
        endScope()
        currentFunction = enclosingFunction;
    }
    override fun visitGetExpr(expr: Expr.Get): Void? {
        resolve(expr)
        return null
    }
    private fun resolveLocal(expr: Expr?, name: Token) {
        for (i in scopes.indices.reversed()) {
            if (scopes[i]!!.containsKey(name.lexeme)) {
                interpreter?.resolve(expr, scopes.size - 1 - i)
                return
            }
        }
    }


    private fun define(name: Token) {
        if (scopes.isEmpty()) return
        scopes.peek()!![name.lexeme] = true
    }

    private fun declare(name: Token) {
        if (scopes.isEmpty()) return

        val scope: MutableMap<String?, Boolean?> = scopes.peek()!!
        if (scope.containsKey(name.lexeme)) {
            Lox.error(name,
                "Already a variable with this name in this scope.");
        }
        scope[name.lexeme] = false
    }

    private fun endScope() {
        scopes.pop()
    }

    private fun resolve(stmt: Stmt) {
        stmt.accept(this)
    }

    private fun resolve(expr: Expr) {
        expr.accept(this)
    }
}