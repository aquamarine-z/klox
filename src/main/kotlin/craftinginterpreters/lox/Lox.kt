package io.github.aquamarinez.craftinginterpreters.lox

import java.io.File
import kotlin.system.exitProcess
import java.util.Scanner as StreamScanner

class Lox {
    val interpreter: Interpreter = Interpreter()
    fun main(args: Array<String>) {
        if (args.size > 1) {
            println("Usage: klox [script]")
            exitProcess(64)
        } else if (args.size == 1) {
            runFile(args[0])
        } else {
            runPrompt()
        }
    }

    private fun runFile(path: String) {
        if (!File(path).exists()) {
            println("Script not exists")
            exitProcess(64)
        }
        val content = File(path).readText()
        run(content)
        if (hadError) exitProcess(65)
        if (hadRuntimeError) exitProcess(70);

    }

    private fun runPrompt() {
        val scanner = StreamScanner(System.`in`)
        while (true) {
            print(">>")
            val line = scanner.nextLine() ?: break
            val result = run(line)
            if (result != null) println(result.toString())
            hadError = false
        }
    }

    private fun run(source: String): Any? {
        val scanner = Scanner(source)
        val tokens = scanner.scanTokens()
        val parser = Parser(tokens)
        val statements = parser.parse()


        // Stop if there was a syntax error.

        if (hadError) return null
        val resolver = Resolver(interpreter)
        resolver.resolve(statements.map { it!! }.toMutableList())
        if (hadError) return null
        return interpreter.interpret(statements)

    }


    companion object {
        var hadError = false
        var hadRuntimeError: Boolean = false
        private fun report(
            line: Int, where: String?, message: String?
        ) {
            System.err.println(
                "[line $line] Error$where: $message"
            )
            hadError = true
        }

        fun error(token: Token, message: String?) {
            if (token.type == TokenType.EOF) {
                report(token.line, " at end", message)
            } else {
                report(token.line, " at '" + token.lexeme + "'", message)
            }
        }

        fun error(line: Int, message: String?) {
            report(line, "", message)
        }

        fun runtimeError(error: RuntimeError) {
            System.err.println(
                error.message + "\n[line " + error.token!!.line + "]"
            )
            hadRuntimeError = true
        }
    }


}