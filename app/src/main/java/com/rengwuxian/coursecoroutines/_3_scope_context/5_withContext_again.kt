package com.rengwuxian.coursecoroutines._3_scope_context

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.coroutines.EmptyCoroutineContext

fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)
  // 位置1：launch 块内的 coroutineContext
  println("1. runBlocking context: $coroutineContext")
  scope.launch {
    // 位置2：withContext 块内的 coroutineContext
    println("2. launch context: $coroutineContext")
    withContext(coroutineContext) {
      // 位置3：withContext 块内的 coroutineContext
      //
      //3. withContext context: [kotlinx.coroutines.UndispatchedMarker@2507f94b, UndispatchedCoroutine{Active}@606d6df0, Dispatchers.Default]
      //UndispatchedMarker :1 性能优化标记：表示这个协程块可以在当前线程直接执行，无需调度; 2当 withContext 的新上下文与当前上下文相同时，避免不必要的线程切换
      //withContext(coroutineContext) 或者withContext(Dispatchers.Default)都会有UndispatchedMarker
      println("3. withContext context: $coroutineContext")
    }
    coroutineScope {
      // 位置4：coroutineScope 块内的 coroutineContext
      println("4. coroutineScope context: $coroutineContext")
    }
  }
  delay(10000)
}