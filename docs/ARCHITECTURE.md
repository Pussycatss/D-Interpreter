# Architecture

```
interpreter/
│
├── Main.java
├── SourceLocation.java
├── SourceSpan.java
├── InterpreterException.java
│
├── lexer/
│   ├── Lexer.java
│   ├── Token.java
│   ├── TokenType.java
│   ├── Keywords.java
│   └── LexerException.java
│
├── parser/
│   └── Parser.java
│
├── ast/
│   ├── AstPrinter.java
│   ├── Expression.java
│   ├── Node.java
│   ├── Statement.java
│   └── TypeIndicator.java
│
├── semantic/
│   ├── Analyzer.java
│   └── Optimizer.java
│
├── error/
│   ├── DiagnosticError.java
│   ├── ErrorReporter.java
│   └── SourceManager.java
│
├── runtime/
│   ├── Interpreter.java
│   │
│   ├── cell/
│   │   ├── Cell.java (sealed)
│   │   ├── ImmutableCell.java
│   │   ├── MutableCell.java
│   │   ├── ArrayCell.java
│   │   ├── TupleCell.java
│   │   ├── FunctionCell.java
│   │   └── CellFormatter.java
│   │
│   ├── stack/
│   │   ├── StackFrame.java
│   │   └── CallStackFrame.java
│   │
│   ├── signal/
│   │   └── Signal.java (sealed, nested records)
│   │
│   ├── error/
│   │   ├── InterpretationException.java
│   │   └── ModuleLoadException.java
│   │
│   └── module/
│       ├── ModuleLoader.java
│       └── ModulePathResolver.java
│
└── cli/
    ├── CommandLineArgs.java
    ├── Evaluable.java
    ├── LexerEval.java
    ├── ParserEval.java
    ├── OptimizerEval.java
    ├── InterpreterEval.java
    ├── CliModuleLoader.java
    └── REPL.java
```

### Detailed component description:
- **lexer** – Lexical analyzer. Includes token types and keywords registry, tokenizer and scanner. Handles lexical errors.
- **parser** – Syntax analyzer. Builds the AST from tokens, recovers from errors via synchronization.
- **semantic** – `Analyzer` performs semantic checks (declarations, scopes, control-flow context); `Optimizer` rewrites the AST before execution.
- **error** – Collects `DiagnosticError`s across the pipeline (up to 200), renders source snippets via `SourceManager`.
- **ast** – Abstract syntax tree nodes (`Expression`, `Statement`, `Node`) plus `AstPrinter` and `TypeIndicator`.
- **runtime** – Execution engine, organised into cohesive subpackages (see below). `Interpreter` is the facade: it walks the AST, drives the `StackFrame` chain, produces `Cell`s, and dispatches `Signal`s. `ModuleLoader`/`CliModuleLoader` resolve `import ... from` modules through the full lexer→parser→analyzer→optimizer pipeline.
  - **runtime.cell** – Runtime values. `Cell` is a sealed interface (`ImmutableCell`, `MutableCell`); `ArrayCell`, `TupleCell`, `FunctionCell` are the composite/closure value types stored *inside* cells. `CellFormatter` renders values for `print` (cycle-safe, so recursive structures print as `<cycle>`).
  - **runtime.stack** – Environment and traceback state. `StackFrame` is the lexical-scope chain; `CallStackFrame` is one traceback entry (function name + call-site span + source name).
  - **runtime.signal** – Non-error control flow. `Signal` is a sealed interface with nested `ReturnSignal` / `ExitSignal` records; intermediate constructs (blocks, `if`) propagate them unchanged, only `interpretCall` and the loop interpreters consume them.
  - **runtime.error** – Errors raised by *interpreted* programs. `InterpretationException` carries the span + traceback; `ModuleLoadException` wraps a loader failure and can be re-wrapped at the import site via `wrap(CallStackFrame)`.
  - **runtime.module** – Module loading and path resolution. `ModuleLoader` is the load interface; `ModulePathResolver` handles import-path absolution (relative to the importing source) and source-name capture for tracebacks.
- **cli** – Entry point (`Main` → `CommandLineArgs`, picocli). Runs files/`-c` code through the whole pipeline, or drops into `REPL` with per-stage handlers (`LexerEval`, `ParserEval`, `OptimizerEval`, `InterpreterEval`). The interpreter REPL keeps one `Interpreter` and reuses `interpretTopLevel` so declarations persist across inputs; `Analyzer.declareGlobal` seeds the global scope with previously declared names.

### Package-visibility constraints

- **`runtime.cell` is sealed-at-the-package-level.** `Cell` is a `sealed interface` whose permitted subtypes (`ImmutableCell`, `MutableCell`) *must* reside in the same package (JLS 9.1.4, non-modular project). Do not move either subtype out of `runtime.cell` without also converting `Cell` to an open interface or introducing a `module-info.java`. `ArrayCell`/`TupleCell`/`FunctionCell` are not `Cell` subtypes and are grouped here only for cohesion.
- **`runtime.signal` is sealed via nested types.** Permitted subtypes are `Signal.ReturnSignal` / `Signal.ExitSignal`; the whole hierarchy moves as one file, so the package-level constraint does not apply.
- **Cross-subpackage members must be `public`.** `Interpreter` lives in `runtime` and calls into every sibling subpackage, so the members it touches (`ArrayCell.growTo`, `StackFrame.setVariable`, `CallStackFrame.UNKNOWN_SOURCE`, `InterpretationException.getCallStack`, `ModuleLoadException.wrap`, …) are part of each subpackage's public surface. Everything else should stay package-private to preserve the boundaries the split was meant to create.