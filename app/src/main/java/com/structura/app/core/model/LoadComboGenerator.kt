package com.structura.app.core.model

object LoadComboGenerator {
    fun generateDefault(code: DesignCode): List<LoadCombination> = when (code) {
        DesignCode.ACI_318_08 -> listOf(
            LoadCombination(
                name = "1.4D",
                code = code,
                factors = mapOf(
                    LoadType.DEAD to 1.4,
                    LoadType.WALL_INTERNAL to 1.4,
                    LoadType.WALL_EXTERNAL to 1.4,
                    LoadType.PARAPET to 1.4
                )
            ),
            LoadCombination(
                name = "1.2D+1.6L",
                code = code,
                factors = mapOf(
                    LoadType.DEAD to 1.2,
                    LoadType.WALL_INTERNAL to 1.2,
                    LoadType.WALL_EXTERNAL to 1.2,
                    LoadType.PARAPET to 1.2,
                    LoadType.LIVE to 1.6
                )
            )
        )
        DesignCode.EUROCODE_2, DesignCode.BRITISH_EN_1992 -> listOf(
            LoadCombination(
                name = "1.35G+1.5Q",
                code = code,
                factors = mapOf(
                    LoadType.DEAD to 1.35,
                    LoadType.WALL_INTERNAL to 1.35,
                    LoadType.WALL_EXTERNAL to 1.35,
                    LoadType.PARAPET to 1.35,
                    LoadType.LIVE to 1.5
                )
            )
        )
        DesignCode.BRITISH_BS_8110 -> listOf(
            LoadCombination(
                name = "1.4Gk+1.6Qk",
                code = code,
                factors = mapOf(
                    LoadType.DEAD to 1.4,
                    LoadType.WALL_INTERNAL to 1.4,
                    LoadType.WALL_EXTERNAL to 1.4,
                    LoadType.PARAPET to 1.4,
                    LoadType.LIVE to 1.6
                )
            )
        )
    }
}

