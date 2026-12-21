package de.joerg_ruedenauer.dsa.reise.groups

/** Alle Gruppen und die aktive Gruppe. */
object Groups {

    private val groups = ArrayList<Group>()

    /** Nächste freie Gruppen-ID. */
    var nextId = 1

    lateinit var activeGroup: Group

    /** Kopie der Gruppenliste. */
    fun getGroups(): List<Group> = ArrayList(groups)

    fun addGroup(group: Group) {
        groups.add(group)
        if (group.id >= nextId) nextId = group.id + 1
    }

    fun removeGroup(group: Group) {
        groups.remove(group)
    }

    fun removeAllGroups() {
        groups.clear()
        nextId = 1
    }

    val activeGroupId: Int get() = activeGroup.id

    /** Anhang für Preference-Schlüssel und Datenbanknamen der aktiven Gruppe; leer für die erste Gruppe (ID 0). */
    val activeGroupSuffix: String get() = activeGroup.id.let { if (it == 0) "" else it.toString() }
}
