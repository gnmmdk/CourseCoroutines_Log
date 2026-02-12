package com.rengwuxian.coursecoroutines._4_flow

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flattenConcat
import kotlinx.coroutines.flow.flattenMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.EmptyCoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
fun main() = runBlocking<Unit> {
  val scope = CoroutineScope(EmptyCoroutineContext)
  val flow1 = flow {
    delay(500)
    emit(1)
    delay(500)
    emit(2)
    delay(500)
    emit(3)
  }
  val flow2 = flow {
    delay(250)
    emit(4)
    delay(500)
    emit(5)
    delay(500)
    emit(6)
  }
  val mergedFlow = merge(flow1, flow2)
  val flowList = listOf(flow1, flow2)
  val mergedFlowFromList = flowList.merge()
  val flowFlow = flowOf(flow1, flow2) // flatten
  //flattenConcat：顺序连接
  // 会顺序执行每个内部 Flow，等待前一个完成后再开始下一个：
  val concattedFlowFlow = flowFlow.flattenConcat() // concatenate 1 2 3 4 5 6
  //会并发执行所有内部 Flow，按照实际发出时间合并结果
  val mergedFlowFlow = flowFlow.flattenMerge()//4 1 5 2 6 3
  val concattedMappedFlow = flow1.flatMapConcat { from -> (1..from).asFlow().map { "$from - $it" } }
  val mergedMappedFlow = flow1.flatMapMerge { from -> (1..from).asFlow().map { "$from - $it" } }
  val latestMappedFlow = flow1.flatMapLatest { from -> (1..from).asFlow().map { "$from - $it" } }
  val combinedFlow = flow1.combine(flow2) { a, b -> "$a - $b" }
  val combinedFlow2 = combine(flow1, flow2, flow1) { a, b, c -> "$a - $b - $c" }
  val combineTransform = flow1.combineTransform(flow2) { a, b -> emit("$a - $b") }
  val zippedFlow = flow1.zip(flow2) { a, b -> "$a - $b" }
  scope.launch {
//    mergedFlow.collect { println(it) }
//    mergedFlowFromList.collect { println(it) }
//    flowFlow.collect { println(it) }
//    concattedFlowFlow.collect { println(it) }
//    mergedFlowFlow.collect { println(it) }
//    concattedMappedFlow.collect { println(it) }
//    mergedMappedFlow.collect { println(it) }
//    latestMappedFlow.collect { println(it) }
//    combinedFlow.collect { println(it) }
//    combinedFlow2.collect { println(it) }
//    combineTransform.collect { println(it) }
    zippedFlow.collect { println(it) }
  }
  delay(10000)
}
/**
 * 1. MERGE：简单流合并
 * merge 将多个 Flow 的所有元素按时间顺序合并成一个 Flow，不进行任何转换。
 * 2. ZIP：一对一配对
 * zip 等待所有 Flow 都有新值时才发出组合结果，严格按顺序配对。
 * COMBINE：最新值组合
 * combine 在任何一个 Flow 发出新值时，使用所有 Flow 的最新值进行组合。
 */