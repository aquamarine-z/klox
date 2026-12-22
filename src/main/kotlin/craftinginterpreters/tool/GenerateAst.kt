package io.github.aquamarinez.craftinginterpreters.tool

import java.io.IOException
import java.io.PrintWriter
import java.util.*
import kotlin.system.exitProcess


object GenerateAst {
    @Throws(IOException::class)
    @JvmStatic
    fun main(args: Array<String>) {
        if (args.size != 1) {
            System.err.println("Usage: generate_ast <output directory>")
            exitProcess(64)
        }
        val outputDir: String = args[0]
        defineAst(
            outputDir, "Expr", mutableListOf(
                "Binary   : Expr left, Token operator, Expr right",
                "Logical  : Expr left, Token operator, Expr right",
                "Grouping : Expr expression",
                "Literal  : Any? value",
                "Unary    : Token operator, Expr right",
                "Variable : Token name",

                "Assign   : Token name, Expr value",
                "Call     : Expr callee, Token paren, List<Expr> arguments",
                "Get      : Expr `object`, Token name"

            )
        );
        defineAst(
            outputDir, "Stmt", mutableListOf(
                "Expression : Expr expression",
                "Print      : Expr expression",
                "Var : Token name, Expr? initializer",
                "Block      : List<Stmt> statements",
                "If : Expr condition, Stmt thenBranch, Stmt? elseBranch",
                "While : Expr condition, Stmt body",
                "Function : Token name, List<Token> params, List<Stmt> body",
                "Return :Token keyword, Expr? expression",
                "Class : Token name, List<Stmt.Function> methods",
            )
        );
    }

    @Throws(IOException::class)
    private fun defineAst(
        outputDir: String?, baseName: String?, types: MutableList<String?>?
    ) {

        val path = "$outputDir/$baseName.kt"
        val writer = PrintWriter(path, "UTF-8")
        writer.println("package io.github.aquamarinez.craftinginterpreters.lox")
        writer.println()
        writer.println("abstract class $baseName {")
        defineVisitor(writer, baseName!!, types!!.map { it!! } as MutableList<String>);
        for (type in types) {
            val className =
                type!!.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0].trim { it <= ' ' }
            val fields = type.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1].trim { it <= ' ' }
            defineType(writer, baseName, className, fields)
        }


        writer.println("    abstract fun <R> accept(visitor:Visitor<R>) : R;");
        writer.println("}")
        writer.close()
    }

    private fun defineType(
        writer: PrintWriter, baseName: String?, className: String?, fieldList: String
    ) {
        writer.println(
            "    class $className("
        )
        val fields = fieldList.split(", ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        for (field in fields) {
            val name: String = field.split(" ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[1]
        }
        for (field in fields) {
            writer.println("        val ${field.split(" ")[1]} : ${field.split(" ")[0]}, ")
        }
        writer.println(
            "    ) : $baseName() {"
        )

        // Store parameters in fields.
        writer.println(
            """    override fun <R> accept(visitor:Visitor<R>):R{
            |        return visitor.visit$className$baseName(this)
            |        }
            |
        """.trimMargin()
        )

        writer.println("    }")

    }

    private fun defineVisitor(
        writer: PrintWriter, baseName: String, types: MutableList<String>
    ) {
        writer.println("    interface Visitor<R> {")

        for (type in types) {
            val typeName = type.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()[0].trim { it <= ' ' }
            writer.println(
                "        fun visit" + typeName + baseName + "(" + baseName.lowercase(Locale.getDefault()) + ":" + typeName + ") : R ;"
            )
        }

        writer.println("    }")
    }
}
