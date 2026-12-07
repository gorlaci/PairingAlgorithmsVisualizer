package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.matrix

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D

class MatrixGraphMakerViewmodel(
    private val graphStorage: GraphStorage,
) : ViewModel() {

    companion object {
        private const val DEFAULT_GRAPH_NAME = "Saját Gráf"
        private const val DEFAULT_GRAPH_VERTICES = 5
    }

    val graph = mutableStateOf(
        Graph(
            name = DEFAULT_GRAPH_NAME,
            vertices = List(DEFAULT_GRAPH_VERTICES) { Vertex(('A' + it).toString()) }.toMutableSet(),
            newVertex = { id -> Vertex(id) },
            newEdge = { from, to -> Edge(from, to) },
            directed = true,
        ),
    )

    val vertices = derivedStateOf { graph.value.vertices.size }

    val adjacencyMatrix = derivedStateOf {
        val vertices = graph.value.vertices.sortedBy { it.name }
        List(vertices.size) { i ->
            List(vertices.size) { j ->
                graph.value.edges.any { it.fromVertex == vertices[i] && it.toVertex == vertices[j] }
            }
        }
    }

    val name = derivedStateOf { graph.value.name }

    val graphicalGraph = derivedStateOf {
        graph.value.toGraphicalGraph()
    }

    fun setVertices(newString: String) {
        val newValue = try {
            newString.toInt()
        } catch (_: NumberFormatException) {
            return
        }
        if (newValue < 0) {
            return
        }
        if (newValue < vertices.value) {
            val newVertices = graph.value.vertices.sortedBy { it.name }.take(newValue).toSet()

            graph.value = Graph(
                name = graph.value.name,
                vertices = newVertices,
                edges = graph.value.edges.filter { it.fromVertex in newVertices && it.toVertex in newVertices }.toSet(),
                idCoordinatesMap = graph.value.idCoordinatesMap.filterKeys { key ->
                    key in newVertices.map { it.name }
                },
                newVertex = { id -> Vertex(id) },
                newEdge = { from, to -> Edge(from, to) },
                directed = true,
            )
        } else if (newValue > vertices.value) {
            val newVertices =
                graph.value.vertices +
                    List(newValue - vertices.value) { Vertex(('A' + vertices.value + it).toString()) }

            graph.value = Graph(
                name = graph.value.name,
                vertices = newVertices,
                edges = graph.value.edges,
                idCoordinatesMap = graph.value.idCoordinatesMap,
                newVertex = { id -> Vertex(id) },
                newEdge = { from, to -> Edge(from, to) },
                directed = true,
            )
        }
    }

    fun setAdjacencyMatrix(
        rowIndex: Int,
        columnIndex: Int,
        newValue: Boolean,
    ) {
        val vertices = graph.value.vertices.sortedBy { it.name }
        if (newValue) {
            graph.value = graph.value.addEdge(vertices[rowIndex], vertices[columnIndex])
        } else {
            val edgeToRemove = graph.value.edges.find {
                it.fromVertex == vertices[rowIndex] &&
                    it.toVertex == vertices[columnIndex]
            }
            if (edgeToRemove != null) {
                graph.value = Graph(
                    name = graph.value.name,
                    vertices = graph.value.vertices,
                    edges = graph.value.edges - edgeToRemove,
                    idCoordinatesMap = graph.value.idCoordinatesMap,
                    newVertex = { id -> Vertex(id) },
                    newEdge = { from, to -> Edge(from, to) },
                    directed = true,
                )
            }
        }
    }

    fun onNameChange(newName: String) {
        graph.value = graph.value.copy(name = newName)
    }

    private fun drawInitialVisualization() {
        graph.value = graph.value
            .balanceCoordinates()
            .copy(directed = isDirected())
    }

    val graphs = graphStorage.getAllGraphs()

    fun saveGraph() {
        if (graph.value.vertices.isEmpty()) {
            return
        }

        if (graphs.value.contains(graph.value)) {
            return
        }

        graphStorage.addGraph(graph.value)

        graph.value = Graph(
            name = DEFAULT_GRAPH_NAME,
            vertices = List(DEFAULT_GRAPH_VERTICES) { Vertex(('A' + it).toString()) }.toMutableSet(),
            newVertex = { id -> Vertex(id) },
            newEdge = { from, to -> Edge(from, to) },
            directed = true,
        )
        activePhase.value = Phase.Matrix
    }

    private fun isDirected(): Boolean {
        for (i in 0..<vertices.value) {
            for (j in 0..<i) {
                if (adjacencyMatrix.value[i][j] != adjacencyMatrix.value[j][i]) {
                    return true
                }
            }
        }
        return false
    }

    enum class Phase {
        Matrix,
        Visual,
    }

    val activePhase = mutableStateOf(Phase.Matrix)

    fun changePhase(newPhase: Phase) {
        activePhase.value = newPhase
        when (newPhase) {
            Phase.Matrix -> {
                graph.value = graph.value.copy(directed = false)
            }

            Phase.Visual -> {
                drawInitialVisualization()
            }
        }
    }

    private var draggedVertex: Vertex? = null

    fun onDragStart(position: Vector2D) {
        if (activePhase.value != Phase.Visual) {
            return
        }
        val vertex = graph.value.getVertexByPosition(position) ?: return
        draggedVertex = vertex
    }

    fun onDrag(delta: Vector2D) {
        if (activePhase.value != Phase.Visual) {
            return
        }
        draggedVertex?.let { vertex ->
            val newCoordinatesMap = graph.value.idCoordinatesMap.toMutableMap()
            val originalCoordinates = newCoordinatesMap[vertex.name] ?: Vector2D(0.0, 0.0)
            newCoordinatesMap[vertex.name] = originalCoordinates + delta
            graph.value = graph.value.copy(idCoordinatesMap = newCoordinatesMap)
        }
    }

    fun onDragEnd() {
        if (activePhase.value != Phase.Visual) {
            return
        }
        draggedVertex = null
    }
}
