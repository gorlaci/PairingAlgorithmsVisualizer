package hu.gorlaci.pairingalgorithmsvisualizer.data

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.egervary.EgervaryGraph
import hu.gorlaci.pairingalgorithmsvisualizer.model.egervary.EgervaryVertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D

class InMemoryGraphStorage : GraphStorage {
    private val graphs: MutableState<List<Graph<out Vertex, out Edge<out Vertex>>>> = mutableStateOf(listOf())

    init {
        addExampleGraphs()
    }

    override fun storeGraph(graph: Graph<out Vertex, out Edge<out Vertex>>) {
        graphs.value += graph
    }

    override fun getAllGraphs(vararg startIndexes: Int): State<List<Graph<out Vertex, out Edge<out Vertex>>>> {
        if (startIndexes.isEmpty()) {
            return graphs
        }
        return derivedStateOf {
            val start = graphs.value.slice(startIndexes.toList())

            start + (graphs.value - start.toSet())
        }
    }

    override fun storeGraphAtIndex(
        oldGraph: Graph<out Vertex, out Edge<out Vertex>>,
        graph: Graph<out Vertex, out Edge<out Vertex>>,
    ) {
        graphs.value = graphs.value.toMutableList().apply { this[this.indexOf(oldGraph)] = graph }
    }

    override fun getGraphByName(name: String): Graph<out Vertex, out Edge<out Vertex>> = graphs.value.first {
        it.name ==
            name
    }

    private fun addExampleGraphs() {
        addExampleGraph0()
        addExampleGraph1()
        addExampleGraph2()
        addExampleGraph3()
        addExampleGraph4()
        addExampleGraph5()
    }

    private fun addExampleGraph0() {
        val graph =
            Graph(
                vertices =
                    mutableSetOf(
                        Vertex(id = "A"),
                        Vertex(id = "B"),
                        Vertex(id = "C"),
                        Vertex(id = "D"),
                        Vertex(id = "E"),
                        Vertex(id = "F"),
                        Vertex(id = "G"),
                        Vertex(id = "H"),
                        Vertex(id = "I"),
                    ),
                idCoordinatesMap =
                    mutableMapOf(
                        "A" to Vector2D(-100.0, 200.0),
                        "B" to Vector2D(0.0, 200.0),
                        "C" to Vector2D(100.0, 200.0),
                        "D" to Vector2D(-200.0, 0.0),
                        "E" to Vector2D(0.0, 0.0),
                        "F" to Vector2D(200.0, 0.0),
                        "G" to Vector2D(-100.0, -200.0),
                        "H" to Vector2D(0.0, -200.0),
                        "I" to Vector2D(100.0, -200.0),
                    ),
                name = "Példa Gráf 1",
                newVertex = { id -> Vertex(id) },
                newEdge = { from, to -> Edge(from, to) },
                directed = false,
            )

        addGraph(
            graph.addEdge("E", "D")
                .addEdge("D", "A")
                .addEdge("E", "A")
                .addEdge("F", "I")
                .addEdge("E", "F")
                .addEdge("E", "I")
                .addEdge("E", "C")
                .addEdge("A", "B")
                .addEdge("I", "H")
                .addEdge("C", "F")
                .addEdge("G", "D")
                .addEdge("H", "G")
                .addEdge("B", "C")
                .addEdge("E", "G"),
        )
    }

    private fun addExampleGraph1() {
        val graph =
            Graph(
                vertices =
                    mutableSetOf(
                        Vertex(id = "A"),
                        Vertex(id = "B"),
                        Vertex(id = "C"),
                        Vertex(id = "D"),
                        Vertex(id = "E"),
                        Vertex(id = "F"),
                        Vertex(id = "G"),
                    ),
                idCoordinatesMap =
                    mutableMapOf(
                        "A" to Vector2D(-50.0, 150.0),
                        "B" to Vector2D(-100.0, 50.0),
                        "C" to Vector2D(0.0, 50.0),
                        "D" to Vector2D(-50.0, -50.0),
                        "E" to Vector2D(50.0, -50.0),
                        "F" to Vector2D(0.0, -150.0),
                        "G" to Vector2D(100.0, -150.0),
                    ),
                name = "Példa Gráf 2",
                newVertex = { id -> Vertex(id) },
                newEdge = { from, to -> Edge(from, to) },
            )

        addGraph(
            graph.addEdge("A", "B")
                .addEdge("A", "C")
                .addEdge("B", "C")
                .addEdge("C", "D")
                .addEdge("D", "E")
                .addEdge("E", "C")
                .addEdge("E", "F")
                .addEdge("F", "G")
                .addEdge("G", "E"),
        )
    }

    private fun addExampleGraph2() {
        val vertices = ('A'..'G').map {
            Vertex(id = it.toString())
        }
        val edges = mutableSetOf(
            Edge(fromVertex = vertices[0], toVertex = vertices[3]),
            Edge(fromVertex = vertices[0], toVertex = vertices[4]),
            Edge(fromVertex = vertices[0], toVertex = vertices[5]),
            Edge(fromVertex = vertices[1], toVertex = vertices[4]),
            Edge(fromVertex = vertices[1], toVertex = vertices[5]),
            Edge(fromVertex = vertices[1], toVertex = vertices[6]),
            Edge(fromVertex = vertices[2], toVertex = vertices[3]),
        )
        val graph = Graph(
            vertices = vertices.toMutableSet(),
            edges = edges,
            idCoordinatesMap =
                mutableMapOf(
                    "A" to Vector2D(-100.0, -100.0),
                    "B" to Vector2D(0.0, -100.0),
                    "C" to Vector2D(100.0, -100.0),
                    "D" to Vector2D(-150.0, 100.0),
                    "E" to Vector2D(-50.0, 100.0),
                    "F" to Vector2D(50.0, 100.0),
                    "G" to Vector2D(150.0, 100.0),
                ),
            name = "Példa Páros Gráf 1",
            newVertex = { id -> Vertex(id) },
            newEdge = { from, to -> Edge(from, to) },
        )
        addGraph(graph)
    }

