package io.github.aquamarinez.craftinginterpreters.lox

import io.github.aquamarinez.craftinginterpreters.lox.Expr.Assign
import io.github.aquamarinez.craftinginterpreters.lox.Expr.Logical
import io.github.aquamarinez.craftinginterpreters.lox.Stmt.While

class Interpreter : Expr.Visitor<Any?>, Stmt.Visitor<Any?> {
    private var environment = Environment()
    fun interpret(statements: List<Stmt?>): Any? {
        var result: Any? = null
        try {
            for (statement in statements) {
                result = execute(statement)
            }
        } catch (error: RuntimeError) {
            Lox.runtimeError(error)
        }
        return result
    }

    private fun execute(stmt: Stmt?): Any? {
        return stmt?.accept(this)
    }

    private fun stringify(`object`: Any?): String {
        if (`object` == null) return "nil"

        if (`object` is Double) {
            var text = `object`.toString()
            if (text.endsWith(".0")) {
                text = text.substring(0, text.length - 2)
            }
            return text
        }

        return `object`.toString()
    }

    override fun visitBinaryExpr(expr: Expr.Binary): Any? {
        val left = evaluate(expr.left)
        val right = evaluate(expr.right)

        when (expr.operator.type) {
            TokenType.MINUS -> {
                checkNumberOperands(expr.operator, left, right);
                return left as Double - right as Double
            }

            TokenType.SLASH -> {
                checkNumberOperands(expr.operator, left, right);
                return left as Double / right as Double
            }

            TokenType.STAR -> {
                checkNumberOperands(expr.operator, left, right);
                return left as Double * right as Double
            }

            TokenType.PLUS -> {

                if (left is Double && right is Double) {
                    return left + right
                }

                if (left is String && right is String) {
                    return left as String? + right as String?
                }
                throw RuntimeError(
                    expr.operator, "Operands must be two numbers or two strings."
                )
            }

            TokenType.GREATER -> {
                checkNumberOperands(expr.operator, left, right);
                return (left as Double) > (right as Double)
            }

            TokenType.GREATER_EQUAL -> {
                checkNumberOperands(expr.operator, left, right);
                return (left as Double) >= (right as Double)
            }

            TokenType.LESS -> {
                checkNumberOperands(expr.operator, left, right);
                return (left as Double) < (right as Double)
            }

            TokenType.LESS_EQUAL -> {
                checkNumberOperands(expr.operator, left, right);
                return (left as Double) <= (right as Double)
            }

            TokenType.EQUAL_EQUAL -> {
                return isEqual(left, right)
            }

            TokenType.BANG_EQUAL -> {
                return !isEqual(left, right)
            }

            else -> {}
        }


        // Unreachable.
        return null
    }

    override fun visitLogicalExpr(expr: Logical): Any? {
        val left = evaluate(expr.left)

        if (expr.operator.type == TokenType.OR) {
            if (isTruthy(left)) return left
        } else {
            if (!isTruthy(left)) return left
        }

        return evaluate(expr.right)
    }

    override fun visitGroupingExpr(expr: Expr.Grouping): Any? {
        return evaluate(expr.expression);
    }

    override fun visitLiteralExpr(expr: Expr.Literal): Any? {
        return expr.value
    }

    override fun visitUnaryExpr(expr: Expr.Unary): Any? {
        val right = evaluate(expr.right)
        when (expr.operator.type) {
            TokenType.BANG -> return !isTruthy(right)
            TokenType.MINUS -> {
                checkNumberOperand(expr.operator, right);
                return -(right as Double)
            }

            else -> {}
        }


        // Unreachable.
        return null
    }

    override fun visitVariableExpr(expr: Expr.Variable): Any? {
        return environment[expr.name]
    }

    override fun visitAssignExpr(expr: Assign): Any? {
        val value = evaluate(expr.value)
        environment.assign(expr.name, value)
        return value
    }

    private fun isEqual(a: Any?, b: Any?): Boolean {
        if (a == null && b == null) return true
        if (a == null) return false

        return a == b
    }

    private fun checkNumberOperands(
        operator: Token?, left: Any?, right: Any?
    ) {
        if (left is Double && right is Double) return

        throw RuntimeError(operator, "Operands must be numbers.")
    }

    private fun checkNumberOperand(operator: Token?, operand: Any?) {
        if (operand is Double) return
        throw RuntimeError(operator, "Operand must be a number.")
    }

    private fun isTruthy(`object`: Any?): Boolean {
        if (`object` == null) return false
        if (`object` is Boolean) return `object`
        return true
    }

    private fun evaluate(expr: Expr?): Any? {
        return expr?.accept(this)
    }

    override fun visitExpressionStmt(stmt: Stmt.Expression): Any? {
        return evaluate(stmt.expression);
    }

    override fun visitPrintStmt(stmt: Stmt.Print): Any? {
        val value = evaluate(stmt.expression)
        println(stringify(value))
        return null
    }

    override fun visitVarStmt(stmt: Stmt.Var): Any? {
        val value: Any? = evaluate(stmt.initializer)
        environment.define(stmt.name.lexeme, value)
        return null
    }

    override fun visitBlockStmt(stmt: Stmt.Block): Any? {
        executeBlock(stmt.statements.toMutableList(), Environment(this.environment))
        return null
    }

    override fun visitIfStmt(stmt: Stmt.If): Any? {
        if (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.thenBranch)
        } else if (stmt.elseBranch != null) {
            execute(stmt.elseBranch)
        }
        return null
    }

    override fun visitWhileStmt(stmt: While): Any? {
        while (isTruthy(evaluate(stmt.condition))) {
            execute(stmt.body)
        }
        return null
    }

    fun executeBlock(
        statements: MutableList<Stmt?>, environment: Environment
    ) {
        val previous: Environment = this.environment
        try {
            this.environment = environment

            for (statement in statements) {
                execute(statement)
            }
        } catch (error: RuntimeError) {
            println("运行时错误: ${error.message}") // 看看是不是这里输出了错误
        } finally {
            this.environment = previous
        }
    }
}