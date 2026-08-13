# klox

基于 Kotlin 实现的 [Crafting Interpreters](https://craftinginterpreters.com/) (Lox 语言) 树遍历解释器。

## 项目简介

本项目参考《Crafting Interpreters》一书，使用 Kotlin 语言实现了 Lox 编程语言的解释器 `klox`。目前包含了词法分析器 (Scanner)、语法分析器 (Parser)、抽象语法树 (AST) 以及解释器 (Interpreter) 的核心实现。

## 功能特性

- **词法分析 (Scanner)**：将源码输入解析为 Token 序列。
- **语法分析 (Parser)**：使用递归下降算法解析表达式与语句，构建抽象语法树。
- **表达式与语句**：支持算术与逻辑运算、变量声明与赋值、`print` 打印语句、块级作用域 (`{ ... }`)、条件控制 (`if`) 和循环 (`while`)。
- **作用域与环境 (Environment)**：支持词法作用域链及变量查找/赋值。
- **AST 脚本生成**：包含 `GenerateAst` 工具脚本，用于快速生成 AST 节点定义。

## 快速开始

### 环境要求

- JDK 20 或更高版本
- Gradle

### 构建项目

```bash
./gradlew build
```

## 项目结构

```
klox/
├── src/main/kotlin/craftinginterpreters/
│   ├── lox/                  # Lox 解释器核心实现
│   └── tool/                 # 辅助工具 (GenerateAst)
├── klox/
│   └── main.klox             # 示例测试脚本
├── build.gradle.kts          # Gradle 构建配置
└── README.md
```
