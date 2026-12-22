package io.github.aquamarinez.craftinginterpreters.lox

abstract class Expr {
    interface Visitor<R> {
        fun visitBinaryExpr(expr:Binary) : R ;
        fun visitLogicalExpr(expr:Logical) : R ;
        fun visitGroupingExpr(expr:Grouping) : R ;
        fun visitLiteralExpr(expr:Literal) : R ;
        fun visitUnaryExpr(expr:Unary) : R ;
        fun visitVariableExpr(expr:Variable) : R ;
        fun visitAssignExpr(expr:Assign) : R ;
        fun visitCallExpr(expr:Call) : R ;
        fun visitGetExpr(expr:Get) : R ;
    }
    class Binary(
        val left : Expr, 
        val operator : Token, 
        val right : Expr, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitBinaryExpr(this)
        }

    }
    class Logical(
        val left : Expr, 
        val operator : Token, 
        val right : Expr, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitLogicalExpr(this)
        }

    }
    class Grouping(
        val expression : Expr, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitGroupingExpr(this)
        }

    }
    class Literal(
        val value : Any?, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitLiteralExpr(this)
        }

    }
    class Unary(
        val operator : Token, 
        val right : Expr, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitUnaryExpr(this)
        }

    }
    class Variable(
        val name : Token, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitVariableExpr(this)
        }

    }
    class Assign(
        val name : Token, 
        val value : Expr, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitAssignExpr(this)
        }

    }
    class Call(
        val callee : Expr, 
        val paren : Token, 
        val arguments : List<Expr>, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitCallExpr(this)
        }

    }
    class Get(
        val `object` : Expr,
        val name : Token, 
    ) : Expr() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitGetExpr(this)
        }

    }
    abstract fun <R> accept(visitor:Visitor<R>) : R;
}
