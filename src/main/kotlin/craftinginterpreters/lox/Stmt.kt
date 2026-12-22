package io.github.aquamarinez.craftinginterpreters.lox

abstract class Stmt {
    interface Visitor<R> {
        fun visitExpressionStmt(stmt:Expression) : R ;
        fun visitPrintStmt(stmt:Print) : R ;
        fun visitVarStmt(stmt:Var) : R ;
        fun visitBlockStmt(stmt:Block) : R ;
        fun visitIfStmt(stmt:If) : R ;
        fun visitWhileStmt(stmt:While) : R ;
        fun visitFunctionStmt(stmt:Function) : R ;
        fun visitReturnStmt(stmt:Return) : R ;
        fun visitClassStmt(stmt:Class) : R ;
    }
    class Expression(
        val expression : Expr, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitExpressionStmt(this)
        }

    }
    class Print(
        val expression : Expr, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitPrintStmt(this)
        }

    }
    class Var(
        val name : Token, 
        val initializer : Expr?, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitVarStmt(this)
        }

    }
    class Block(
        val statements : List<Stmt>, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitBlockStmt(this)
        }

    }
    class If(
        val condition : Expr, 
        val thenBranch : Stmt, 
        val elseBranch : Stmt?, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitIfStmt(this)
        }

    }
    class While(
        val condition : Expr, 
        val body : Stmt, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitWhileStmt(this)
        }

    }
    class Function(
        val name : Token, 
        val params : List<Token>, 
        val body : List<Stmt>, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitFunctionStmt(this)
        }

    }
    class Return(
        val keyword : Token, 
        val expression : Expr?, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitReturnStmt(this)
        }

    }
    class Class(
        val name : Token, 
        val methods : List<Stmt.Function>, 
    ) : Stmt() {
    override fun <R> accept(visitor:Visitor<R>):R{
        return visitor.visitClassStmt(this)
        }

    }
    abstract fun <R> accept(visitor:Visitor<R>) : R;
}
