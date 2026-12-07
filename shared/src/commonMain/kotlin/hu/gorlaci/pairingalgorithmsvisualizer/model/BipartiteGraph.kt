package hu.gorlaci.pairingalgorithmsvisualizer.model

import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D

abstract class BipartiteGraph<VertexType : Vertex, EdgeType : Edge<VertexType>>(
    name: String,
    vertices: Set<VertexType> = setOf(),
    edges: Set<EdgeType> = setOf(),
    idCoordinatesMap: Map<String, Vector2D> = mapOf(),
    newVertex: (String) -> VertexType,
    newEdge: (VertexType, VertexType) -> EdgeType,
) : Graph<VertexType, EdgeType>(
    name = name,
    vertices = vertices,
    edges = edges,
    idCoordinatesMap = idCoordinatesMap,
    newVertex = newVertex,
    newEdge = newEdge,
) {

    val class1: MutableSet<VertexType>
        get() {
            if (_class1.isEmpty()) {
                createClasses()
            }
            return _class1
        }

    val class2: MutableSet<VertexType>
        get() {
            if (_class2.isEmpty()) {
                createClasses()
            }
            return _class2
        }
    private val _class1: MutableSet<VertexType> = mutableSetOf()

    private val _class2: MutableSet<VertexType> = mutableSetOf()

    private fun createClasses() {
        val unvisited = vertices.toMutableSet()
        while (unvisited.isNotEmpty()) {
            val vertex = unvisited.first()
            unvisited.remove(vertex)
            createClassesRecursive(vertex, _class1, _class2, unvisited)
        }
    }

    private fun createClassesRecursive(
        vertex: VertexType,
        currentClass: MutableSet<VertexType>,
        otherClass: MutableSet<VertexType>,
        unvisited: MutableSet<VertexType>,
    ) {
        currentClass.add(vertex)
        for (neighbour in getNeighbours(vertex)) {
            if (neighbour in unvisited) {
                unvisited.remove(neighbour)
                createClassesRecursive(neighbour, otherClass, currentClass, unvisited)
            }
        }
    }
}
