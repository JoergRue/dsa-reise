package de.joerg_ruedenauer.dsa.reise.groups

import android.content.SharedPreferences

/** Speichert die Gruppen in den SharedPreferences [PREFS_NAME]. */
object GroupStorage {

    const val PREFS_NAME = "dsa_reise_groups"

    private const val NR_OF_GROUPS = "NrOfGroups"
    private const val ACTIVE_GROUP = "ActiveGroup"
    private const val NEXT_ID = "NextId"
    private const val GROUP_ID = "GroupId"
    private const val GROUP_NAME = "GroupName"

    fun storeGroups(editor: SharedPreferences.Editor) {
        val groups = Groups.getGroups()
        editor.putInt(NR_OF_GROUPS, groups.size)
        groups.forEachIndexed { i, group ->
            editor.putInt(GROUP_ID + i, group.id)
            editor.putString(GROUP_NAME + i, group.name)
        }
        editor.putInt(ACTIVE_GROUP, Groups.activeGroupId)
        editor.putInt(NEXT_ID, Groups.nextId)
        editor.commit()
    }

    fun readGroups(prefs: SharedPreferences) {
        Groups.removeAllGroups()
        val groupCount = prefs.getInt(NR_OF_GROUPS, 0)
        repeat(groupCount) { i ->
            val id = prefs.getInt(GROUP_ID + i, Groups.getGroups().size)
            val name = prefs.getString(GROUP_NAME + i, null) ?: "Gruppe $id"
            Groups.addGroup(Group(id, name))
        }
        if (groupCount == 0) {
            Groups.addGroup(Group(0, "Gruppe 1"))
        }
        val activeGroupId = prefs.getInt(ACTIVE_GROUP, 0)
        Groups.activeGroup = Groups.getGroups().firstOrNull { it.id == activeGroupId }
            ?: Groups.getGroups().first()
        val nextId = prefs.getInt(NEXT_ID, 0)
        if (nextId != 0) Groups.nextId = nextId
    }
}
