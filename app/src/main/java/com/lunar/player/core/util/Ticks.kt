package com.lunar.player.core.util

/**
 * Emby 时间单位换算。
 *
 * Emby 用 ticks，1 tick = 100 纳秒，所以：
 *   1 秒 = 10,000,000 ticks
 *   1 毫秒 = 10,000 ticks
 *
 * 约束（AGENT.md §5.2）：禁止手写魔法数字
 */

/** 每秒的 ticks 数 */
const val TICKS_PER_SECOND: Long = 10_000_000L

/** 每毫秒的 ticks 数 */
const val TICKS_PER_MS: Long = 10_000L

fun Long.ticksToMs(): Long = this / TICKS_PER_MS

fun Long.ticksToSeconds(): Long = this / TICKS_PER_SECOND

fun msToTicks(ms: Long): Long = ms * TICKS_PER_MS

fun secondsToTicks(seconds: Long): Long = seconds * TICKS_PER_SECOND
