package com.rengwuxian.coursecoroutines._4_flow

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel.Factory.CONFLATED
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.concurrent.thread
import kotlin.coroutines.EmptyCoroutineContext

fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)
  val start = System.currentTimeMillis()
  val flow1 = flow {
    for (i in 1..5) {
      emit(i)
      println("Emitted: $i - ${System.currentTimeMillis() - start}ms")
    }
  }.buffer(1)
    .flowOn(Dispatchers.IO)
    .buffer(2)
    .conflate()
    .map { it + 1 }
//    .map { it * 2 }
  scope.launch {
    flow1.mapLatest { it }.buffer(0).collect {
      delay(1000)
      println("Data: $it")
    }
  }
  delay(10000)
}
/**
 * buffer 操作符用于解耦生产者和消费者的速度，通过缓冲区来提高流的处理效率。
 * buffer 参数详解
 * 1. buffer(capacity) - 指定缓冲区大小
 * 2. buffer(0) - 无缓冲（同步模式） // 无缓冲，生产者必须等待消费者
 * 3. buffer() - 默认缓冲（通常是64）
 * buffer 的不同策略
 * 1. SUSPEND（默认）- 缓冲区满时挂起
 * .buffer(2, BufferOverflow.SUSPEND)  // 缓冲区满时挂起生产者
 * 2. DROP_OLDEST - 丢弃最老的元素
 * 3. DROP_LATEST - 丢弃最新的元素
 * buffer 与其他操作符的组合
 * 1. buffer + conflate
 *  .buffer(3)      // 先缓冲
 *  .conflate()     // 然后合并（相当于 DROP_OLDEST）
 */