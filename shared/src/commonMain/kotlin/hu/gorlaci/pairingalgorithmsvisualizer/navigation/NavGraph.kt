package hu.gorlaci.pairingalgorithmsvisualizer.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import hu.gorlaci.pairingalgorithmsvisualizer.data.GraphStorage
import hu.gorlaci.pairingalgorithmsvisualizer.screens.augmentingpath.menu.AugmentingMenuScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.augmentingpath.runalgorithm.AugmentingAlgorithmRunningScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.bfs.quiz.BreadthFirstSearchQuizScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.bfs.runalgorithm.BreadthFirstSearchAlgorithmRunningScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.dfs.quiz.DepthFirstSearchQuizScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.dfs.runalgorithm.DepthFirstSearchAlgorithmRunningScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.matrix.MatrixGraphMakerScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.matrixbipartite.MatrixBipartiteGraphMakerScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.matrixbipartiteweighted.MatrixBipartiteWeightedGraphMakerScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.menu.SimpleGraphDrawingMenu
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.neighbourlist.NeighbourListGraphMakerScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visual.UndirectedGraphDrawingScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visualdirected.VisualDirectedGraphDrawingScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.drawgraph.visualedit.VisualGraphEditScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.edmonds.menu.EdmondsMenuScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.edmonds.quiz.EdmondsQuizScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.edmonds.runalgorithm.EdmondsAlgorithmRunningScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.egervary.menu.EgervaryMenuScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.egervary.runalgorithm.EgervaryAlgorithmRunningViewScreen
import hu.gorlaci.pairingalgorithmsvisualizer.screens.mainmenu.MainMenuScreen
import hu.gorlaci.pairingalgorithmsvisualizer.ui.components.MainMenuItem
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource
import pairingalgorithmsvisualizer.shared.generated.resources.*

