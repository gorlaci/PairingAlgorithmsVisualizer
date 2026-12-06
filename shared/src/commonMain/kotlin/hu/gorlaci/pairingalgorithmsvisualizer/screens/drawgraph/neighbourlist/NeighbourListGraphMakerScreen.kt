package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.neighbourlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.IntInput
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.SimpleTopAppbar
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.graphcanvas.GraphCanvas
import org.jetbrains.compose.resources.stringResource
import pairingalgorithmsvisualizer.shared.generated.resources.Res
import pairingalgorithmsvisualizer.shared.generated.resources.draw_visual_screen

@Composable
fun NeighbourListGraphMakerScreen(
    graphStorage: GraphStorage,
    onBack: () -> Unit,
) {
    val viewmodel = viewModel { NeighbourListGraphMakerViewmodel(graphStorage) }

    val state by viewmodel.state

    Scaffold(
        topBar = {
            SimpleTopAppbar(
                title = stringResource(Res.string.draw_visual_screen),
                onBack = {
                    viewmodel.saveGraph()
                    onBack()
                },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) { paddingValues ->
        when (val currentState = state) {
            is NeighbourListGraphMakerState.NeighbourList -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TextField(
                            value = currentState.name,
                            onValueChange = viewmodel::onNameChange,
                            modifier = Modifier.padding(20.dp),
                        )

                        Button(
                            onClick = { viewmodel.changePhase() },
                            modifier = Modifier.padding(20.dp),
                        ) {
                            Text(text = "Tovább")
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(30.dp, 15.dp),
                    ) {
                        Text(
                            text = "Csúcsok száma:",
                            fontSize = 18.sp,
                        )
                        IntInput(
                            value = currentState.vertices,
                            onValueChange = viewmodel::setVertices,
                            minusEnabled = currentState.vertices > 0,
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.padding(50.dp),
                    ) {
                        items(currentState.vertices) { vertexIndex ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${('A' + vertexIndex)}: ",
                                    fontSize = 20.sp,
                                    modifier = Modifier.width(40.dp),
                                )

                                for (index in 0..currentState.neighbourLists[vertexIndex].size) {
                                    val neighbourName = currentState.neighbourLists[vertexIndex].getOrElse(index) { "" }
                                    TextField(
                                        value = neighbourName,
                                        onValueChange = {
                                            viewmodel.onNeighbourListChange(
                                                row = vertexIndex,
                                                index = index,
                                                newValue = it,
                                            )
                                        },
                                        modifier = Modifier.padding(5.dp).width(50.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is NeighbourListGraphMakerState.Visual -> {
                Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TextField(
                            value = currentState.graph.name,
                            onValueChange = viewmodel::onNameChange,
                            modifier = Modifier.padding(20.dp),
                        )

                        Row {
                            Button(
                                onClick = { viewmodel.changePhase() },
                                modifier = Modifier.padding(20.dp),
                            ) {
                                Text(text = "Vissza")
                            }

                            Button(
                                onClick = viewmodel::saveGraph,
                                modifier = Modifier.padding(20.dp),
                            ) {
                                Text(text = "Mentés")
                            }
                        }
                    }

                    GraphCanvas(
                        graphicalGraph = currentState.graph.toGraphicalGraph(),
                        modifier = Modifier.fillMaxSize(),
                        directed = currentState.graph.directed,
                        onDragStart = viewmodel::onDragStart,
                        onDrag = viewmodel::onDrag,
                        onDragEnd = viewmodel::onDragEnd,
                    )
                }
            }
        }
    }
}
