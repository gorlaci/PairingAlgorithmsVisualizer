package hu.gorlaci.pairingalgorithmsvisualizer.screens.bfs.runalgorithm

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.BreadthFirstSearchGraph
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.BreadthFirstSearchVertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.quiz.BreadthFirstSearchStepType
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.quiz.NeighbourStatus
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.toBreadthFirstSearchGraph
import hu.gorlaci.pairingalgorithmsvisualizer.model.quiz.StepType
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_PINK
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.algorithmrunningscreen.AlgorithmRunningViewModel

open class BreadthFirstSearchAlgorithmRunningViewModel(
    graphsStorage: GraphStorage,
) : AlgorithmRunningViewModel<
    BreadthFirstSearchGraph,
    BreadthFirstSearchVertex,
    Edge<BreadthFirstSearchVertex>,
    >() {

    override val graphList = derivedStateOf {
        graphsStorage.getAllGraphs(5).value.map { it.toBreadthFirstSearchGraph() }
    }

    override val initString = "Jelöld ki a kezdő csúcsot!"

    protected val bfsSteps = mutableStateOf(
        listOf(
            Triple<BreadthFirstSearchGraph, StepType, BreadthFirstSearchGraph>(
                selectedGraph.value,
                StepType.Nothing(initString),
                BreadthFirstSearchGraph(directed = selectedGraph.value.directed),
            ),
        ),
    )

    override val steps = derivedStateOf {
        bfsSteps.value.map { it.first.toGraphicalGraph(it.second) }
    }

    val currentGraph = mutableStateOf(
        bfsSteps.value[step.value].first,
    )

    val tree = mutableStateOf(
        bfsSteps.value[step.value].third.toGraphicalGraph(),
    )

    val isDirected = derivedStateOf {
        currentGraph.value.directed
    }

    val showDistances = mutableStateOf(false)

    override fun onGraphSelected(index: Int) {
        selectedGraphIndex.value = index

        selectedGraph.value.resetAlgorithm()

        step.value = 0

        bfsSteps.value = listOf(
            Triple(
                selectedGraph.value,
                StepType.Nothing(initString),
                BreadthFirstSearchGraph(directed = selectedGraph.value.directed),
            ),
        )

        graphicalGraph.value = steps.value[0]

        currentGraph.value = bfsSteps.value[0].first

        inSetup.value = true

        selectedVertex = null
    }

    override fun onRun() {
        val graph = selectedGraph.value

        graph.resetAlgorithm()

        when (dataStructure.value) {
            DataStructure.List -> graph.runListAlgorithm(selectedVertex)
            DataStructure.Matrix -> graph.runMatrixAlgorithm(selectedVertex)
        }

        showDistances.value = selectedVertex != null

        bfsSteps.value = graph.steps

        step.value = 0

        setGraphicalGraph()

        inSetup.value = false
    }

    override val selectedVertexColor = LIGHT_PINK

    override fun setGraphicalGraph() {
        super.setGraphicalGraph()
        tree.value = bfsSteps.value[step.value].third.toGraphicalGraph()
        currentGraph.value = bfsSteps.value[step.value].first

        val currentStep = bfsSteps.value[step.value].second
        if (currentStep is BreadthFirstSearchStepType.NeighbourEvaluated &&
            currentStep.neighbourStatus == NeighbourStatus.ADDED
        ) {
            tree.value = tree.value
                .addEdge(
                    currentStep.vertex,
                    currentStep.neighbour,
                    selected = true,
                )
            graphicalGraph.value = graphicalGraph.value
                .changeVertex(
                    currentStep.neighbour,
                    highlight = graphicalGraph.value.graphicalVertices.first {
                        it.name == currentStep.neighbour.name
                    }.highlight.drop(1),
                )
                .changeEdge(
                    currentStep.vertex,
                    currentStep.neighbour,
                    selected = true,
                )
        }
    }

    enum class DisplayMode {
        Both,
        Visual,
        DataStructure,
    }

    val displayMode = mutableStateOf(DisplayMode.Both)

    fun onDisplayModeChanged(newDisplayMode: DisplayMode) {
        displayMode.value = newDisplayMode
    }

    enum class DataStructure {
        List,
        Matrix,
    }

    val dataStructure = mutableStateOf(DataStructure.List)

    fun onDataStructureChanged(newDataStructure: DataStructure) {
        dataStructure.value = newDataStructure
    }
}
