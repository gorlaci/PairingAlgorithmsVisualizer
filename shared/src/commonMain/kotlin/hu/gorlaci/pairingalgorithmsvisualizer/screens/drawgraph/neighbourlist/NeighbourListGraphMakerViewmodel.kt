package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.neighbourlist

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D

class NeighbourListGraphMakerViewmodel(
    private val graphStorage: GraphStorage,
) : ViewModel() {

    val state: MutableState<NeighbourListGraphMakerState> = mutableStateOf(NeighbourListGraphMakerState.NeighbourList())

    fun setVertices(newString: String) {
        when (val oldState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                val newVertices = newString.toIntOrNull() ?: return
                if (newVertices < 0) {
                    return
                }
                if (newVertices < oldState.vertices) {
                    state.value = oldState.copy(
                        neighbourLists = oldState.neighbourLists.take(newVertices),
                    )
                } else {
                    state.value = oldState.copy(
                        neighbourLists = oldState.neighbourLists + List(newVertices - oldState.vertices) { listOf() },
                    )
                }
            }

            is NeighbourListGraphMakerState.Visual -> {
                return
            }
        }
    }

    fun onNameChange(newName: String) {
        when (val oldState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                state.value = oldState.copy(name = newName)
            }

            is NeighbourListGraphMakerState.Visual -> {
                state.value = oldState.copy(graph = oldState.graph.copy(name = newName))
            }
        }
    }

    fun onNeighbourListChange(
        row: Int,
        index: Int,
        newValue: String,
    ) {
        when (val oldState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                val newList = oldState.neighbourLists[row].toMutableList()
                val trimmed = newValue.trim().uppercase()
                if (index == newList.size) {
                    newList.add(trimmed)
                } else {
                    newList[index] = trimmed
                }
                while (newList.isNotEmpty() && newList.last().isBlank()) {
                    newList.removeLast()
                }
                state.value = oldState.copy(
                    neighbourLists = oldState.neighbourLists.toMutableList().apply {
                        this[row] = newList
                    },
                )
            }

            is NeighbourListGraphMakerState.Visual -> return
        }
    }

    val graphs = graphStorage.getAllGraphs()

    fun saveGraph() {
        val graph = when (val currentState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> return
            is NeighbourListGraphMakerState.Visual -> currentState.graph
        }

        if (graphs.value.contains(graph)) {
            return
        }

        graphStorage.addGraph(graph)

        state.value = NeighbourListGraphMakerState.NeighbourList()
    }

    fun changePhase() {
        when (val currentState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                val visualState = currentState.toVisual()
                val graph = visualState.graph.balanceCoordinates()
                state.value = visualState.copy(
                    graph = graph.toUndirectedOrNull() ?: graph,
                )
            }

            is NeighbourListGraphMakerState.Visual -> {
                state.value = currentState.toNeighbourList()
            }
        }
    }

    fun onDragStart(position: Vector2D) {
        when (val currentState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                return
            }

            is NeighbourListGraphMakerState.Visual -> {
                val vertex = currentState.graph.getVertexByPosition(position) ?: return
                state.value = currentState.copy(draggedVertex = vertex)
            }
        }
    }

    fun onDrag(delta: Vector2D) {
        when (val currentState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                return
            }

            is NeighbourListGraphMakerState.Visual -> {
                val draggedVertex = currentState.draggedVertex ?: return
                val newCoordinatesMap = currentState.graph.idCoordinatesMap.toMutableMap()
                val originalCoordinates = newCoordinatesMap[draggedVertex.name] ?: Vector2D(0.0, 0.0)
                newCoordinatesMap[draggedVertex.name] = originalCoordinates + delta
                state.value = currentState.copy(
                    graph = currentState.graph.copy(idCoordinatesMap = newCoordinatesMap),
                )
            }
        }
    }

    fun onDragEnd() {
        when (val currentState = state.value) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                return
            }

            is NeighbourListGraphMakerState.Visual -> {
                state.value = currentState.copy(draggedVertex = null)
            }
        }
    }
}
