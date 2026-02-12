package com.rengwuxian.coursecoroutines._4_flow

import com.rengwuxian.coursecoroutines.common.gitHub
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.EmptyCoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)
  val receiver = scope.produce {//返回 ReceiveChannel
    while (isActive) {
      val data = gitHub.contributors("square", "retrofit")
      //挂起函数，可能会暂停执行
      //如果通道已满，会等待直到有空间
      //如果通道已关闭，会抛出异常
      send(data)
    }
  }
  launch {
    delay(5000)
    while (isActive) {
      //挂起函数，如果没有数据会等待
      //如果通道已关闭且没有数据，会抛出 ClosedReceiveChannelException
      //每次调用只接收一个元素
      println("Contributors: ${receiver.receive()}")
    }
  }
  delay(10000)
}