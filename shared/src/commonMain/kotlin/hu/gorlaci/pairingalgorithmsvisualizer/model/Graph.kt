package hu.gorlaci.pairingalgorithmsvisualizer.model

import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D
import hu.gorlaci.pairingalgorithmsvisualizer.model.quiz.StepType
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalEdge
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalGraph
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalVertex
import kotlin.math.sqrt
import kotlin.random.Random

open class Graph<VertexType : Vertex, EdgeType : Edge<VertexType>>(
    var name: String = "",
    open val vertices: Set<VertexType> = setOf(),
    open val edges: Set<EdgeType> = setOf(),
    open val idCoordinatesMap: Map<String, Vector2D> = mapOf(),
    private val newVertex: (String) -> VertexType,
    private val newEdge: (VertexType, VertexType) -> EdgeType,
    val directed: Boolean = false,
) {
    val isBipartite: Boolean
        get() {
            if (vertices.size < 3) {
                return true
            }
            val unvisited = vertices.toMutableSet()
            val queue = ArrayDeque<Vertex>()
            val colorMap = mutableMapOf<Vertex, Boolean>()
            while (unvisited.isNotEmpty()) {
                val start = unvisited.first()
                queue.add(start)
                colorMap[start] = true
                while (queue.isNotEmpty()) {
                    val current = queue.removeFirst()
                    unvisited.remove(current)
                    val currentColor = colorMap[current] ?: continue
                    val neighbours =
                        edges.filter { it.fromVertex == current && it.toVertex in unvisited }
                            .map { it.toVertex } +
                            edges.filter { it.toVertex == current && it.fromVertex in unvisited }
                                .map { it.fromVertex }
                    for (neighbour in neighbours) {
                        if (neighbour in colorMap) {
                            if (colorMap[neighbour] == currentColor) {
                                return false
                            }
                        } else {
                            colorMap[neighbour] = !currentColor
                            queue.add(neighbour)
                        }
                    }
                }
            }
            return true
        }

    fun getVertexCoordinates(vertex: Vertex) =
        vertex.id.map { idCoordinatesMap[it] ?: Vector2D(0.0, 0.0) }.reduce { d, acc -> d + acc } / vertex.id.size

    open fun toGraphicalGraph(stepType: StepType = StepType.Nothing()): GraphicalGraph {
        val graphicalVertices = vertices.map { vertex ->
            val coordinates = getVertexCoordinates(vertex)
            GraphicalVertex(
                name = vertex.name,
                position = coordinates,
            )
        }

        val graphicalEdges = edges.map { edge ->
            val fromVertex = graphicalVertices.first { it.name == edge.fromVertex.name }
            val toVertex = graphicalVertices.first { it.name == edge.toVertex.name }
            GraphicalEdge(
                startGraphicalVertex = fromVertex,
                endGraphicalVertex = toVertex,
            )
        }
        return GraphicalGraph(
            graphicalVertices = graphicalVertices,
            graphicalEdges = graphicalEdges,
        )
    }

    fun getVertexByPosition(position: Vector2D): VertexType? = vertices.lastOrNull { vertex ->
        val coordinates = getVertexCoordinates(vertex)
        position.distanceTo(coordinates) <= 20.0
    }

    fun addEdge(
        fromId: String,
        toId: String,
    ): Graph<VertexType, EdgeType> {
        val fromVertex = vertices.find { it.name == fromId } ?: return this
        val toVertex = vertices.find { it.name == toId } ?: return this
        return addEdge(fromVertex, toVertex)
    }

    fun addEdge(
        fromVertex: VertexType,
        toVertex: VertexType,
    ): Graph<VertexType, EdgeType> = copy(
        edges = edges + newEdge(fromVertex, toVertex),
    )

    fun addVertex(
        id: String,
        coordinates: Vector2D,
    ): Graph<VertexType, EdgeType> {
        val vertex = newVertex(id)
        return copy(
            vertices = vertices + vertex,
            idCoordinatesMap = idCoordinatesMap + (id to coordinates),
        )
    }

    fun removeVertex(vertex: Vertex): Graph<VertexType, EdgeType> = copy(
        vertices = vertices.filterNot { it == vertex }.toSet(),
        edges = edges.filterNot { it.fromVertex == vertex || it.toVertex == vertex }.toSet(),
        idCoordinatesMap = idCoordinatesMap.toMutableMap().apply {
            remove(vertex.name)
        },
    )

    fun removeEdge(edge: Edge<out Vertex>): Graph<VertexType, EdgeType> = copy(
        edges = edges.filterNot { it == edge }.toSet(),
    )

    open fun getNeighbours(vertex: Vertex): Set<VertexType> {
        val neighbours = mutableSetOf<VertexType>()
        for (edge in edges) {
            val otherEnd = edge.otherEnd(vertex)
            if (otherEnd != null) {
                neighbours.add(otherEnd)
            }
        }
        return neighbours
    }

    companion object {
        fun getEmpty(
            name: String = "",
            directed: Boolean,
        ): Graph<Vertex, Edge<Vertex>> = Graph(
            name = name,
            newVertex = { id -> Vertex(id) },
            newEdge = { from, to -> Edge(from, to) },
            directed = directed,
        )
    }

    open fun copy(
        name: String = this.name,
        vertices: Set<VertexType> = this.vertices,
        edges: Set<EdgeType> = this.edges,
        idCoordinatesMap: Map<String, Vector2D> = this.idCoordinatesMap,
        newVertex: (String) -> VertexType = this.newVertex,
        newEdge: (VertexType, VertexType) -> EdgeType = this.newEdge,
        directed: Boolean = this.directed,
    ): Graph<VertexType, EdgeType> = Graph(
        name = name,
        vertices = vertices,
        edges = edges,
        idCoordinatesMap = idCoordinatesMap,
        newVertex = newVertex,
        newEdge = newEdge,
        directed = directed,
    )

    fun balanceCoordinates(
        frameWidth: Double = 700.0,
        frameHeight: Double = 500.0,
        iterations: Int = 100,
    ): Graph<VertexType, EdgeType> {
        // Fruchterman-Reingold algorithm

        var temperature = frameWidth / 10
        val cool = { t: Double -> t * 0.95 }

        val area = frameWidth * frameHeight
        val pos = vertices.associateWith {
            idCoordinatesMap[it.name] ?: Vector2D(
                x = (Random.nextDouble() - 0.5) * frameWidth,
                y = (Random.nextDouble() - 0.5) * frameHeight,
            )
        }.toMutableMap()
        val k = sqrt(area / vertices.size)
        val fa = { x: Double -> x * x / k }
        val fr = { x: Double -> k * k / x }

        repeat(iterations) {
            val disp = vertices.associateWith { Vector2D(0.0, 0.0) }.toMutableMap()
            for (v in vertices) {
                for (u in vertices) {
                    if (v != u) {
                        val delta = pos[v]!! - pos[u]!!
                        disp[v] = disp[v]!! + delta / delta.length() * fr(delta.length())
                    }
                }
            }

            for (edge in edges) {
                val v = edge.fromVertex
                val u = edge.toVertex
                val delta = pos[v]!! - pos[u]!!
                disp[v] = disp[v]!! - delta / delta.length() * fa(delta.length())
                disp[u] = disp[u]!! + delta / delta.length() * fa(delta.length())
            }

            for (v in vertices) {
                pos[v] = pos[v]!! + disp[v]!! / disp[v]!!.length() * minOf(disp[v]!!.length(), temperature)
                pos[v] = pos[v]!!.limit(
                    minX = -frameWidth / 2,
                    maxX = frameWidth / 2,
                    minY = -frameHeight / 2,
                    maxY = frameHeight / 2,
                )
            }
            temperature = cool(temperature)
        }
        // Fruchterman-Reingold end

        return copy(idCoordinatesMap = pos.mapKeys { it.key.name })
    }

    fun toUndirectedOrNull(): Graph<VertexType, EdgeType>? {
        if (!directed) {
            return this
        }
        if (edges.any { edge ->
                edges.none { mirrored ->
                    mirrored.fromVertex == edge.toVertex &&
                        mirrored.toVertex == edge.fromVertex
                }
            }
        ) {
            return null
        }
        return this.copy(
            edges = edges.filter { edge -> edge.fromVertex.name <= edge.toVertex.name }.toSet(),
            directed = false,
        )
    }
}
