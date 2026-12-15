package hu.gorlaci.pairingalgorithmsvisualizer

import androidx.compose.ui.window.ComposeViewport
import hu.gorlaci.pairingalgorithmsvisualizer.data.InMemoryGraphStorage

fun main() {
    val graphStorage = InMemoryGraphStorage()

    ComposeViewport {
        App(
            graphStorage = graphStorage,
        )
    }
}
