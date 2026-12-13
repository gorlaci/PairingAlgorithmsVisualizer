package hu.gorlaci.pairingalgorithmsvisualizer.screens.bfs.quiz

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.BreadthFirstSearchVertex
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.quiz.BreadthFirstSearchStepType
import hu.gorlaci.pairingalgorithmsvisualizer.model.bfs.quiz.NeighbourStatus
import hu.gorlaci.pairingalgorithmsvisualizer.model.geometry.Vector2D
import hu.gorlaci.pairingalgorithmsvisualizer.model.quiz.Answer
import hu.gorlaci.pairingalgorithmsvisualizer.screens.bfs.runalgorithm.BreadthFirstSearchAlgorithmRunningViewModel
import hu.gorlaci.pairingalgorithmsvisualizer.ui.LIGHT_ORANGE
import hu.gorlaci.pairingalgorithmsvisualizer.util.withArticle
import hu.gorlaci.pairingalgorithmsvisualizer.util.withCapitalArticle

class BreadthFirstSearchQuizScreenViewModel(
    graphStorage: GraphStorage,
) : BreadthFirstSearchAlgorithmRunningViewModel(graphStorage) {
    override val nextEnabled = mutableStateOf(false)
    override val backEnabled = mutableStateOf(false)

    val quizStarted = mutableStateOf(false)
    val questionMode = mutableStateOf(QuestionMode.NOTHING)
    val lastAnswer: MutableState<Answer> = mutableStateOf(Answer.Correct)

    val tableEditable = mutableStateOf(false)
    val tableDistanceContent = mutableStateOf(currentGraph.value.vertices.map { it.name }.associateWith { "∞" })
    val tableParentContent = mutableStateOf(currentGraph.value.vertices.map { it.name }.associateWith { "*" })

    override fun setGraphicalGraph() {
        graphicalGraph.value = steps.value[step.value]
        tree.value = bfsSteps.value[step.value].third.toGraphicalGraph()
        currentGraph.value = bfsSteps.value[step.value].first
    }

    fun onTableDistanceChanged(
        vertex: BreadthFirstSearchVertex,
        newValue: String,
    ) {
        tableDistanceContent.value = tableDistanceContent.value.toMutableMap().apply {
            this[vertex.name] = newValue
        }
    }

    fun onTableParentChanged(
        vertex: BreadthFirstSearchVertex,
        newValue: String,
    ) {
        tableParentContent.value = tableParentContent.value.toMutableMap().apply {
            this[vertex.name] = newValue
        }
    }

    override fun onGraphSelected(index: Int) {
        quizStarted.value = false
        questionMode.value = QuestionMode.NOTHING

        super.onGraphSelected(index)

        setGraphicalGraph()
        setButtons()
    }

    override fun onRun() {
        quizStarted.value = true
        questionMode.value = QuestionMode.NOTHING

        super.onRun()
        setButtons()
    }

    override fun onNext() {
        if (step.value == steps.value.size - 1) {
            return
        }

        super.onNext()

        tableDistanceContent.value =
            currentGraph.value.vertices.associate { it.name to (it.distance?.toString() ?: "∞") }
        tableParentContent.value =
            currentGraph.value.vertices.associate { it.name to (it.parent?.name ?: "*") }

        questionMode.value = QuestionMode.NOTHING

        when (val possibleQuestion = graphicalGraph.value.stepType) {
            is BreadthFirstSearchStepType.SelectedVertex -> {
                questionMode.value = QuestionMode.SELECT_VERTEX
                val newHighlight = graphicalGraph.value.graphicalVertices.first {
                    it.name == possibleQuestion.vertex.name
                }.highlight.dropLast(1)
                graphicalGraph.value =
                    graphicalGraph.value.changeVertex(
                        possibleQuestion.vertex,
                        highlight = newHighlight,
                    )
                tree.value = tree.value.changeVertex(possibleQuestion.vertex, highlight = newHighlight)
                currentGraph.value = currentGraph.value.apply {
                    this.activeVertex?.let { this.queue.add(0, it) }
                    this.activeVertex = null
                }
            }

            is BreadthFirstSearchStepType.NeighbourEvaluated -> {
                questionMode.value = QuestionMode.SELECT_NEIGHBOUR_STATUS
                if (possibleQuestion.neighbourStatus == NeighbourStatus.ADDED) {
                    graphicalGraph.value = graphicalGraph.value
                        .changeVertex(possibleQuestion.vertex, innerColor = Color.White)
                        .changeVertex(
                            possibleQuestion.neighbour,
                            highlight = graphicalGraph.value.graphicalVertices.first {
                                it.name == possibleQuestion.neighbour.name
                            }.highlight.drop(1),
                        )
                    tree.value = tree.value
                        .removeVertex(possibleQuestion.neighbour)
                }
            }

            is BreadthFirstSearchStepType.SelectedNeighbour -> {
                questionMode.value = QuestionMode.SELECT_NEIGHBOUR
                graphicalGraph.value = graphicalGraph.value
                    .changeVertex(
                        possibleQuestion.neighbour,
                        highlight = graphicalGraph.value.graphicalVertices.first {
                            it.name ==
                                possibleQuestion.neighbour.name
                        }.highlight.dropLast(1),
                    )
                    .changeEdge(possibleQuestion.vertex, possibleQuestion.neighbour, highlight = Color.Transparent)
                currentGraph.value = currentGraph.value.apply {
                    this.activeNeighbour = null
                }
            }

            is BreadthFirstSearchStepType.FillTable -> {
                questionMode.value = QuestionMode.FILL_TABLE
                tableEditable.value = true

                tableDistanceContent.value =
                    tableDistanceContent.value.toMutableMap().apply {
                        this[possibleQuestion.neighbour.name] = "∞"
                    }
                tableParentContent.value =
                    tableParentContent.value.toMutableMap().apply {
                        this[possibleQuestion.neighbour.name] = "*"
                    }
            }

            is BreadthFirstSearchStepType.CheckNeighbour -> {
                questionMode.value = QuestionMode.CHECK_NEIGHBOUR
            }

            else -> {}
        }
        setButtons()
    }

    override fun onBack() {
        questionMode.value = QuestionMode.NOTHING
        super.onBack()
        setButtons()
    }

    private fun setButtons() {
        nextEnabled.value =
            (step.value < steps.value.size - 1 && questionMode.value == QuestionMode.NOTHING) ||
            (questionMode.value == QuestionMode.SHOW_ANSWER)
        backEnabled.value = step.value > 0
    }

    override fun onTap(position: Vector2D) {
        if (!quizStarted.value) {
            super.onTap(position)
        }
    }

    fun onVertexAnswer(answer: BreadthFirstSearchVertex) {
        val question = graphicalGraph.value.stepType as BreadthFirstSearchStepType.SelectedVertex
        lastAnswer.value =
            if (answer.id == question.vertex.id) {
                Answer.Correct
            } else {
                Answer.Incorrect("A következő csúcs: ${question.vertex.name}")
            }
        graphicalGraph.value = graphicalGraph.value.changeVertex(question.vertex, highlight = listOf(LIGHT_ORANGE))
        currentGraph.value = currentGraph.value.apply {
            this.activeVertex = this.vertices.find { it.id == question.vertex.id }
            this.activeVertex?.let { this.queue.remove(it) }
        }
        showAnswer()
    }

    fun onNeighbourAnswer(answer: BreadthFirstSearchVertex) {
        val question =
            graphicalGraph.value.stepType as BreadthFirstSearchStepType.SelectedNeighbour
        lastAnswer.value =
            if (answer.id == question.neighbour.id) {
                Answer.Correct
            } else {
                Answer.Incorrect("A következő szomszéd: ${question.neighbour.name}")
            }
        setGraphicalGraph()
        showAnswer()
    }

    fun onNeighbourStatusAnswer(answer: NeighbourStatus) {
        val question =
            graphicalGraph.value.stepType as BreadthFirstSearchStepType.NeighbourEvaluated
        lastAnswer.value =
            if (answer == question.neighbourStatus) {
                Answer.Correct
            } else {
                val explanation =
                    if (question.neighbourStatus == NeighbourStatus.ADDED) {
                        "${withCapitalArticle(
                            question.neighbour.name,
                        )} csúcsot még nem vizsgáltuk meg, ezért bekerül a listába."
                    } else {
                        "${withCapitalArticle(
                            question.neighbour.name,
                        )} csúcsot már megvizsgáltuk, vagy szerepel a listában."
                    }
                Answer.Incorrect(explanation)
            }
        setGraphicalGraph()
        if (question.neighbourStatus == NeighbourStatus.ADDED) {
            tree.value = tree.value
                .addEdge(
                    question.vertex,
                    question.neighbour,
                    selected = true,
                )
            graphicalGraph.value = graphicalGraph.value
                .changeEdge(
                    question.vertex,
                    question.neighbour,
                    selected = true,
                )
                .changeVertex(
                    question.neighbour,
                    highlight = graphicalGraph.value.graphicalVertices.first {
                        it.name == question.neighbour.name
                    }.highlight.drop(1),
                )
        }
        showAnswer()
    }

    fun onFillTableAnswer() {
        tableEditable.value = false
        val question = graphicalGraph.value.stepType as BreadthFirstSearchStepType.FillTable

        val correctDistances = currentGraph.value.vertices.associate {
            it.name to (it.distance?.toString() ?: "∞")
        }
        val correctParents = currentGraph.value.vertices.associate {
            it.name to (it.parent?.name ?: "*")
        }

        for (vertex in currentGraph.value.vertices.filter { it.id != question.neighbour.id }) {
            if (tableDistanceContent.value[vertex.name] != correctDistances[vertex.name]) {
                lastAnswer.value = Answer.Incorrect(
                    "Jelenleg ${withArticle(
                        question.neighbour.name,
                    )} csúcsot vizsgáljuk, csak a megfelelő oszlopot kell kitölteni.",
                )
                showAnswer()
                return
            }
            if (tableParentContent.value[vertex.name] != correctParents[vertex.name]) {
                lastAnswer.value = Answer.Incorrect(
                    "Jelenleg ${withArticle(
                        question.neighbour.name,
                    )} csúcsot vizsgáljuk, csak a megfelelő oszlopot kell kitölteni.",
                )
                showAnswer()
                return
            }
        }
        if (tableDistanceContent.value[question.neighbour.name] !=
            correctDistances[question.neighbour.name]
        ) {
            lastAnswer.value =
                Answer.Incorrect(
                    "${withCapitalArticle(
                        question.neighbour.name,
                    )} csúcs távolsága ${question.neighbour.distance ?: "∞"}.",
                )
            showAnswer()
            return
        }
        if (tableParentContent.value[question.neighbour.name] != correctParents[question.neighbour.name]) {
            lastAnswer.value =
                Answer.Incorrect(
                    "${withCapitalArticle(
                        question.neighbour.name,
                    )} csúcs előzője ${question.neighbour.parent?.name ?: "*"}.",
                )
            showAnswer()
            return
        }
        lastAnswer.value = Answer.Correct
        showAnswer()
    }

    fun onCheckNeighbourAnswer(answer: Boolean) {
        val question = graphicalGraph.value.stepType as BreadthFirstSearchStepType.CheckNeighbour
        lastAnswer.value =
            if (answer == question.connected) {
                Answer.Correct
            } else {
                val explanation =
                    if (question.connected) {
                        "${withCapitalArticle(
                            question.neighbour.name,
                        )} csúcs szomszédja ${withArticle(question.vertex.name)} csúcsnak."
                    } else {
                        "${withCapitalArticle(
                            question.neighbour.name,
                        )} csúcs nem szomszédja ${withArticle(question.vertex.name)} csúcsnak."
                    }
                Answer.Incorrect(explanation)
            }
        setGraphicalGraph()
        showAnswer()
    }

    private fun showAnswer() {
        questionMode.value = QuestionMode.SHOW_ANSWER
        setButtons()
    }

    enum class QuestionMode {
        NOTHING,
        SHOW_ANSWER,
        SELECT_VERTEX,
        SELECT_NEIGHBOUR,
        SELECT_NEIGHBOUR_STATUS,
        FILL_TABLE,
        CHECK_NEIGHBOUR,
    }

    val showDialog = mutableStateOf(true)

    fun onDismissDialog() {
        showDialog.value = false
    }

    fun onRetry() {
        onBack()
        onNext()
    }
}
