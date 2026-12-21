package de.joerg_ruedenauer.dsa.reise.groups;

import java.util.List;

import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;

public class GroupStorage {
	
	public static final String PREFS_NAME = "dsa_reise_groups";
	
	public static void storeGroups(Editor editor) {
		List<Group> groups = Groups.getInstance().getGroups();
		editor.putInt("NrOfGroups", groups.size());
		for (int i = 0; i < groups.size(); ++i) {
			storeGroup(editor, i, groups.get(i));
		}
		editor.putInt("ActiveGroup", Groups.getInstance().getActiveGroupId());
		editor.putInt("NextId", Groups.getInstance().getNextId());
		editor.commit();
	}
	
	private static void storeGroup(Editor editor, int i, Group group) {
		editor.putInt("GroupId" + i, group.getId());
		editor.putString("GroupName" + i, group.getName());
	}
	
	public static void readGroups(SharedPreferences prefs) {
		Groups.getInstance().removeAllGroups();
		int groupNr = prefs.getInt("NrOfGroups", 0);
		for (int i = 0; i < groupNr; ++i) {
			Groups.getInstance().addGroup(readGroup(prefs, i));
		}
		if (groupNr == 0) {
			Groups.getInstance().addGroup(new Group(0, "Gruppe 1"));
		}
		int activeGroup = prefs.getInt("ActiveGroup", 0);
		List<Group> groups = Groups.getInstance().getGroups();
		boolean found = false;
		for (int i = 0; i < groups.size(); ++i) {
			if (groups.get(i).getId() == activeGroup) {
				found = true;
				Groups.getInstance().setActiveGroup(groups.get(i));
				break;
			}
		}
		if (!found) {
			if (groups.size() == 0) { // shouldn't happen
				Groups.getInstance().addGroup(new Group(0, "Gruppe 1"));
			}
			Groups.getInstance().setActiveGroup(Groups.getInstance().getGroups().get(0));
		}
		int nextId = prefs.getInt("NextId", 0);
		if (nextId != 0) {
			Groups.getInstance().setNextId(nextId);
		}
	}
	
	private static Group readGroup(SharedPreferences prefs, int i) {
		int id = prefs.getInt("GroupId" + i, Groups.getInstance().getGroups().size());
		String name = prefs.getString("GroupName" + i, "Gruppe " + id);
		return new Group(id, name);
	}

	private GroupStorage() {
		
	}
}
