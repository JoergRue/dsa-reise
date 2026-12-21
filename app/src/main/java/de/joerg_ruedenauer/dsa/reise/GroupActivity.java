package de.joerg_ruedenauer.dsa.reise;

import java.util.List;

import de.joerg_ruedenauer.dsa.reise.groups.Group;
import de.joerg_ruedenauer.dsa.reise.groups.GroupStorage;
import de.joerg_ruedenauer.dsa.reise.groups.Groups;
import dsa.suite.reise.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.SharedPreferences.Editor;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemClickListener;

public class GroupActivity extends Activity {
	
	private static final int ENTER_NEW_NAME = 51;
	private static final int ENTER_CHANGED_NAME = 52;
	private static final int REALLY_DELETE = 53;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        setContentView(R.layout.groups);
        
        GroupStorage.readGroups(getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE));
        
        addButton = (ImageButton)findViewById(R.id.addButton);
        addButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				addGroup();
			}
        });
        editButton = (ImageButton)findViewById(R.id.editButton);
        editButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				editGroup();
			}
        });
        deleteButton = (ImageButton)findViewById(R.id.deleteButton);
        deleteButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				deleteGroup();
			}
        });
        
		ListView listView = (ListView)findViewById(R.id.groupsList);
		listView.setOnItemClickListener(new OnItemClickListener() {
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				setActiveGroup(position);
				refreshGroupList();
			}
		});

		if (Groups.getInstance().getGroups().size() < 2) {
			deleteButton.setEnabled(false);
		}
		refreshGroupList();
    }
    
    private void addGroup() {
    	showDialog(ENTER_NEW_NAME);
    }
    
    private void editGroup() {
    	showDialog(ENTER_CHANGED_NAME);
    }
    
    private void deleteGroup() {
    	showDialog(REALLY_DELETE);
    }
    
    private void setActiveGroup(int position) {
    	List<Group> groups = Groups.getInstance().getGroups();
    	if (position < 0 || position >= groups.size())
    		return;
    	Group group = groups.get(position);
    	Group oldGroup = Groups.getInstance().getActiveGroup();
    	if (group != oldGroup) {
    		Groups.getInstance().setActiveGroup(group);
    		Editor editor = getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE).edit();
    		GroupStorage.storeGroups(editor);
    		editor.commit();
    	}
    }
    
    private Dialog createInputDialog(int title, EditText input, DialogInterface.OnClickListener onOkListener) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setView(input)
			   .setTitle(title)
			   .setPositiveButton(R.string.ok, onOkListener)
			   .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
			   });
		AlertDialog alert = builder.create();
		return alert;    	
    }
    
    protected Dialog onCreateDialog(int id) {
    	if (id == ENTER_NEW_NAME) {
    		final EditText input = new EditText(this);
    		return createInputDialog(R.string.new_group, input, new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					String name = input.getText().toString();
					doAddGroup(name);
				}
			});
    	}
    	else if (id == ENTER_CHANGED_NAME) {
    		final EditText input = new EditText(this);
    		return createInputDialog(R.string.change_group, input, new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					String name = input.getText().toString();
					doChangeGroup(name);
				}
			});
    	}
    	else if (id == REALLY_DELETE) {
    		AlertDialog.Builder builder = new AlertDialog.Builder(this);
    		builder.setMessage(R.string.reallyDeleteGroup)
    			.setPositiveButton(R.string.yes, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int id) {
						doDeleteGroup();
					}
    			})
    			.setNegativeButton(R.string.no, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int id) {
					}
    			});
    		AlertDialog alert = builder.create();
    		return alert;    		
    	}
    	return null;
    }
    
    private void doAddGroup(String name) {
    	if (name == null || name.length() == 0) {
    		Toast.makeText(getApplicationContext(), R.string.noEmptyName, Toast.LENGTH_SHORT).show();
    	}
    	else {
    		Group group = new Group(Groups.getInstance().getNextId(), name);
    		Groups.getInstance().addGroup(group);
    		Groups.getInstance().setActiveGroup(group);
    		Editor editor = getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE).edit();
    		GroupStorage.storeGroups(editor);
    		editor.commit();
    		refreshGroupList();
    		if (Groups.getInstance().getGroups().size() >= 2) {
    			deleteButton.setEnabled(true);
    		}
    	}
    }
    
    private void doChangeGroup(String name) {
    	if (name == null || name.length() == 0) {
    		Toast.makeText(getApplicationContext(), R.string.noEmptyName, Toast.LENGTH_SHORT).show();
    	}
    	else {
    		Group group = Groups.getInstance().getActiveGroup();
    		group.setName(name);
    		Editor editor = getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE).edit();
    		GroupStorage.storeGroups(editor);
    		editor.commit();
    		refreshGroupList();
    	}    	
    }
    
    private void doDeleteGroup() {
    	if (Groups.getInstance().getGroups().size() < 2) { 
    		return;
    	}
    	Group group = Groups.getInstance().getActiveGroup();
    	Groups.getInstance().removeGroup(group);
    	Groups.getInstance().setActiveGroup(Groups.getInstance().getGroups().get(0));
		Editor editor = getSharedPreferences(GroupStorage.PREFS_NAME, MODE_PRIVATE).edit();
		GroupStorage.storeGroups(editor);
		editor.commit();
		refreshGroupList();
		if (Groups.getInstance().getGroups().size() < 2) {
			deleteButton.setEnabled(false);
		}
    }
    
    private void refreshGroupList() {
    	List<Group> groups = Groups.getInstance().getGroups();
		int curPos = -1;
		int curId = Groups.getInstance().getActiveGroupId();
		String[] entries = new String[groups.size()];
		for (int i = 0; i < groups.size(); ++i) {
			entries[i] = groups.get(i).getName();
			if (groups.get(i).getId() == curId) {
				curPos = i;
				entries[i] += " " + getString(R.string.active);
			}
		}
		ListView listView = (ListView)findViewById(R.id.groupsList);
		listView.setAdapter(new ArrayAdapter<String>(this, R.layout.group_list_item, entries));
		if (curPos != -1)
		{
			listView.setSelection(curPos);
		}
    }
    
    private ImageButton addButton;
    private ImageButton editButton;
    private ImageButton deleteButton;
}
