package cafelox.compiler.phase3_analyze

import cafelox.compiler.common.Node
import cafelox.compiler.phase2_parse.Location

import scala.collection.mutable
import scala.util.boundary
import scala.util.control.NonFatal

/** Lox语义分析器
  *
  * @param program
  *   AST
  */
final class Analyzer(val program: Node.Program):
  import Analyzer.*

  /** 符号表 */
  private val symbolTable: SymbolTable = SymbolTable()

  /** 作用域栈 (仅包含当前有效的局部作用域，不包含全局作用域) */
  private val scopeStack: mutable.Stack[Scope] = mutable.Stack.empty

  /** 收集语义错误 */
  private val errors = Seq.newBuilder[AnalyzerError]

  /** 当前所在的函数类型 */
  private var currentFunction: FunctionType = FunctionType.None

  /** 当前所在的类类型 */
  private var currentClass: ClassType = ClassType.None

  /** 执行语义分析，返回更新后的AST */
  def analyze(): Either[Seq[AnalyzerError], Node.Program] =
    // 清空符号表
    symbolTable.clear()
    // 清空作用域栈
    scopeStack.clear()
    // 清空上次的错误
    errors.clear()

    // 状态归位
    currentFunction = FunctionType.None
    currentClass = ClassType.None

    try
      val seq  = program.statements.seq.map(resolveStmt)
      val prog = program.copy(
        statements = program.statements.copy(seq = seq),
        symbolTable = Some(symbolTable)
      )

      // 失败路径：错误列表不为空
      val errs = errors.result()
      if errs.nonEmpty then return Left(errs)

      Right(prog)
    catch
      case NonFatal(e) =>
        val loc = e match
          case AnalyzerError(_, loc, _) => loc
          case _                        => program.loc
        errors += AnalyzerError("An error occurred during analysis.", loc, e)
        Left(errors.result())

  // ==============================
  //           遍历语句
  // ==============================

  private def resolveStmt(stmt: Node.Stmt): Node.Stmt =
    stmt match
      case blockStmt: Node.Stmt.Block           => resolveBlockStmt(blockStmt)
      case classStmt: Node.Stmt.Class           => resolveClassStmt(classStmt)
      case expressionStmt: Node.Stmt.Expression => resolveExpressionStmt(expressionStmt)
      case functionStmt: Node.Stmt.Function     => resolveFunctionStmt(functionStmt)
      case ifStmt: Node.Stmt.If                 => resolveIfStmt(ifStmt)
      case printStmt: Node.Stmt.Print           => resolvePrintStmt(printStmt)
      case putsStmt: Node.Stmt.Puts             => resolvePutsStmt(putsStmt)
      case returnStmt: Node.Stmt.Return         => resolveReturnStmt(returnStmt)
      case varStmt: Node.Stmt.Variable          => resolveVarStmt(varStmt)
      case whileStmt: Node.Stmt.While           => resolveWhileStmt(whileStmt)

  private def resolveBlockStmt(blockStmt: Node.Stmt.Block): Node.Stmt.Block                     = ???
  private def resolveClassStmt(classStmt: Node.Stmt.Class): Node.Stmt.Class                     = ???
  private def resolveExpressionStmt(expressionStmt: Node.Stmt.Expression): Node.Stmt.Expression = ???
  private def resolveFunctionStmt(functionStmt: Node.Stmt.Function): Node.Stmt.Function         = ???
  private def resolveIfStmt(ifStmt: Node.Stmt.If): Node.Stmt.If                                 = ???
  private def resolvePrintStmt(printStmt: Node.Stmt.Print): Node.Stmt.Print                     = ???
  private def resolvePutsStmt(putsStmt: Node.Stmt.Puts): Node.Stmt.Puts                         = ???
  private def resolveReturnStmt(returnStmt: Node.Stmt.Return): Node.Stmt.Return                 = ???
  private def resolveVarStmt(varStmt: Node.Stmt.Variable): Node.Stmt.Variable                   = ???
  private def resolveWhileStmt(whileStmt: Node.Stmt.While): Node.Stmt.While                     = ???

  // ==============================
  //           遍历表达式
  // ==============================

  private def resolveExpr(expr: Node.Expr): Node.Expr =
    expr match
      case assignExpr: Node.Expr.Assign               => resolveAssignExpr(assignExpr)
      case binaryExpr: Node.Expr.Binary               => resolveBinaryExpr(binaryExpr)
      case callExpr: Node.Expr.Call                   => resolveCallExpr(callExpr)
      case getExpr: Node.Expr.Get                     => resolveGetExpr(getExpr)
      case groupingExpr: Node.Expr.Grouping           => resolveGroupingExpr(groupingExpr)
      case trueLiteralExpr: Node.Expr.TrueLiteral     => resolveTrueLiteralExpr(trueLiteralExpr)
      case falseLiteralExpr: Node.Expr.FalseLiteral   => resolveFalseLiteralExpr(falseLiteralExpr)
      case nilLiteralExpr: Node.Expr.NilLiteral       => resolveNilLiteralExpr(nilLiteralExpr)
      case numberLiteralExpr: Node.Expr.NumberLiteral => resolveNumberLiteralExpr(numberLiteralExpr)
      case stringLiteralExpr: Node.Expr.StringLiteral => resolveStringLiteralExpr(stringLiteralExpr)
      case logicalExpr: Node.Expr.Logical             => resolveLogicalExpr(logicalExpr)
      case setExpr: Node.Expr.Set                     => resolveSetExpr(setExpr)
      case superExpr: Node.Expr.Super                 => resolveSuperExpr(superExpr)
      case thisExpr: Node.Expr.This                   => resolveThisExpr(thisExpr)
      case unaryExpr: Node.Expr.Unary                 => resolveUnaryExpr(unaryExpr)
      case variableExpr: Node.Expr.Variable           => resolveVariableExpr(variableExpr)

  private def resolveAssignExpr(assignExpr: Node.Expr.Assign): Node.Expr.Assign                             = ???
  private def resolveBinaryExpr(binaryExpr: Node.Expr.Binary): Node.Expr.Binary                             = ???
  private def resolveCallExpr(callExpr: Node.Expr.Call): Node.Expr.Call                                     = ???
  private def resolveGetExpr(getExpr: Node.Expr.Get): Node.Expr.Get                                         = ???
  private def resolveGroupingExpr(groupingExpr: Node.Expr.Grouping): Node.Expr.Grouping                     = ???
  private def resolveTrueLiteralExpr(trueLiteralExpr: Node.Expr.TrueLiteral): Node.Expr.TrueLiteral         = ???
  private def resolveFalseLiteralExpr(falseLiteralExpr: Node.Expr.FalseLiteral): Node.Expr.FalseLiteral     = ???
  private def resolveNilLiteralExpr(nilLiteralExpr: Node.Expr.NilLiteral): Node.Expr.NilLiteral             = ???
  private def resolveNumberLiteralExpr(numberLiteralExpr: Node.Expr.NumberLiteral): Node.Expr.NumberLiteral = ???
  private def resolveStringLiteralExpr(stringLiteralExpr: Node.Expr.StringLiteral): Node.Expr.StringLiteral = ???
  private def resolveLogicalExpr(logicalExpr: Node.Expr.Logical): Node.Expr.Logical                         = ???
  private def resolveSetExpr(setExpr: Node.Expr.Set): Node.Expr.Set                                         = ???
  private def resolveSuperExpr(superExpr: Node.Expr.Super): Node.Expr.Super                                 = ???
  private def resolveThisExpr(thisExpr: Node.Expr.This): Node.Expr.This                                     = ???
  private def resolveUnaryExpr(unaryExpr: Node.Expr.Unary): Node.Expr.Unary                                 = ???
  private def resolveVariableExpr(variableExpr: Node.Expr.Variable): Node.Expr.Variable                     = ???

  // ==============================
  //           作用域
  // ==============================

  /** 全局作用域 */
  private def globalScope: Scope = symbolTable.getGlobalScope

  /** 当前作用域 */
  private def currentScope: Scope =
    if scopeStack.isEmpty then globalScope
    else scopeStack.top

  /** 开启一个新的作用域
    *
    * 开启后，仅能通过调用[[currentScope]]来访问
    *
    * 最后必须调用[[endScope]]来关闭这个作用域，关闭后无法再次访问
    */
  private def beginScope(scopeType: Scope.Type): Unit =
    scopeStack += symbolTable.createScope(scopeType)

  /** 关闭当前作用域 */
  private def endScope(): Unit =
    if scopeStack.nonEmpty then scopeStack.pop(): Unit

  // ==============================
  //           符号
  // ==============================

  /** 在当前作用域中声明一个符号 */
  private def declare(name: String, symbolType: Symbol.Type, declaration: Location): Unit =
    currentScope.declare(name, symbolType, declaration)

  /** 在当前作用域中定义一个符号 */
  private def define(name: String): Unit =
    currentScope.define(name)

  /** 在[[scopeStack]]上的局部作用域中查找 */
  private def lookupLocal(name: String): Resolved =
    var depth = 0

    boundary:
      for scope <- scopeStack do
        scope.get(name) match
          case Some(ss) => boundary.break(Resolved.Local(scope, depth, ss.symbol))
          case None     => depth += 1
      Resolved.None

  /** 在[[globalScope]]全局作用域中查找 */
  private def lookupGlobal(name: String): Resolved =
    globalScope.get(name) match
      case Some(ss) => Resolved.Global(globalScope, ss.symbol)
      case None     => Resolved.None

  /** 查找符号 */
  private def lookup(name: String): Resolved =
    var resolved = lookupLocal(name)
    if resolved == Resolved.None then resolved = lookupGlobal(name)
    resolved

  // ==============================
  //           工具
  // ==============================

  /** 添加一个分析器错误，分析过程不会停止 */
  private def error(msg: String, loc: Location): Unit =
    errors += AnalyzerError(msg, loc)

object Analyzer:
  /** 符号解析结果 */
  enum Resolved:
    /** 未解析的符号 */
    case None

    /** 全局符号 */
    case Global(scope: Scope, symbol: Symbol)

    /** 局部符号 */
    case Local(scope: Scope, depth: Int, symbol: Symbol)

  // 内部状态

  /** 区分函数类型 */
  private enum FunctionType:
    case None, Function, Method, Initializer

  /** 区分类类型 */
  private enum ClassType:
    case None, Class, Subclass
