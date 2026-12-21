package de.joerg_ruedenauer.dsa.reise

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Toast
import de.joerg_ruedenauer.dsa.reise.groups.Group
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage
import de.joerg_ruedenauer.dsa.reise.groups.Groups
import de.joerg_ruedenauer.dsa.util.applySystemBarInsets
import dsa.suite.reise.R

/** Verwaltung der Reisegruppen: auswählen, anlegen, umbenennen, löschen. */
class GroupActivity : Activity() {

    private lateinit var listView: ListView
    private lateinit var deleteButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.groups)
        applySystemBarInsets()

        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE))

        findViewById<ImageButton>(R.id.addButton).setOnClickListener {
            showNameDialog(R.string.new_group, "", ::doAddGroup)
        }
        findViewById<ImageButton>(R.id.editButton).setOnClickListener {
            showNameDialog(R.string.change_group, Groups.activeGroup.name, ::doChangeGroup)
        }
        deleteButton = findViewById(R.id.deleteButton)
        deleteButton.setOnClickListener { confirmDeleteGroup() }

        listView = findViewById(R.id.groupsList)
        listView.setOnItemClickListener { _, _, position, _ ->
            setActiveGroup(position)
            refreshGroupList()
        }
        refreshGroupList()
    }

    private fun storeGroups() = GroupStorage.storeGroups(getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE).edit())

    private fun setActiveGroup(position: Int) {
        val group = Groups.getGroups().getOrNull(position) ?: return
        if (group !== Groups.activeGroup) {
            Groups.activeGroup = group
            storeGroups()
        }
    }

    private fun showNameDialog(title: Int, initialName: String, onOk: (String) -> Unit) {
        val input = EditText(this)
        input.setText(initialName)
        input.setSelection(initialName.length)
        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton(R.string.ok) { _, _ -> onOk(input.text.toString()) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmDeleteGroup() {
        AlertDialog.Builder(this)
            .setMessage(R.string.reallyDeleteGroup)
            .setPositiveButton(R.string.yes) { _, _ -> doDeleteGroup() }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun doAddGroup(name: String) {
        if (name.isEmpty()) {
            Toast.makeText(applicationContext, R.string.noEmptyName, Toast.LENGTH_SHORT).show()
            return
        }
        val group = Group(Groups.nextId, name)
        Groups.addGroup(group)
        Groups.activeGroup = group
        storeGroups()
        refreshGroupList()
    }

    private fun doChangeGroup(name: String) {
        if (name.isEmpty()) {
            Toast.makeText(applicationContext, R.string.noEmptyName, Toast.LENGTH_SHORT).show()
            return
        }
        Groups.activeGroup.name = name
        storeGroups()
        refreshGroupList()
    }

    private fun doDeleteGroup() {
        if (Groups.getGroups().size < 2) return
        Groups.removeGroup(Groups.activeGroup)
        Groups.activeGroup = Groups.getGroups().first()
        storeGroups()
        refreshGroupList()
    }

    private fun refreshGroupList() {
        val groups = Groups.getGroups()
        val activeId = Groups.activeGroupId
        val active = getString(R.string.active)
        val entries = groups.map { if (it.id == activeId) "${it.name} $active" else it.name }
        listView.adapter = ArrayAdapter(this, R.layout.group_list_item, entries)
        val activePosition = groups.indexOfFirst { it.id == activeId }
        if (activePosition != -1) listView.setSelection(activePosition)
        deleteButton.isEnabled = groups.size >= 2
    }
}
