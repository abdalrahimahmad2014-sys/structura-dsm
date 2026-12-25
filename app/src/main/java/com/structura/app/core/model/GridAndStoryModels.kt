package com.structura.app.core.model

data class GridSystem(
    val xSpacings: List<Double>,
    val ySpacings: List<Double>,
    val originX: Double = 0.0,
    val originY: Double = 0.0
)

data class StoryDefinition(
    val name: String,
    val elevation: Double,
    val height: Double,
    val isMasterStory: Boolean = false
)

data class SimpleStoryData(
    val numberOfStories: Int,
    val typicalStoryHeight: Double,
    val bottomStoryHeight: Double
) {
    fun toStories(): List<StoryDefinition> {
        require(numberOfStories >= 1) { "Number of stories must be >= 1" }
        val result = mutableListOf<StoryDefinition>()
        var currentZ = 0.0
        for (i in 1..numberOfStories) {
            val h = if (i == 1) bottomStoryHeight else typicalStoryHeight
            currentZ += h
            result.add(
                StoryDefinition(
                    name = "Story$i",
                    elevation = currentZ,
                    height = h,
                    isMasterStory = (i == 1)
                )
            )
        }
        return result
    }
}

