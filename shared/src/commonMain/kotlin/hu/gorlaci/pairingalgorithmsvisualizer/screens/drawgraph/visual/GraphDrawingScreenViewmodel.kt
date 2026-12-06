package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visual

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_ORANGE

class GraphDrawingScreenViewmodel(
    private val graphStorage: GraphStorage,
) : ViewModel() {

    companion object {
        private const val DEFAULT_GRAPH_NAME = "Saját Gráf"
    }

    val graph = mutableStateOf(Graph.getEmpty(DEFAULT_GRAPH_NAME, directed = false))

    val graphicalGraph = mutableStateOf(graph.value.toGraphicalGraph())

    private var nextID = "A"

    private fun increaseID(index: Int) {
        if (index == -1) {
            nextID = "A$nextID"
        } else if (nextID[index] == 'Z') {
            nextID = nextID.substring(0, index) + "A" + nextID.substring(index + 1)
            increaseID(index - 1)
        } else {
            nextID = nextID.substring(0, index) + (nextID[index] + 1) + nextID.substring(index + 1)
        }
    }

    private fun addVertex(position: Vector2D) {
        val newVertices = graph.value.vertices + Vertex(nextID)
        val newIdCoordinatesMap = graph.value.idCoordinatesMap.toMutableMap()
        newIdCoordinatesMap[nextID] = position
        graph.value = graph.value.copy(
            vertices = newVertices,
            idCoordinatesMap = newIdCoordinatesMap,
        )
        increaseID(nextID.length - 1)
        graphicalGraph.value = graph.value.toGraphicalGraph()
    }

    val drawMode = mutableStateOf(DrawMode.VERTEX)

    fun changeDrawMode(mode: DrawMode) {
        drawMode.value = mode
        firstVertexForEdge = null
    }

    private var firstVertexForEdge: Vertex? = null

    fun onTap(position: Vector2D) {
        when (drawMode.value) {
            DrawMode.VERTEX -> {
                if (graph.value.getVertexByPosition(position) == null) {
                    addVertex(position)
                }
            }

            DrawMode.EDGE -> {
                val clickedVertex = graph.value.getVertexByPosition(position)
                if (clickedVertex != null) {
                    if (firstVertexForEdge == null) {
                        firstVertexForEdge = clickedVertex
                        graphicalGraph.value =
                            graphicalGraph.value.changeVertex(clickedVertex, innerColor = LIGHT_ORANGE)
                    } else {
                        if (firstVertexForEdge != clickedVertex) {
                            val clickedEdge = graph.value.edges.find {
                                (
                                    it.fromVertex == clickedVertex &&
                                        it.toVertex == firstVertexForEdge
                                    ) ||
                                    (
                                        it.toVertex == clickedVertex &&
                                            it.fromVertex == firstVertexForEdge
                                        )
                            }

                            if (clickedEdge != null) {
                                graph.value = graph.value.copy(
                                    edges = graph.value.edges - clickedEdge,
                                )
                            } else {
                                graph.value = graph.value.addEdge(firstVertexForEdge!!.name, clickedVertex.name)
                            }
                        }
                        firstVertexForEdge = null
                        graphicalGraph.value = graph.value.toGraphicalGraph()
                    }
                }
            }
        }
    }

    var draggedVertex: Vertex? = null

    fun onDragStart(position: Vector2D) {
        draggedVertex = graph.value.getVertexByPosition(position)
        firstVertexForEdge = null
    }

    fun onDrag(delta: Vector2D) {
        draggedVertex?.let { vertex ->
            val originalCoordinates = graph.value.idCoordinatesMap[vertex.name] ?: Vector2D(0.0, 0.0)
            val newIdCoordinatesMap = graph.value.idCoordinatesMap.toMutableMap().apply {
                this[vertex.name] = originalCoordinates + delta
            }
            graph.value = graph.value.copy(idCoordinatesMap = newIdCoordinatesMap)
            graphicalGraph.value = graph.value.toGraphicalGraph()
        }
    }

    fun onDragEnd() {
        draggedVertex = null
    }

    val graphs = graphStorage.getAllGraphs()

    fun saveGraph() {
        if (graph.value.vertices.isEmpty() || graph.value.vertices.isEmpty()) {
            return
        }

        if (graphs.value.contains(graph.value)) {
            return
        }
        graphStorage.addGraph(graph.value)
        graph.value = Graph.getEmpty(DEFAULT_GRAPH_NAME, directed = false)
        graphicalGraph.value = graph.value.toGraphicalGraph()
        nextID = "A"
    }

    val graphName = derivedStateOf { graph.value.name }

    fun onNameChange(newName: String) {
        graph.value.name = newName
    }

    enum class DrawMode {
        VERTEX,
        EDGE,
    }
}
