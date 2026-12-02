package com.example.music

object RepertoireCatalog {
    val exercises: List<Exercise> by lazy {
        val coreTen = buildExercisesPartOne() + buildExercisesPartTwo()
        val expanded = (repertoireSpecsPartA() + repertoireSpecsPartB()).map { spec ->
            ThematicScoreGenerator.buildExercise(spec)
        }
        (coreTen + expanded).sortedBy { it.order }
    }

    fun findById(id: String): Exercise =
        exercises.firstOrNull { it.id == id } ?: exercises.first()
}
