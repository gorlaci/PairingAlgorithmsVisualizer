package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visualedit

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_ORANGE

class VisualGraphEditViewModel(
    private val graphStorage: GraphStorage,
    private val graphToEdit: Graph<out Vertex, out Edge<out Vertex>>,
) : ViewModel() {

    val graph = mutableStateOf(graphToEdit)

    val graphicalGraph = mutableStateOf(graphToEdit.toGraphicalGraph())

    fun saveGraph() {
        graphStorage.replaceGraph(graphToEdit, graph.value)
    }

    private var nextID = graphToEdit.vertices.maxOf { it.name }

    init {
        increaseID(nextID.length - 1)
    }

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
        graph.value = graph.value.addVertex(nextID, position)
        graphicalGraph.value = graph.value.toGraphicalGraph()

        increaseID(nextID.length - 1)
    }

    enum class DrawMode {
        ADD_VERTEX,
        REMOVE_VERTEX,
        EDGE,
    }

    val drawMode = mutableStateOf(DrawMode.ADD_VERTEX)

    fun changeDrawMode(mode: DrawMode) {
        drawMode.value = mode
        firstVertexForEdge = null
    }

    private var firstVertexForEdge: Vertex? = null

    fun onTap(position: Vector2D) {
        when (drawMode.value) {
            DrawMode.ADD_VERTEX -> {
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
                                (it.fromVertex == firstVertexForEdge && it.toVertex == clickedVertex) || (
                                    !graph.value.directed && it.fromVertex == clickedVertex &&
                                        it.toVertex == firstVertexForEdge
                                    )
                            }

                            if (clickedEdge != null) {
                                graph.value = graph.value.removeEdge(clickedEdge)
                            } else {
                                graph.value = graph.value.addEdge(firstVertexForEdge!!.name, clickedVertex.name)
                            }
                        }
                        firstVertexForEdge = null
                        graphicalGraph.value = graph.value.toGraphicalGraph()
                    }
                }
            }

            DrawMode.REMOVE_VERTEX -> {
                val clickedVertex = graph.value.getVertexByPosition(position)
                if (clickedVertex != null) {
                    graph.value = graph.value.removeVertex(clickedVertex)
                    graphicalGraph.value = graph.value.toGraphicalGraph()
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
            val originalCoordinates = graph.value.idCoordinatesMap[vertex.id[0]] ?: Vector2D(0.0, 0.0)
            val newIdCoordinatesMap = graph.value.idCoordinatesMap.toMutableMap().apply {
                this[vertex.id[0]] = originalCoordinates + delta
            }
            graph.value = graph.value.copy(
                idCoordinatesMap = newIdCoordinatesMap,
            )
            graphicalGraph.value = graph.value.toGraphicalGraph()
        }
    }

    fun onDragEnd() {
        draggedVertex = null
    }

    fun onNameChange(newName: String) {
        graph.value = graph.value.copy(name = newName)
    }
}