@Composable
fun NavGraph(
    graphStorage: GraphStorage,
    navHostController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navHostController,
        startDestination = Screen.MainMenu,
    ) {
        composable<Screen.DrawGraph.Simple.Visual.Undirected> {
            UndirectedGraphDrawingScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.Edmonds.RunAlgorithm> {
            EdmondsAlgorithmRunningScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Visual.Undirected)
                },
            )
        }

        composable<Screen.Edmonds.Menu> {
            EdmondsMenuScreen(
                onDrawGraphClick = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Visual.Undirected)
                },
                onRunAlgorithmClick = {
                    navHostController.navigate(Screen.Edmonds.RunAlgorithm)
                },
                onPlayQuizClick = {
                    navHostController.navigate(Screen.Edmonds.Quiz)
                },
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.Edmonds.Quiz> {
            EdmondsQuizScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Visual.Undirected)
                },
            )
        }

        composable<Screen.AugmentingPath.Menu> {
            AugmentingMenuScreen(
                onDrawVisualClick = { navHostController.navigate(Screen.DrawGraph.Simple.Visual.Undirected) },
                onDrawMatrixClick = {
                    navHostController.navigate(Screen.DrawGraph.MatrixBipartite)
                },
                onRunAlgorithm = { navHostController.navigate(Screen.AugmentingPath.RunAlgorithm) },
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.AugmentingPath.RunAlgorithm> {
            AugmentingAlgorithmRunningScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.AugmentingPath.Menu)
                },
            )
        }

        composable<Screen.DrawGraph.MatrixBipartite> {
            MatrixBipartiteGraphMakerScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.Egervary.RunAlgorithm> {
            EgervaryAlgorithmRunningViewScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.MatrixBipartiteWeighted)
                },
            )
        }

        composable<Screen.DrawGraph.MatrixBipartiteWeighted> {
            MatrixBipartiteWeightedGraphMakerScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.Egervary.Menu> {
            EgervaryMenuScreen(
                onDrawGraphClick = {
                    navHostController.navigate(Screen.DrawGraph.MatrixBipartiteWeighted)
                },
                onRunAlgorithmClick = {
                    navHostController.navigate(Screen.Egervary.RunAlgorithm)
                },
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.MainMenu> {
            val menuItems = listOf(
                MainMenuItem(
                    algorithmName = stringResource(Res.string.bfs_algorithm),
                    algorithmImage = imageResource(Res.drawable.bfs),
                    onRunAlgorithm = {
                        navHostController.navigate(Screen.BreadthFirstSearch.RunAlgorithm)
                    },
                    onQuiz = {
                        navHostController.navigate(Screen.BreadthFirstSearch.Quiz)
                    },
                ),
                MainMenuItem(
                    algorithmName = stringResource(Res.string.dfs_algorithm),
                    algorithmImage = imageResource(Res.drawable.dfs),
                    onRunAlgorithm = {
                        navHostController.navigate(Screen.DepthFirstSearch.RunAlgorithm)
                    },
                    onQuiz = {
                        navHostController.navigate(Screen.DepthFirstSearch.Quiz)
                    },
                ),
                MainMenuItem(
                    algorithmName = stringResource(Res.string.augmenting_path_algorithm),
                    algorithmImage = imageResource(Res.drawable.augmenting),
                    onRunAlgorithm = {
                        navHostController.navigate(Screen.AugmentingPath.RunAlgorithm)
                    },
                ),
                MainMenuItem(
                    algorithmName = stringResource(Res.string.edmonds_algorithm),
                    algorithmImage = imageResource(Res.drawable.edmonds),
                    onRunAlgorithm = {
                        navHostController.navigate(Screen.Edmonds.RunAlgorithm)
                    },
                    onQuiz = {
                        navHostController.navigate(Screen.Edmonds.Quiz)
                    },
                ),
                MainMenuItem(
                    algorithmName = stringResource(Res.string.egervary_algorithm),
                    algorithmImage = imageResource(Res.drawable.egervary),
                    onRunAlgorithm = {
                        navHostController.navigate(Screen.Egervary.RunAlgorithm)
                    },
                ),
//                MainMenuItem(
//                    algorithmName = "Teszt",
//                    algorithmImage = ImageBitmap(1, 1),
//                    onRunAlgorithm = {
//                        navHostController.navigate(Screen.DrawGraph.Simple.Menu)
//                    },
//                    onQuiz = {
//                        navHostController.navigate(Screen.DrawGraph.NeighbourList)
//                    },
//                ),
            )

            MainMenuScreen(menuItems = menuItems)
        }

        composable<Screen.BreadthFirstSearch.RunAlgorithm> {
            BreadthFirstSearchAlgorithmRunningScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Menu)
                },
                onEditGraph = { graphName ->
                    navHostController.navigate(Screen.DrawGraph.Simple.Visual.Edit(graphName))
                },
            )
        }

        composable<Screen.DepthFirstSearch.RunAlgorithm> {
            DepthFirstSearchAlgorithmRunningScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Menu)
                },
            )
        }

        composable<Screen.BreadthFirstSearch.Quiz> {
            BreadthFirstSearchQuizScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Menu)
                },
                onEditGraph = { graphName ->
                    navHostController.navigate(Screen.DrawGraph.Simple.Visual.Edit(graphName))
                },
            )
        }

        composable<Screen.DepthFirstSearch.Quiz> {
            DepthFirstSearchQuizScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                onNewGraph = {
                    navHostController.navigate(Screen.DrawGraph.Simple.Menu)
                },
            )
        }

        composable<Screen.Test> {
            MatrixGraphMakerScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.DrawGraph.Simple.Visual.Directed> {
            VisualDirectedGraphDrawingScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.DrawGraph.Simple.Menu> {
            SimpleGraphDrawingMenu(
                onBack = { navHostController.popBackStack() },
                onDirected = { navHostController.navigate(Screen.DrawGraph.Simple.Visual.Directed) },
                onUndirected = { navHostController.navigate(Screen.DrawGraph.Simple.Visual.Undirected) },
                onNeighbourList = { navHostController.navigate(Screen.DrawGraph.Simple.NeighbourList) },
                onAdjacencyMatrix = { navHostController.navigate(Screen.DrawGraph.Simple.Matrix) },
            )
        }

        composable<Screen.DrawGraph.Simple.Matrix> {
            MatrixGraphMakerScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.DrawGraph.Simple.NeighbourList> {
            NeighbourListGraphMakerScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
            )
        }

        composable<Screen.DrawGraph.Simple.Visual.Edit> { backStackEntry ->
            val navObject = backStackEntry.toRoute<Screen.DrawGraph.Simple.Visual.Edit>()

            VisualGraphEditScreen(
                graphStorage = graphStorage,
                onBack = { navHostController.popBackStack() },
                graphToEdit = graphStorage.getGraphByName(navObject.graphName),
            )
        }
    }
}
