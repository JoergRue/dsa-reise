package de.joerg_ruedenauer.dsa.reise.groups;

import java.util.ArrayList;
import java.util.List;

public class Groups {
	
	private static Groups sInstance;

	public static Groups getInstance() {
		if (sInstance == null) {
			sInstance = new Groups();
		}
		return sInstance;
	}
	
	public List<Group> getGroups() {
		return new ArrayList<Group>(mGroups);
	}
	
	public void addGroup(Group group) {
		mGroups.add(group);
		if (group.getId() >= mNextId) {
			mNextId = group.getId() + 1;
		}
	}
	
	public void removeGroup(Group group) {
		mGroups.remove(group);
	}
	
	public void removeAllGroups() {
		mGroups.clear();
		mNextId = 1;
	}
	
	public int getActiveGroupId() {
		return mActiveGroup.getId();
	}
	
	public Group getActiveGroup() {
		return mActiveGroup;
	}
	
	public void setActiveGroup(Group group) {
		mActiveGroup = group;
	}
	
	public String getActiveGroupSuffix() {
		int id = mActiveGroup.getId();
		if (id == 0) {
			return "";
		}
		else {
			return "" + id;
		}
	}
	
	public int getNextId() {
		return mNextId;
	}
	
	public void setNextId(int id) {
		mNextId = id;
	}
	
	private int mNextId = 1;
	
	private List<Group> mGroups;
	
	private Group mActiveGroup;
	
	private Groups() {
		mGroups = new ArrayList<Group>();
	}
}
