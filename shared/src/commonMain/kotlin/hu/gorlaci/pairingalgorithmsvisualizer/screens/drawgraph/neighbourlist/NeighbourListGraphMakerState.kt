package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.neighbourlist

import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D

sealed interface NeighbourListGraphMakerState {
    data class NeighbourList(
        val name: String = "Saját Gráf",
        val neighbourLists: List<List<String>> = List(5) { listOf() },
        val idCoordinatesMap: Map<String, Vector2D> = mapOf(),
    ) : NeighbourListGraphMakerState {

        val vertices: Int
            get() = neighbourLists.size

        fun toVisual(): Visual {
            val vertices = List(vertices) { Vertex(('A' + it).toString()) }
            val edges = mutableSetOf<Edge<Vertex>>()

            for (fromVertexIndex in vertices.indices) {
                for (toVertexName in neighbourLists[fromVertexIndex]) {
                    val toVertex = vertices.find { it.name == toVertexName } ?: continue
                    edges.add(Edge(vertices[fromVertexIndex], toVertex))
                }
            }

            return Visual(
                graph = Graph(
                    name = name,
                    vertices = vertices.toSet(),
                    edges = edges,
                    idCoordinatesMap = idCoordinatesMap,
                    newEdge = { from, to -> Edge(from, to) },
                    newVertex = { id -> Vertex(id) },
                    directed = true,
                ),
            )
        }
    }

    data class Visual(
        val graph: Graph<Vertex, Edge<Vertex>>,
        val draggedVertex: Vertex? = null,
    ) : NeighbourListGraphMakerState {
        fun toNeighbourList(): NeighbourList = NeighbourList(
            name = graph.name,
            neighbourLists = graph.vertices.sortedBy { it.name }.map { vertex ->
                graph.edges.filter { it.fromVertex == vertex }.map { it.toVertex.name }
            },
            idCoordinatesMap = graph.idCoordinatesMap,
        )
    }
}
