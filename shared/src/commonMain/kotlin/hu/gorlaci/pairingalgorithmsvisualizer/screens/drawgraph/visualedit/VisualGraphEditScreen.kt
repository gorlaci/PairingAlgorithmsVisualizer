package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visualedit

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.model.Edge
import hu.gorlaci.pairingalgorithmsvisualizer.model.Graph
import hu.gorlaci.pairingalgorithmsvisualizer.model.Vertex
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visualedit.VisualGraphEditViewModel.DrawMode
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.SimpleTopAppbar
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.graphcanvas.GraphCanvas
import org.jetbrains.compose.resources.stringResource
import pairingalgorithmsvisualizer.shared.generated.resources.*

@Composable
fun VisualGraphEditScreen(
    graphStorage: GraphStorage,
    graphToEdit: Graph<out Vertex, out Edge<out Vertex>>,
    onBack: () -> Unit,
) {
    val viewModel = viewModel {
        VisualGraphEditViewModel(graphStorage, graphToEdit)
    }

    val graph by viewModel.graph
    val graphicalGraph by viewModel.graphicalGraph

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SimpleTopAppbar(
                title = "Gráf szerkesztése",
                onBack = {
                    onBack()
                },
            )
        },
    ) { paddingValues ->
        Row(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.8f),
            ) {
                TextField(
                    value = graph.name,
                    onValueChange = { viewModel.onNameChange(it) },
                    modifier = Modifier.padding(10.dp),
                )

                GraphCanvas(
                    graphicalGraph = graphicalGraph,
                    onTap = viewModel::onTap,
                    onDragStart = viewModel::onDragStart,
                    onDrag = viewModel::onDrag,
                    onDragEnd = viewModel::onDragEnd,
                    modifier = Modifier.fillMaxSize(),
                    directed = graph.directed,
                )
            }

            val drawMode by viewModel.drawMode

            Column {
                Button(
                    onClick = { viewModel.changeDrawMode(DrawMode.ADD_VERTEX) },
                    enabled = drawMode != DrawMode.ADD_VERTEX,
                ) {
                    Text(stringResource(Res.string.add_vertex_button))
                }

                Button(
                    onClick = { viewModel.changeDrawMode(DrawMode.REMOVE_VERTEX) },
                    enabled = drawMode != DrawMode.REMOVE_VERTEX,
                ) {
                    Text(stringResource(Res.string.remove_vertex_button))
                }

                Button(
                    onClick = { viewModel.changeDrawMode(DrawMode.EDGE) },
                    enabled = drawMode != DrawMode.EDGE,
                ) {
                    Text(stringResource(Res.string.edit_edge_button))
                }

                Button(
                    onClick = {
                        viewModel.saveGraph()
                        onBack()
                    },
                ) {
                    Text(stringResource(Res.string.save_button))
                }
            }
        }
    }
}
