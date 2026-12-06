package hu.gorlaci.pairingalgorithmsvisualizer.navigation

import kotlinx.serialization.Serializable

object Screen {

    object DrawGraph {

        object Visual {

            @Serializable
            object Menu

            @Serializable
            object Undirected

            @Serializable
            object Directed
        }

        @Serializable
        object MatrixBipartite

        @Serializable
        object MatrixBipartiteWeighted

        @Serializable
        object MatrixGeneral

        @Serializable
        object NeighbourList

        @Serializable
        object Menu
    }

    object Edmonds {

        @Serializable
        object RunAlgorithm

        @Serializable
        object Menu

        @Serializable
        object Quiz
    }

    object AugmentingPath {

        @Serializable
        object RunAlgorithm

        @Serializable
        object Menu
    }

    @Serializable
    object Egervary {
        @Serializable
        object RunAlgorithm

        @Serializable
        object Menu
    }

    @Serializable
    object MainMenu

    object BreadthFirstSearch {

        @Serializable
        object RunAlgorithm

        @Serializable
        object Quiz
    }

    object DepthFirstSearch {

        @Serializable
        object RunAlgorithm

        @Serializable
        object Quiz
    }

    @Serializable
    object Test
}
