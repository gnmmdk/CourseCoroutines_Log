package com.rengwuxian.coursecoroutines._4_flow

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.EmptyCoroutineContext

fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)
  val flow1 = flowOf(1, 2, 3, 4, 5)
  scope.launch {
    //跳过前 n 个元素
    flow1.drop(2).collect { println("1: $it") }
    //跳过元素直到条件为 false，然后发射"剩余所有元素" 3 4 5
    flow1.dropWhile { it != 3 }.collect { println("2: $it") }
    // 取前 n 个元素
    flow1.take(2).collect { println("3: $it") }
    //发射元素直到条件为 false，然后停止: 1 2
    flow1.takeWhile { it != 3 }.collect { println("4: $it") }
  }
  delay(10000)
}