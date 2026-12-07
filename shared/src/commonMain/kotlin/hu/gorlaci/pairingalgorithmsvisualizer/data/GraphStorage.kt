package hu.gorlaci.pairingalgorithmsvisualizer.data

import androidx.compose.runtime.State
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex

interface GraphStorage {
    fun storeGraph(graph: Graph<out Vertex, out Edge<out Vertex>>)

    fun getAllGraphs(vararg startIndexes: Int): State<List<Graph<out Vertex, out Edge<out Vertex>>>>

    private fun centerGraph(graph: Graph<out Vertex, out Edge<out Vertex>>): Graph<out Vertex, out Edge<out Vertex>> {
        val center =
            graph.vertices.map { graph.getVertexCoordinates(it) }.reduce { acc, vector -> acc + vector } /
                graph.vertices.size.toDouble()

        val newIdCoordinatesMap = graph.idCoordinatesMap.mapValues { it.value - center }

        return graph.copy(idCoordinatesMap = newIdCoordinatesMap)
    }

    fun addGraph(graph: Graph<out Vertex, out Edge<out Vertex>>) {
        storeGraph(centerGraph(graph))
    }

    fun storeGraphAtIndex(
        oldGraph: Graph<out Vertex, out Edge<out Vertex>>,
        graph: Graph<out Vertex, out Edge<out Vertex>>,
    )

    fun replaceGraph(
        oldGraph: Graph<out Vertex, out Edge<out Vertex>>,
        newGraph: Graph<out Vertex, out Edge<out Vertex>>,
    ) {
        storeGraphAtIndex(oldGraph, centerGraph(newGraph))
    }

    fun getGraphByName(name: String): Graph<out Vertex, out Edge<out Vertex>>
}
