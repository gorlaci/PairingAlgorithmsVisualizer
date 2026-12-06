package hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.matrix

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.ui.GRAY
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.IntInput
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.SimpleTopAppbar
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.TextCell
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.graphcanvas.GraphCanvas
import org.jetbrains.compose.resources.stringResource
import pairingalgorithmsvisualizer.shared.generated.resources.Res
import pairingalgorithmsvisualizer.shared.generated.resources.draw_visual_screen

@Composable
fun MatrixGraphMakerScreen(
    graphStorage: GraphStorage,
    onBack: () -> Unit,
) {
    val viewmodel = viewModel { MatrixGraphMakerViewmodel(graphStorage) }

    val vertices by viewmodel.vertices
    val adjacencyMatrix by viewmodel.adjacencyMatrix

    val name by viewmodel.name

    val activePhase by viewmodel.activePhase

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
        when (activePhase) {
            MatrixGraphMakerViewmodel.Phase.Matrix -> Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextField(
                        value = name,
                        onValueChange = viewmodel::onNameChange,
                        modifier = Modifier.padding(20.dp),
                    )

                    Button(
                        onClick = { viewmodel.changePhase(MatrixGraphMakerViewmodel.Phase.Visual) },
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
                        value = vertices,
                        onValueChange = viewmodel::setVertices,
                        minusEnabled = vertices > 0,
                    )
                }
                LazyColumn(
                    modifier = Modifier.padding(50.dp),
                ) {
                    item {
                        Row {
                            Spacer(modifier = Modifier.width(40.dp))
                            for (i in 0..<vertices) {
                                TextCell(
                                    text = ('A' + i).toString(),
                                    modifier = Modifier.width(40.dp),
                                )
                            }
                        }
                    }
                    items(vertices) { rowIndex ->
                        Row {
                            TextCell(
                                text = ('A' + rowIndex).toString(),
                                modifier = Modifier.width(40.dp),
                            )
                            for (columnIndex in 0..<vertices) {
                                val edge = adjacencyMatrix[rowIndex][columnIndex]
                                TextCell(
                                    text = if (edge) "1" else " ",
                                    modifier = Modifier.width(40.dp)
                                        .clickable(
                                            onClick = {
                                                viewmodel.setAdjacencyMatrix(
                                                    rowIndex,
                                                    columnIndex,
                                                    !edge,
                                                )
                                            },
                                        )
                                        .background(if (columnIndex == rowIndex) GRAY else Color.White),
                                )
                            }
                        }
                    }
                }
            }

            MatrixGraphMakerViewmodel.Phase.Visual -> {
                Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TextField(
                            value = name,
                            onValueChange = viewmodel::onNameChange,
                            modifier = Modifier.padding(20.dp),
                        )

                        Row {
                            Button(
                                onClick = { viewmodel.changePhase(MatrixGraphMakerViewmodel.Phase.Matrix) },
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

                    val graphicalGraph by viewmodel.graphicalGraph
                    val graph by viewmodel.graph
                    GraphCanvas(
                        graphicalGraph = graphicalGraph,
                        modifier = Modifier.fillMaxSize(),
                        directed = graph.directed,
                        onDragStart = viewmodel::onDragStart,
                        onDrag = viewmodel::onDrag,
                        onDragEnd = viewmodel::onDragEnd,
                    )
                }
            }
        }
    }
}
