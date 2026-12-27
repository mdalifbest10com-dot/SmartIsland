package com.agupta07505.smartisland.ui

import android.view.ViewTreeObserver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.platform.LocalView
import com.agupta07505.smartisland.util.AppLogRecorder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.delay

/** Temporary diagnostic: logs how often the overlay draws and which state keeps changing. */
@Composable
internal fun FrameProbe() {
    val view = LocalView.current
    val draws = remember { AtomicInteger() }
    val writes = remember { AtomicInteger() }
    val states = remember { ConcurrentHashMap<Any, String>() }

    DisposableEffect(view) {
        val drawListener = ViewTreeObserver.OnDrawListener { draws.incrementAndGet() }
        view.viewTreeObserver.addOnDrawListener(drawListener)
        val handle = Snapshot.registerGlobalWriteObserver { state ->
            writes.incrementAndGet()
            if (states.size < 12 && !states.containsKey(state)) {
                states[state] = Throwable().stackTrace
                    .filterNot { it.className.startsWith("androidx.compose.runtime.snapshots") }
                    .filterNot { it.className.contains("FrameProbe") }
                    .take(14)
                    .joinToString(" < ") { "${it.className.substringAfterLast('.')}.${it.methodName}:${it.lineNumber}" }
            }
        }
        onDispose {
            handle.dispose()
            if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnDrawListener(drawListener)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000)
            val drawn = draws.getAndSet(0)
            val written = writes.getAndSet(0)
            if (AppLogRecorder.isRecording && drawn > 20) {
                AppLogRecorder.i("SI_PROBE", "draws=$drawn writes=$written in 5s, view=${view.width}x${view.height}")
                states.forEach { (state, stack) ->
                    AppLogRecorder.i("SI_PROBE", "${state.toString().take(120)} <- $stack")
                }
            }
            states.clear()
        }
    }
}
