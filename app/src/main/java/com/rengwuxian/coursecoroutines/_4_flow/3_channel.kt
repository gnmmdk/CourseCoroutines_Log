package com.rengwuxian.coursecoroutines._4_flow

import com.rengwuxian.coursecoroutines.common.Contributor
import com.rengwuxian.coursecoroutines.common.gitHub
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.EmptyCoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)

  /**
   * // 1. CONFLATED - 只保留最新值
   * val conflated = Channel<Int>(CONFLATED)// 实际上等价于
   * val conflated = Channel<Int>(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
   *
   * // 2. DROP_OLDEST - 丢弃最老的值
   * val dropOldest = Channel<Int>(8, BufferOverflow.DROP_OLDEST)
   *
   * // 3. DROP_LATEST - 丢弃最新的值
   * val dropLatest = Channel<Int>(8, BufferOverflow.DROP_LATEST)
   *
   * // 4. SUSPEND - 默认行为，发送者挂起
   * val suspend = Channel<Int>(8) // BufferOverflow.SUSPEND
   */
  val channel = Channel<List<Contributor>>()
  scope.launch {
    while(isActive){
      channel.send(gitHub.contributors("square", "retrofit"))
      delay(40)
    }
  }
  scope.launch {
    while (isActive) {
      while (isActive) {
        println("Contributors00: ${channel.receive()}")//交替接收
      }
    }
  }
  scope.launch {
    while (isActive) {
      while (isActive) {
        println("Contributors11: ${channel.receive()}")//交替接收
      }
    }
  }
  val receiver = scope.produce {
    while (isActive) {
      val data = gitHub.contributors("square", "retrofit")
      send(data)
    }
  }
  launch {
    delay(5000)
    while (isActive) {
      println("Contributors: ${receiver.receive()}")
    }
  }
  delay(10000)
}