    private fun addExampleGraph3() {
        val vertices = mutableSetOf<Vertex>()
        val coordinates = mutableMapOf<String, Vector2D>()
        ('A'..'I').map { it.toString() }.forEachIndexed { i, it ->
            vertices.add(Vertex(id = it))
            coordinates[it] = Vector2D(-250.0 + i * (500.0 / 8), -100.0)
        }
        (0..9).forEachIndexed { i, it ->
            vertices.add(Vertex(id = it.toString()))
            val shiftedIndex = (i + 9) % 10
            coordinates[it.toString()] = Vector2D(-300.0 + shiftedIndex * (600.0 / 9), 100.0)
        }
        val graph = Graph(
            name = "Példa Páros Gráf 2",
            vertices = vertices,
            edges = mutableSetOf(),
            idCoordinatesMap = coordinates,
            newVertex = { id -> Vertex(id) },
            newEdge = { from, to -> Edge(from, to) },
        )

        addGraph(
            graph.addEdge("A", "1")
                .addEdge("A", "7")
                .addEdge("A", "9")
                .addEdge("A", "0")
                .addEdge("B", "2")
                .addEdge("B", "5")
                .addEdge("C", "3")
                .addEdge("C", "5")
                .addEdge("C", "6")
                .addEdge("C", "8")
                .addEdge("C", "9")
                .addEdge("D", "4")
                .addEdge("D", "7")
                .addEdge("D", "8")
                .addEdge("D", "9")
                .addEdge("E", "4")
                .addEdge("E", "5")
                .addEdge("F", "6")
                .addEdge("F", "7")
                .addEdge("F", "8")
                .addEdge("F", "0")
                .addEdge("G", "2")
                .addEdge("G", "3")
                .addEdge("G", "4")
                .addEdge("H", "2")
                .addEdge("H", "3")
                .addEdge("I", "2")
                .addEdge("I", "3"),
        )
    }

    private fun addExampleGraph4() {
        val vertices = mutableSetOf(
            EgervaryVertex("A"),
            EgervaryVertex("B"),
            EgervaryVertex("C"),
            EgervaryVertex("D"),
            EgervaryVertex("P"),
            EgervaryVertex("Q"),
            EgervaryVertex("R"),
            EgervaryVertex("S"),
        )
        val idCoordinatesMap = mutableMapOf(
            "A" to Vector2D(-300.0, -200.0),
            "B" to Vector2D(-100.0, -200.0),
            "C" to Vector2D(100.0, -200.0),
            "D" to Vector2D(300.0, -200.0),
            "P" to Vector2D(-300.0, 200.0),
            "Q" to Vector2D(-100.0, 200.0),
            "R" to Vector2D(100.0, 200.0),
            "S" to Vector2D(300.0, 200.0),
        )

        val graph = EgervaryGraph(
            name = "Példa Súlyozott Gráf 1",
            vertices = vertices,
            idCoordinatesMap = idCoordinatesMap,
        )
        graph.addEdge("A", "P", weight = 8)
        graph.addEdge("A", "Q", weight = 3)
        graph.addEdge("A", "R", weight = 5)
        graph.addEdge("A", "S", weight = 4)
        graph.addEdge("B", "P", weight = 7)
        graph.addEdge("B", "Q", weight = 1)
        graph.addEdge("B", "R", weight = 6)
        graph.addEdge("B", "S", weight = 2)
        graph.addEdge("C", "P", weight = 9)
        graph.addEdge("C", "Q", weight = 3)
        graph.addEdge("C", "R", weight = 4)
        graph.addEdge("C", "S", weight = 1)
        graph.addEdge("D", "P", weight = 4)
        graph.addEdge("D", "Q", weight = 2)
        graph.addEdge("D", "R", weight = 7)
        graph.addEdge("D", "S", weight = 5)

        addGraph(graph)
    }

    private fun addExampleGraph5() {
        val vertices = mutableSetOf(
            Vertex("A"),
            Vertex("B"),
            Vertex("C"),
            Vertex("D"),
            Vertex("E"),
            Vertex("F"),
        )
        val coordinates = mutableMapOf(
            "A" to Vector2D(-100.0, 0.0),
            "B" to Vector2D(-50.0, -100.0),
            "C" to Vector2D(100.0, -100.0),
            "D" to Vector2D(-50.0, -200.0),
            "E" to Vector2D(200.0, 0.0),
            "F" to Vector2D(100.0, -200.0),
        )
        val graph = Graph(
            name = "Irányított Gráf 1",
            vertices = vertices,
            idCoordinatesMap = coordinates,
            newVertex = { id -> Vertex(id) },
            newEdge = { from, to -> Edge(from, to) },
            directed = true,
        )

        addGraph(
            graph.addEdge("A", "B")
                .addEdge("A", "C")
                .addEdge("A", "F")
                .addEdge("B", "D")
                .addEdge("C", "D")
                .addEdge("C", "F")
                .addEdge("D", "A")
                .addEdge("E", "F"),
        )
    }
}
