package hu.gorlaci.pairingalgorithmsvisualizer.ui.components.legend

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_ORANGE
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_PINK
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_YELLOW
import hu.gorlaci.pairingalgorithmsvisualizer.ui.PINK
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalEdge
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalVertex

@Composable
fun SearchLegend(modifier: Modifier) {
    val items = listOf(
        "Aktív csúcs" to GraphicalVertex(
            highlight = listOf(LIGHT_ORANGE),
        ),
        "Vizsgált csúcs" to GraphicalVertex(
            highlight = listOf(LIGHT_YELLOW),
        ),
        "Vizsgált él" to GraphicalEdge(
            startGraphicalVertex = GraphicalVertex(Vector2D(-25.0, -0.0)),
            endGraphicalVertex = GraphicalVertex(Vector2D(25.0, -0.0)),
            highlight = LIGHT_YELLOW,
        ),
        "Faél" to GraphicalEdge(
            startGraphicalVertex = GraphicalVertex(Vector2D(-25.0, -0.0)),
            endGraphicalVertex = GraphicalVertex(Vector2D(25.0, -0.0)),
            selected = true,
        ),
        "Gyökér csúcs" to GraphicalVertex(
            highlight = listOf(Color.Black),
        ),
        "Bejárt csúcs" to GraphicalVertex(
            innerColor = LIGHT_PINK,
        ),
        "Befejezett csúcs" to GraphicalVertex(
            innerColor = PINK,
        ),
    )
    Legend(items = items, modifier = modifier)
}
