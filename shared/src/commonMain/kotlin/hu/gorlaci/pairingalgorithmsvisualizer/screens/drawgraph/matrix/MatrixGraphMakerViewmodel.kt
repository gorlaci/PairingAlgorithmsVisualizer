package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.matrix

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex

class MatrixGraphMakerViewmodel(
    private val graphStorage: GraphStorage,
) : ViewModel() {

    companion object {
        private const val DEFAULT_GRAPH_NAME = "Saját Gráf"
    }

    val vertices = mutableStateOf(3)

    val adjacencyMatrix = mutableStateOf(List(3) { List(3) { false } })

    val name = mutableStateOf(DEFAULT_GRAPH_NAME)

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
            adjacencyMatrix.value = adjacencyMatrix.value.subList(0, newValue).map { it.subList(0, newValue) }
        } else if (newValue > vertices.value) {
            adjacencyMatrix.value =
                adjacencyMatrix.value.map { it + List(newValue - vertices.value) { false } } +
                List(newValue - vertices.value) { List(newValue) { false } }
        }
        vertices.value = newValue
    }

    fun setAdjacencyMatrix(
        rowIndex: Int,
        columnIndex: Int,
        newValue: Boolean,
    ) {
        val newAdjacencyMatrix = adjacencyMatrix.value.map { it.toMutableList() }
        newAdjacencyMatrix[rowIndex][columnIndex] = newValue
        adjacencyMatrix.value = newAdjacencyMatrix
    }

    fun onNameChange(newValue: String) {
        name.value = newValue
    }

    private fun getGraph(): Graph<Vertex, Edge<Vertex>> {
        TODO()
    }

    val graphs = graphStorage.getAllGraphs()

    fun saveGraph() {
        val graph = getGraph()

        if (graph.vertices.isEmpty()) {
            return
        }

        if (graphs.value.contains(graph)) {
            return
        }

        graphStorage.addGraph(graph)

        vertices.value = 3
        adjacencyMatrix.value = List(3) { List(3) { false } }
        name.value = DEFAULT_GRAPH_NAME
    }
}
