package com.rengwuxian.coursecoroutines._4_flow

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.EmptyCoroutineContext

fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)
  val flow1 = flow {
    emit(1)
    delay(1000)
    emit(2)
    delay(1000)
    emit(3)
  }
  // 仅在有订阅者时保持活跃
  // 缓存最近2个值
  val sharedFlow = flow1.shareIn(scope, SharingStarted.WhileSubscribed(), 2)
  scope.launch {
    val parent = this
    launch {
      delay(4000)
      parent.cancel()
    }
    delay(1500)
    sharedFlow.collect {
      println("SharedFlow in Coroutine 1: $it")
    }
  }
  scope.launch {
    delay(5000)
    /**
     * Coroutine 2 开始收集 → 重新激活 SharedFlow
     * 立即收到缓存的值 [2, 3]
     * 同时重新启动 flow1（因为 SharedFlow 重新激活）
     *
     * SharedFlow in Coroutine 2: 2
     * SharedFlow in Coroutine 2: 3
     * SharedFlow in Coroutine 2: 1
     * SharedFlow in Coroutine 2: 2
     * SharedFlow in Coroutine 2: 3
     */
    sharedFlow.collect {
      println("SharedFlow in Coroutine 2: $it")
    }
  }
  delay(20000)
}