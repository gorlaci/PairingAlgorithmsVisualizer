package hu.gorlaci.pairingalgorithmsvisualizer.screens.bfs.quiz

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.DistinctionDialog
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.SimpleStepSelector
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.algorithmrunningscreen.AlgorithmRunningScreen
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.bfs.*
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.legend.OpenableLegend
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.legend.SearchLegend
import org.jetbrains.compose.resources.stringResource
import pairingalgorithmsvisualizer.shared.generated.resources.Res
import pairingalgorithmsvisualizer.shared.generated.resources.quiz_screen

@Composable
fun BreadthFirstSearchQuizScreen(
    graphStorage: GraphStorage,
    onBack: () -> Unit,
    onNewGraph: () -> Unit,
    onEditGraph: (String) -> Unit,
) {
    val viewModel = viewModel { BreadthFirstSearchQuizScreenViewModel(graphStorage) }

    val showDialog by viewModel.showDialog
    val inSetup by viewModel.inSetup

    if (showDialog) {
        DistinctionDialog(
            onDismissRequest = viewModel::onDismissDialog,
        )
    }

    AlgorithmRunningScreen(
        viewModel = viewModel,
        title = stringResource(Res.string.quiz_screen),
        onNavigateBack = onBack,
        onNewGraph = onNewGraph,
        onEditGraph = onEditGraph,
        modifier = Modifier.fillMaxSize(),
        skipButtonsShown = false,
        legend = {
            OpenableLegend {
                SearchLegend(modifier = Modifier.fillMaxWidth(0.9f))
            }
        },
        stepSelector = {
            val nextEnabled by viewModel.nextEnabled
            val backEnabled by viewModel.backEnabled

            SimpleStepSelector(
                onNext = viewModel::onNext,
                onPrevious = viewModel::onBack,
                nextEnabled = nextEnabled,
                previousEnabled = backEnabled,
            )
        },
        description = {
            BreadthFirstSearchQuizDescription(
                viewModel = viewModel,
                modifier = Modifier,
            )
        },
        controls = {
            if (inSetup) {
                BreadthFirstSearchDataStructureSwitch(
                    viewModel = viewModel,
                    modifier = Modifier.padding(10.dp),
                )
            } else {
                BreadthFirstSearchDisplayModeSwitch(
                    viewModel = viewModel,
                    modifier = Modifier.padding(10.dp),
                )
            }
        },
    ) {
        BreadthFirstSearchScreenContent(
            viewModel = viewModel,
            table = {
                BreadthFirstSearchQuizVertexTable(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize().weight(1f),
                )
            },
        )
    }
}
