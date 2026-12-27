package com.agupta07505.smartisland.ui

import android.view.View
import android.view.ViewGroup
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

private val recomposed = ConcurrentHashMap<String, Int>()
private val starts = AtomicInteger()

/** Names every composable that runs again, with its file and line. */
@OptIn(androidx.compose.runtime.InternalComposeTracingApi::class)
private object RecomposeTracer : androidx.compose.runtime.CompositionTracer {
    override fun isTraceInProgress(): Boolean = AppLogRecorder.isRecording
    override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) {
        recomposed.merge("$info key=$key", 1, Int::plus)
        starts.incrementAndGet()
    }
    override fun traceEventEnd() = Unit
}

/** Temporary diagnostic: logs how often the overlay draws and which state keeps changing. */
@Composable
internal fun FrameProbe() {
    val view = LocalView.current
    val draws = remember { AtomicInteger() }
    val writes = remember { AtomicInteger() }
    val states = remember { ConcurrentHashMap<Any, String>() }

    val dirty = remember { ConcurrentHashMap<String, Int>() }
    val layouts = remember { AtomicInteger() }

    @OptIn(androidx.compose.runtime.InternalComposeTracingApi::class)
    DisposableEffect(Unit) {
        androidx.compose.runtime.Composer.setTracer(RecomposeTracer)
        onDispose { }
    }

    // writes made while composing never reach the global observer, but every apply reports them
    val applied = remember { ConcurrentHashMap<Any, Int>() }
    DisposableEffect(Unit) {
        val handle = Snapshot.registerApplyObserver { changed, _ ->
            if (AppLogRecorder.isRecording) changed.forEach { applied.merge(it, 1, Int::plus) }
        }
        onDispose { handle.dispose() }
    }

    DisposableEffect(view) {
        val layoutListener = ViewTreeObserver.OnGlobalLayoutListener { layouts.incrementAndGet() }
        view.viewTreeObserver.addOnGlobalLayoutListener(layoutListener)
        fun scan(node: View, depth: Int) {
            if (node.isDirty || node.isLayoutRequested || node.animation != null) {
                val key = "$depth:${node.javaClass.name} ${node.width}x${node.height}" +
                    " dirty=${node.isDirty} layout=${node.isLayoutRequested} anim=${node.animation != null}"
                dirty.merge(key, 1, Int::plus)
            }
            if (node is ViewGroup) for (i in 0 until node.childCount) scan(node.getChildAt(i), depth + 1)
        }
        val drawListener = ViewTreeObserver.OnDrawListener {
            draws.incrementAndGet()
            scan(view.rootView, 0)
        }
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
            if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnGlobalLayoutListener(layoutListener)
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
                AppLogRecorder.i("SI_PROBE", "layouts=${layouts.get()} root=${view.rootView.javaClass.name}")
                dirty.entries.sortedByDescending { it.value }.take(10).forEach {
                    AppLogRecorder.i("SI_PROBE", "view x${it.value} ${it.key}")
                }
                recomposed.entries.sortedByDescending { it.value }.take(45).forEach {
                    AppLogRecorder.i("SI_PROBE", "recomposed x${it.value} ${it.key}")
                }
                AppLogRecorder.i("SI_PROBE", "recompose starts=${starts.getAndSet(0)} names=${recomposed.size}")
                applied.entries.sortedByDescending { it.value }.take(12).forEach {
                    AppLogRecorder.i("SI_PROBE", "applied x${it.value} ${it.key.javaClass.simpleName} ${it.key.toString().take(300)}")
                }
                states.forEach { (state, stack) ->
                    AppLogRecorder.i("SI_PROBE", "${state.toString().take(120)} <- $stack")
                }
            }
            states.clear()
            applied.clear()
            recomposed.clear()
            dirty.clear()
            layouts.set(0)
        }
    }
}
