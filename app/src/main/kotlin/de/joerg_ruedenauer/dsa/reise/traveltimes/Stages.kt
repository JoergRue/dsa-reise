package de.joerg_ruedenauer.dsa.reise.traveltimes

/** Die Etappen der aktiven Gruppe und die aktive Etappe. */
object Stages {

    private val stages = ArrayList<Stage>()

    /** Nächste freie Etappen-ID. */
    var nextId = 1

    lateinit var activeStage: Stage

    /** Kopie der Etappenliste. */
    fun getStages(): List<Stage> = ArrayList(stages)

    fun addStage(stage: Stage) {
        stages.add(stage)
        if (stage.id >= nextId) nextId = stage.id + 1
    }

    /** Ersetzt [old] an seiner Stelle durch [replacements]; fehlt [old], werden sie angehängt. */
    fun replaceStage(old: Stage, replacements: List<Stage>) {
        val index = stages.indexOf(old)
        if (index >= 0) {
            stages.removeAt(index)
            stages.addAll(index, replacements)
        } else {
            stages.addAll(replacements)
        }
        replacements.forEach { if (it.id >= nextId) nextId = it.id + 1 }
    }

    fun removeStage(stage: Stage) {
        stages.remove(stage)
    }

    fun removeAllStages() {
        stages.clear()
        nextId = 1
    }

    val activeStageId: Int get() = activeStage.id
}
