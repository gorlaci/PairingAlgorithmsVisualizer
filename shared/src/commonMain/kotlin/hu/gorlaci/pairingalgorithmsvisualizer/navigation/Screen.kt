package hu.gorlaci.pairingalgorithmsvisualizer.navigation

import kotlinx.serialization.Serializable

object Screen {

    object DrawGraph {

        object Simple {

            @Serializable
            object Menu

            object Visual {
                @Serializable
                object Undirected

                @Serializable
                object Directed

                @Serializable
                class Edit(val graphName: String)
            }

            @Serializable
            object Matrix

            @Serializable
            object NeighbourList
        }

        @Serializable
        object MatrixBipartite

        @Serializable
        object MatrixBipartiteWeighted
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
