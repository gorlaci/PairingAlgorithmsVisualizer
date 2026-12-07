package hu.gorlaci.pairingalgorithmsvisualizer.model.bfs

import androidx.compose.ui.graphics.Color
import hu.gorlaci.pairingalgorithmsvisualizer.model.AlgorithmRunningGraph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.quiz.BreadthFirstSearchStepType
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.quiz.NeighbourStatus
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D
import hu.gorlaci.pairingalgorithmsvisualizer.model.quiz.StepType
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_ORANGE
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_PINK
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_YELLOW
import hu.gorlaci.pairingalgorithmsvisualizer.ui.PINK
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalEdge
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalGraph
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.GraphicalVertex
import hu.gorlaci.pairingalgorithmsvisualizer.ui.model.HighlightType
import hu.gorlaci.pairingalgorithmsvisualizer.util.withArticle
import hu.gorlaci.pairingalgorithmsvisualizer.util.withCapitalArticle

class BreadthFirstSearchGraph(
    override val vertices: MutableSet<BreadthFirstSearchVertex> = mutableSetOf(),
    name: String = "",
    override val idCoordinatesMap: MutableMap<String, Vector2D> = mutableMapOf(),
    directed: Boolean,
) : Graph<BreadthFirstSearchVertex, Edge<BreadthFirstSearchVertex>>(
    name = name,
    vertices = vertices,
    edges = mutableSetOf(),
    idCoordinatesMap = idCoordinatesMap,
    newVertex = { id -> BreadthFirstSearchVertex(id) },
    newEdge = { from, to -> Edge(from, to) },
    directed = directed,
),
    AlgorithmRunningGraph {

    private constructor(
        vertices: MutableSet<BreadthFirstSearchVertex> = mutableSetOf(),
        name: String = "",
        idCoordinatesMap: MutableMap<String, Vector2D> = mutableMapOf(),
        directed: Boolean,
        activeVertex: BreadthFirstSearchVertex? = null,
        activeNeighbour: BreadthFirstSearchVertex? = null,
        startingVertex: BreadthFirstSearchVertex? = null,
        queue: MutableList<BreadthFirstSearchVertex> = mutableListOf(),
        processedVertices: MutableList<BreadthFirstSearchVertex> = mutableListOf(),
        visitedNeighbours: MutableList<BreadthFirstSearchVertex> = mutableListOf(),
    ) : this(
        vertices = vertices,
        name = name,
        idCoordinatesMap = idCoordinatesMap,
        directed = directed,
    ) {
        this.activeVertex = activeVertex
        this.activeNeighbour = activeNeighbour
        this.startingVertex = startingVertex
        this.queue.addAll(queue)
        this.processedVertices.addAll(processedVertices)
        this.visitedNeighbours.addAll(visitedNeighbours)
    }

    override val edges: MutableSet<Edge<BreadthFirstSearchVertex>>
        get() {
            val set = mutableSetOf<Edge<BreadthFirstSearchVertex>>()
            vertices.forEach { vertex ->
                vertex.neighbours.forEach { neighbour ->
                    if (vertex.name < neighbour.name) {
                        set.add(Edge(vertex, neighbour))
                    }
                }
            }
            return set
        }

    val queue = mutableListOf<BreadthFirstSearchVertex>()
    var activeVertex: BreadthFirstSearchVertex? = null
    var activeNeighbour: BreadthFirstSearchVertex? = null
    val processedVertices: MutableList<BreadthFirstSearchVertex> = mutableListOf()
    val visitedNeighbours: MutableList<BreadthFirstSearchVertex> = mutableListOf()

    fun copy(): BreadthFirstSearchGraph {
        val newVertices = vertices.map { vertex ->
            BreadthFirstSearchVertex(
                id = vertex.id,
                distance = vertex.distance,
            )
        }.toMutableSet()

        val newActiveVertex = newVertices.find { it.id == activeVertex?.id }
        val newActiveNeighbour = newVertices.find { it.id == activeNeighbour?.id }
        val newStartingVertex = newVertices.find { it.id == startingVertex?.id }

        val newQueue = queue.map { vertex ->
            newVertices.first { it.id == vertex.id }
        }.toMutableList()
        val newProcessedVertices = processedVertices.map { vertex ->
            newVertices.first { it.id == vertex.id }
        }.toMutableList()
        val newVisitedNeighbours = visitedNeighbours.map { vertex ->
            newVertices.first { it.id == vertex.id }
        }.toMutableList()

        newVertices.forEach { newVertex ->
            val originalVertex = vertices.first { it.id == newVertex.id }
            originalVertex.neighbours.forEach { neighbour ->
                val newNeighbour = newVertices.first { it.id == neighbour.id }
                newVertex.neighbours.add(newNeighbour)
            }
            newVertex.parent = newVertices.find { it.id == originalVertex.parent?.id }
        }

        return BreadthFirstSearchGraph(
            vertices = newVertices,
            name = name,
            idCoordinatesMap = idCoordinatesMap.toMutableMap(),
            directed = directed,
            queue = newQueue,
            activeVertex = newActiveVertex,
            activeNeighbour = newActiveNeighbour,
            processedVertices = newProcessedVertices,
            visitedNeighbours = newVisitedNeighbours,
            startingVertex = newStartingVertex,
        )
    }

    val steps = mutableListOf<Triple<BreadthFirstSearchGraph, StepType, BreadthFirstSearchGraph>>()

    private fun saveStep(stepType: StepType = StepType.Nothing()) {
        steps.add(
            Triple(
                copy(),
                stepType,
                getTree(),
            ),
        )
    }

    private fun saveStep(description: String) {
        saveStep(StepType.Nothing(description))
    }

    fun getTree(): BreadthFirstSearchGraph {
        val newProcessedVertices = processedVertices.map { vertex ->
            BreadthFirstSearchVertex(
                id = vertex.id,
                distance = vertex.distance,
            )
        }
        val newQueue = queue.map { vertex ->
            BreadthFirstSearchVertex(
                id = vertex.id,
                distance = vertex.distance,
            )
        }
        val newActiveVertex = activeVertex?.let { vertex ->
            BreadthFirstSearchVertex(
                id = vertex.id,
                distance = vertex.distance,
            )
        }
        val treeVertices = (newProcessedVertices + newQueue).toMutableSet()
        newActiveVertex?.let { treeVertices.add(it) }
        treeVertices.forEach { newVertex ->
            val originalVertex = vertices.first { it.id == newVertex.id }
            originalVertex.parent?.let { parent ->
                val newParent = treeVertices.first { it.id == parent.id }
                newVertex.parent = newParent

                newParent.neighbours.add(newVertex)
                if (!directed) {
                    newVertex.neighbours.add(newParent)
                }
            }
        }
        return BreadthFirstSearchGraph(
            vertices = treeVertices,
            directed = directed,
        )
    }

    private val treeGrid = mutableListOf<MutableList<BreadthFirstSearchVertex>>()

    private fun addToTreeGrid(vertex: BreadthFirstSearchVertex) {
        val rowIndex = vertex.row
        while (treeGrid.size <= rowIndex) {
            treeGrid.add(mutableListOf())
        }
        treeGrid[rowIndex].add(vertex)
    }

    private fun calculateTreeCoordinates(
        screenWidth: Double = 400.0,
        screenHeight: Double = 500.0,
    ): MutableMap<String, Vector2D> {
        if (treeGrid.last().isEmpty()) {
            treeGrid.removeLast()
        }

        val rows = treeGrid.size
        val cols = treeGrid.maxOfOrNull { it.size } ?: return mutableMapOf()

        val rowDiff = minOf(screenHeight / (rows - 1), 100.0)
        val colDiff = minOf(screenWidth / (cols - 1), 100.0)

        val coordinates = mutableMapOf<String, Vector2D>()

        var y = (rowDiff * (rows - 1)) / 2

        treeGrid.forEach { row ->
            var x = -(colDiff * (cols - 1)) / 2
            row.forEach { vertex ->
                coordinates[vertex.name] = Vector2D(x, y)
                x += colDiff
            }
            y -= rowDiff
        }
        return coordinates
    }

    private fun saveTreeCoordinates(
        screenWidth: Double = 400.0,
        screenHeight: Double = 500.0,
    ) {
        val coordinates = calculateTreeCoordinates(screenWidth, screenHeight)
        for (tree in steps.map { it.third }) {
            if (tree.idCoordinatesMap.isEmpty()) {
                tree.idCoordinatesMap.putAll(coordinates)
            }
        }
    }

    private var startingVertex: BreadthFirstSearchVertex? = null

    override fun runAlgorithm() {
        runListAlgorithm(null)
    }

    fun runListAlgorithm(startingVertex: BreadthFirstSearchVertex? = null) {
        this.startingVertex = startingVertex

        saveStep()

        if (startingVertex != null) {
            startingVertex.distance = 0
            startingVertex.row = 0
            queue.add(startingVertex)
            addToTreeGrid(startingVertex)
            saveStep("Induljunk el ${withArticle(startingVertex.name)} csúcsból")
        }

        while (processedVertices.size < vertices.size) {
            if (queue.isEmpty()) {
                activeVertex =
                    vertices.filter { it !in processedVertices }.minByOrNull { it.name }!!
                activeVertex?.let {
                    it.row = 0
                    addToTreeGrid(it)
                }
                saveStep(
                    BreadthFirstSearchStepType.Nothing(
                        description =
                            "A vizsgálandó csúcsok listája üres, járjuk be a komponenst ${withArticle(
                                activeVertex?.name ?: "",
                            )} csúcsból",
                    ),
                )
            } else {
                activeVertex = queue.removeFirst()
                val description = "A listában a következő csúcs: ${activeVertex?.name}, ez válik aktívvá"
                if (queue.isNotEmpty()) {
                    saveStep(
                        BreadthFirstSearchStepType.SelectedVertex(
                            description = description,
                            vertex = activeVertex!!,
                        ),
                    )
                } else {
                    saveStep(description)
                }
            }
            activeVertex?.let { vertex ->
                vertex.neighbours.sortedBy { it.name }.forEach { neighbour ->
                    activeNeighbour = neighbour
                    saveStep(
                        BreadthFirstSearchStepType.SelectedNeighbour(
                            description =
                                "Vizsgáljuk meg ${withArticle(vertex.name)} csúcs ${neighbour.name} szomszédját",
                            vertex = vertex,
                            neighbour = neighbour,
                        ),
                    )
                    if (neighbour !in processedVertices && neighbour !in queue) {
                        neighbour.row = vertex.row + 1
                        queue.add(neighbour)
                        addToTreeGrid(neighbour)
                        saveStep(
                            BreadthFirstSearchStepType.NeighbourEvaluated(
                                description =
                                    "${withCapitalArticle(
                                        neighbour.name,
                                    )} csúcsot még nem vizsgáltuk, hozzáadjuk a vizsgálandó csúcsokhoz",
                                vertex = vertex,
                                neighbour = neighbour,
                                neighbourStatus = NeighbourStatus.ADDED,
                            ),
                        )
                        neighbour.distance = vertex.distance?.plus(1)
                        neighbour.parent = vertex
                        saveStep(
                            BreadthFirstSearchStepType.FillTable(
                                description = "Kitöltjük a táblázatot ${withArticle(neighbour.name)} csúcs adataival",
                                vertex = vertex,
                                neighbour = neighbour,
                            ),
                        )
                    } else {
                        saveStep(
                            BreadthFirstSearchStepType.NeighbourEvaluated(
                                description =
                                    "${withCapitalArticle(
                                        neighbour.name,
                                    )} csúcsot már vizsgáltuk, vagy szerepel a listában, kihagyjuk",
                                vertex = vertex,
                                neighbour = neighbour,
                                neighbourStatus = NeighbourStatus.SKIPPED,
                            ),
                        )
                    }
                    visitedNeighbours.add(neighbour)
                }
                activeNeighbour = null
                saveStep("Megvizsgáltuk a csúcs összes szomszédját")

                processedVertices.add(vertex)

                val activeVertexBefore = activeVertex
                activeVertex = null
                visitedNeighbours.clear()

                saveStep("Befejezzük ${withArticle(activeVertexBefore?.name ?: "")} vizsgálatát")
            }
        }

        saveStep("Feldolgoztuk az összes csúcsot, a bejárás véget ért")
        saveStep()
        saveTreeCoordinates()
    }

    fun runMatrixAlgorithm(startingVertex: BreadthFirstSearchVertex? = null) {
        this.startingVertex = startingVertex

        saveStep()

        if (startingVertex != null) {
            startingVertex.distance = 0
            startingVertex.row = 0
            queue.add(startingVertex)
            addToTreeGrid(startingVertex)
            saveStep("Induljunk el ${withArticle(startingVertex.name)} csúcsból")
        }

        while (processedVertices.size < vertices.size) {
            if (queue.isEmpty()) {
                activeVertex =
                    vertices.filter { it !in processedVertices }.minByOrNull { it.name }!!
                activeVertex?.let {
                    it.row = 0
                    addToTreeGrid(it)
                }
                saveStep(
                    BreadthFirstSearchStepType.Nothing(
                        description =
                            "A vizsgálandó csúcsok listája üres, járjuk be a komponenst ${withArticle(
                                activeVertex?.name ?: "",
                            )} csúcsból",
                    ),
                )
            } else {
                activeVertex = queue.removeFirst()
                val description = "A listában a következő csúcs: ${activeVertex?.name}, ez válik aktívvá"
                if (queue.isNotEmpty()) {
                    saveStep(
                        BreadthFirstSearchStepType.SelectedVertex(
                            description = description,
                            vertex = activeVertex!!,
                        ),
                    )
                } else {
                    saveStep(description)
                }
            }
            activeVertex?.let { vertex ->
                saveStep("Olvassuk végig ${withArticle(vertex.name)} csúcs sorát")
                vertices.forEach { potentialNeighbour ->
                    activeNeighbour = potentialNeighbour

                    if (potentialNeighbour !in vertex.neighbours) {
                        saveStep(
                            BreadthFirstSearchStepType.CheckNeighbour(
                                description = "${withCapitalArticle(
                                    potentialNeighbour.name,
                                )} csúcs nem szomszédja ${withArticle(vertex.name)} csúcsnak",
                                vertex = vertex,
                                neighbour = potentialNeighbour,
                                connected = false,
                            ),
                        )
                    } else {
                        saveStep(
                            BreadthFirstSearchStepType.CheckNeighbour(
                                description =
                                    "Vizsgáljuk meg ${withArticle(
                                        vertex.name,
                                    )} csúcs ${potentialNeighbour.name} szomszédját",
                                vertex = vertex,
                                neighbour = potentialNeighbour,
                                connected = true,
                            ),
                        )
                        if (potentialNeighbour !in processedVertices && potentialNeighbour !in queue) {
                            potentialNeighbour.row = vertex.row + 1
                            queue.add(potentialNeighbour)
                            addToTreeGrid(potentialNeighbour)
                            saveStep(
                                BreadthFirstSearchStepType.NeighbourEvaluated(
                                    description =
                                        "${withCapitalArticle(
                                            potentialNeighbour.name,
                                        )} csúcsot még nem vizsgáltuk, hozzáadjuk a vizsgálandó csúcsokhoz",
                                    vertex = vertex,
                                    neighbour = potentialNeighbour,
                                    neighbourStatus = NeighbourStatus.ADDED,
                                ),
                            )
                            potentialNeighbour.distance = vertex.distance?.plus(1)
                            potentialNeighbour.parent = vertex
                            saveStep(
                                BreadthFirstSearchStepType.FillTable(
                                    description = "Kitöltjük a táblázatot ${withArticle(
                                        potentialNeighbour.name,
                                    )} csúcs adataival",
                                    vertex = vertex,
                                    neighbour = potentialNeighbour,
                                ),
                            )
                        } else {
                            saveStep(
                                BreadthFirstSearchStepType.NeighbourEvaluated(
                                    description =
                                        "${withCapitalArticle(
                                            potentialNeighbour.name,
                                        )} csúcsot már vizsgáltuk, vagy szerepel a listában, kihagyjuk",
                                    vertex = vertex,
                                    neighbour = potentialNeighbour,
                                    neighbourStatus = NeighbourStatus.SKIPPED,
                                ),
                            )
                        }
                    }

                    visitedNeighbours.add(potentialNeighbour)
                }
                activeNeighbour = null
                saveStep("Végigolvastuk a sort")

                processedVertices.add(vertex)

                val activeVertexBefore = activeVertex
                activeVertex = null
                visitedNeighbours.clear()

                saveStep("Befejezzük ${withArticle(activeVertexBefore?.name ?: "")} vizsgálatát")
            }
        }

        saveStep("Feldolgoztuk az összes csúcsot, a bejárás véget ért")
        saveStep()
        saveTreeCoordinates()
    }

    override fun toGraphicalGraph(stepType: StepType): GraphicalGraph {
        val graphicalVertices = vertices.map { vertex ->
            val coordinates = getVertexCoordinates(vertex)
            GraphicalVertex(
                position = coordinates,
                name = vertex.name,
                highlight =
                    if ((
                            vertex in processedVertices || vertex in queue || vertex == activeVertex ||
                                vertex == startingVertex
                            ) && vertex.parent == null
                    ) {
                        listOf(Color.Black)
                    } else {
                        emptyList()
                    } + when (vertex) {
                        activeVertex -> listOf(LIGHT_ORANGE)
                        activeNeighbour -> listOf(LIGHT_YELLOW)
                        else -> emptyList()
                    },
                highlightType = HighlightType.CIRCLE,
                innerColor = when (vertex) {
                    in processedVertices -> PINK
                    in queue, activeVertex, startingVertex -> LIGHT_PINK
                    else -> Color.White
                },
            )
        }
        val graphicalEdges = mutableListOf<GraphicalEdge>()

        vertices.forEach { vertex ->
            vertex.neighbours.forEach { neighbour ->
                if (directed || vertex.name < neighbour.name) {
                    graphicalEdges.add(
                        GraphicalEdge(
                            startGraphicalVertex = graphicalVertices.first {
                                it.name == vertex.name
                            },
                            endGraphicalVertex = graphicalVertices.first {
                                it.name == neighbour.name
                            },
                            selected = neighbour.parent == vertex || (!directed && vertex.parent == neighbour),
                            highlight = if (
                                (vertex == activeVertex && neighbour == activeNeighbour) ||
                                (!directed && vertex == activeNeighbour && neighbour == activeVertex)
                            ) {
                                LIGHT_YELLOW
                            } else {
                                Color.Transparent
                            },
                        ),
                    )
                }
            }
        }

        return GraphicalGraph(
            graphicalVertices = graphicalVertices,
            graphicalEdges = graphicalEdges,
            stepType = stepType,
        )
    }

    override fun resetAlgorithm() {
        queue.clear()
        activeVertex = null
        processedVertices.clear()
        steps.clear()
        treeGrid.clear()
        startingVertex = null
        activeNeighbour = null

        vertices.forEach { vertex ->
            vertex.distance = null
            vertex.row = -1
            vertex.parent = null
        }
    }
}

fun Graph<out Vertex, out Edge<out Vertex>>.toBreadthFirstSearchGraph(): BreadthFirstSearchGraph {
    val bfsVertices = vertices.map { vertex ->
        BreadthFirstSearchVertex(
            id = vertex.id,
        )
    }.toMutableSet()

    for (edge in edges) {
        val fromVertex = bfsVertices.find { it.id == edge.fromVertex.id } ?: continue
        val toVertex = bfsVertices.find { it.id == edge.toVertex.id } ?: continue

        fromVertex.neighbours.add(toVertex)
        if (!directed) {
            toVertex.neighbours.add(fromVertex)
        }
    }

    return BreadthFirstSearchGraph(
        vertices = bfsVertices,
        name = name,
        idCoordinatesMap = idCoordinatesMap.toMutableMap(),
        directed = directed,
    )
}
