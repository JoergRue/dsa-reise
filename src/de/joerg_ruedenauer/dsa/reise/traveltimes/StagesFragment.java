package de.joerg_ruedenauer.dsa.reise.traveltimes;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.SharedPreferences.Editor;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;

import java.util.Arrays;
import java.util.List;

import de.joerg_ruedenauer.dsa.reise.groups.Groups;
import dsa.suite.reise.R;

public class StagesFragment extends Fragment {
	
	public static final int REALLY_DELETE = 59;

    /** Called when the activity is first created. */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.stages, container);
        return view;
    }

    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        addButton = (ImageButton)getActivity().findViewById(R.id.stagesAddButton);
        addButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				addStage();
			}
        });
        editButton = (ImageButton)getActivity().findViewById(R.id.stagesEditButton);
        editButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				editStage();
			}
        });
        deleteButton = (ImageButton)getActivity().findViewById(R.id.stagesDeleteButton);
        deleteButton.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				deleteStage();
			}
        });
        
		ListView listView = (ListView)getActivity().findViewById(R.id.stagesList);
		listView.setOnItemClickListener(new OnItemClickListener() {
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				setActiveStage(position);
				refreshStagesList();
			}
		});

		if (Stages.getInstance().getStages().size() < 2) {
			deleteButton.setEnabled(false);
		}
		refreshStagesList();
    }

    private void getDistance() {
        Intent intent = new Intent(getActivity().getBaseContext(), DistancesActivity.class);
        intent.putExtra(DistancesActivity.MOVEMENT_TYPE,
                Stages.getInstance().getActiveStage().getTravelMode().ordinal());
        if (addStageAfterDialog) {
            intent.putExtra(DistancesActivity.START_POINT, Stages.getInstance().getActiveStage().getEnd());
        }
        else {
            intent.putExtra(DistancesActivity.START_POINT, Stages.getInstance().getActiveStage().getStart());
            intent.putExtra(DistancesActivity.END_POINT, Stages.getInstance().getActiveStage().getEnd());
            intent.putExtra(DistancesActivity.DISTANCE, Stages.getInstance().getActiveStage().getMiles());
        }
        startActivityForResult(intent, 0);
    }

    private boolean addStageAfterDialog = false;

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 0 && resultCode == Activity.RESULT_OK && data != null) {
            boolean hasStages = data.getBooleanExtra(DistancesActivity.HAS_STAGES, false);
            if (hasStages) {
                if (!addStageAfterDialog) {
                    Stages.getInstance().removeStage(Stages.getInstance().getActiveStage());
                }
                else {
                    addStageAfterDialog = false;
                }
                Object[] newStages = (Object[])data.getSerializableExtra(DistancesActivity.STAGES);
                for (int i = 0; i < newStages.length; ++i) {
                    Stages.getInstance().addStage((Stage)newStages[i]);
                }
                Stages.getInstance().setActiveStage((Stage)newStages[0]);
            }
            else {
                String firstPoint = data.getStringExtra(DistancesActivity.START_POINT);
                String secondPoint = data.getStringExtra(DistancesActivity.END_POINT);
                Stage stage = Stages.getInstance().getActiveStage();
                Distances distances = new Distances();
                int distance = data.getIntExtra(DistancesActivity.DISTANCE, 0);
                if (distance == 0) {
                    int firstPointIndex = Arrays.binarySearch(Distances.getPoints(stage.getTravelMode()), firstPoint);
                    int secondPointIndex = Arrays.binarySearch(Distances.getPoints(stage.getTravelMode()), secondPoint);
                    if (firstPointIndex >= 0 && secondPointIndex >= 0)
                        distance = distances.getMiles(stage.getTravelMode(), firstPointIndex, secondPointIndex);
                }
                if (addStageAfterDialog) {
                    Stage newStage = new Stage(Stages.getInstance().getNextId(), stage.getTravelMode(),
                            stage.getTerrain(), stage.getWayOrShip(), stage.getWeatherOrTool(),
                            firstPoint, secondPoint,
                            distance);
                    Stages.getInstance().addStage(newStage);
                    Stages.getInstance().setActiveStage(newStage);
                    addStageAfterDialog = false;
                } else {
                    stage.setStart(firstPoint);
                    stage.setEnd(secondPoint);
                    stage.setMiles(distance);
                }
            }
            SharedPreferences.Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
            StageStorage.storeStages(editor);
            updateTimesFragment();
            refreshStagesList();
            if (Stages.getInstance().getStages().size() < 2) {
                deleteButton.setEnabled(false);
            }
            else {
                deleteButton.setEnabled(true);
            }
        }
    }

    private void addStage() {
        addStageAfterDialog = true;
        getDistance();
    }
    
    private void editStage() {
        addStageAfterDialog = false;
        getDistance();
    }
    
    private void deleteStage() {
        getActivity().showDialog(REALLY_DELETE);
    }
    
    private void setActiveStage(int position) {
    	List<Stage> stages = Stages.getInstance().getStages();
    	if (position < 0 || position >= stages.size())
    		return;
    	Stage stage = stages.get(position);
    	Stage oldStage = Stages.getInstance().getActiveStage();
    	if (stage != oldStage) {
    		Stages.getInstance().setActiveStage(stage);
    		Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
    		StageStorage.storeStages(editor);
            updateTimesFragment();
    	}
    }
    
    public void doDeleteStage() {
    	if (Stages.getInstance().getStages().size() < 2) {
    		return;
    	}
    	Stage stage = Stages.getInstance().getActiveStage();
    	Stages.getInstance().removeStage(stage);
    	Stages.getInstance().setActiveStage(Stages.getInstance().getStages().get(0));
		Editor editor = getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE).edit();
		StageStorage.storeStages(editor);
        updateTimesFragment();
		refreshStagesList();
		if (Stages.getInstance().getStages().size() < 2) {
			deleteButton.setEnabled(false);
		}
    }
    
    private void refreshStagesList() {
    	List<Stage> stages = Stages.getInstance().getStages();
		int curPos = -1;
		int curId = Stages.getInstance().getActiveStageId();
		String[] entries = new String[stages.size()];
		for (int i = 0; i < stages.size(); ++i) {
			entries[i] = stages.get(i).toString();
			if (stages.get(i).getId() == curId) {
				curPos = i;
				entries[i] += " " + getString(R.string.active);
			}
		}
		ListView listView = (ListView)getActivity().findViewById(R.id.stagesList);
		listView.setAdapter(new ArrayAdapter<String>(getActivity(), R.layout.group_list_item, entries));
		if (curPos != -1)
		{
			listView.setSelection(curPos);
		}
    }

    private void updateTimesFragment() {
        Fragment fragment = getFragmentManager().findFragmentById(R.id.times_fragment);
        if (fragment != null) {
            ((TimesFragment)fragment).activeStageChanged();
        }
    }

    private int oldActiveGroupId = 0;

    public void onPause() {
        super.onPause();
        oldActiveGroupId = Groups.getInstance().getActiveGroupId();
    }

    public void onResume() {
        super.onResume();
        if (Groups.getInstance().getActiveGroupId() != oldActiveGroupId) {
            StageStorage.readStages(getActivity().getSharedPreferences(StageStorage.PREFS_NAME, Activity.MODE_PRIVATE),
                    getActivity().getPreferences(Activity.MODE_PRIVATE));
            refreshStagesList();
            if (Stages.getInstance().getStages().size() < 2) {
                deleteButton.setEnabled(false);
            }
            else {
                deleteButton.setEnabled(true);
            }
        }
    }

    private ImageButton addButton;
    private ImageButton editButton;
    private ImageButton deleteButton;
}
