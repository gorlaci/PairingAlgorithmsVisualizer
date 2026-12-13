package hu.gorlaci.pairingalgorithmsvisualizer.ui.components.algorithmrunningscreen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.GraphSelector
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.SimpleTopAppbar
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.StepSelector
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.graphcanvas.GraphCanvas
import org.jetbrains.compose.resources.stringResource
import pairingalgorithmsvisualizer.shared.generated.resources.Res
import pairingalgorithmsvisualizer.shared.generated.resources.run_button

@Composable
fun <
    GraphType : Graph<VertexType, EdgeType>,
    VertexType : Vertex,
    EdgeType : Edge<VertexType>,
    > AlgorithmRunningScreen(
    viewModel: AlgorithmRunningViewModel<GraphType, VertexType, EdgeType>,
    title: String,
    onNavigateBack: () -> Unit,
    onNewGraph: () -> Unit,
    modifier: Modifier = Modifier,
    skipButtonsShown: Boolean = true,
    onEditGraph: ((String) -> Unit)? = null,
    legend: @Composable ColumnScope.() -> Unit = { Spacer(modifier = Modifier.height(0.dp)) },
    controls: @Composable () -> Unit = {},
    description: (@Composable ColumnScope.() -> Unit)? = null,
    stepSelector: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit = {
        GraphCanvas(
            graphicalGraph = viewModel.graphicalGraph.value,
            onTap = viewModel::onTap,
            modifier = Modifier.fillMaxSize(),
            directed = viewModel.selectedGraph.value.directed,
        )
    },
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val graphList by viewModel.graphList

    val selectedGraph by viewModel.selectedGraph
    val graphicalGraph by viewModel.graphicalGraph

    val step by viewModel.step
    val maxStep by viewModel.maxStep

    val nextEnabled by viewModel.nextEnabled
    val backEnabled by viewModel.backEnabled
    val runEnabled by viewModel.inSetup
    val skipForwardEnabled by viewModel.skipForwardEnabled
    val skipBackwardEnabled by viewModel.skipBackwardEnabled

    Scaffold(
        modifier = modifier,
        topBar = {
            SimpleTopAppbar(
                title = title,
                onBack = onNavigateBack,
            )
        },
    ) { paddingValues ->
        Row(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().weight(1f),
            ) {
                Row {
                    GraphSelector(
                        selectedGraph = selectedGraph,
                        graphList = graphList,
                        onGraphSelected = viewModel::onGraphSelected,
                        onNewGraph = onNewGraph,
                        onEditGraph = onEditGraph,
                    )
                    controls()
                }

                content()
            }

            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxHeight().width(350.dp),
            ) {
                legend()

                Column(
                    modifier = Modifier,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    description?.invoke(this)
                        ?: Text(
                            text = graphicalGraph.stepType.description,
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                        )

                    Spacer(modifier = Modifier.fillMaxHeight(0.1f))

                    Button(
                        onClick = viewModel::onRun,
                        enabled = runEnabled,
                    ) {
                        Text(stringResource(Res.string.run_button))
                    }

                    if (skipButtonsShown) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(0.9f),
                        ) {
                            Button(
                                onClick = viewModel::onSkipBackward,
                                enabled = skipBackwardEnabled,
                            ) {
                                Text("Ugrás vissza")
                            }

                            Button(
                                onClick = viewModel::onSkipForward,
                                enabled = skipForwardEnabled,
                            ) {
                                Text("Ugrás előre")
                            }
                        }
                    }

                    stepSelector?.invoke() ?: StepSelector(
                        value = step + 1,
                        maxValue = maxStep,
                        onValueChange = viewModel::onStepChange,
                        onPrevious = viewModel::onBack,
                        onNext = viewModel::onNext,
                        previousEnabled = backEnabled,
                        nextEnabled = nextEnabled,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }
}
