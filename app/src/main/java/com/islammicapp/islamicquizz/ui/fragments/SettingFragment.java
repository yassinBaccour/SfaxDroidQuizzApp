package com.islammicapp.islamicquizz.ui.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ToggleButton;

import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.ui.activity.HomeActivity;

public class SettingFragment extends Fragment implements OnClickListener {

    private Listener mListener = null;
    private ToggleButton toggleSoundEffect,
			toggleVibration;
	private boolean isSoundEffect, isVibration;
    private SharedPreferences settings;
    private ImageView imageViewQuraGame;
    private View v;
	
	@Override
	public void onDestroyView() {
		mListener.SetButtonDesactived(false);
		super.onDestroyView();
	}
	public void setListener(Listener l) {
		mListener = l;
	}

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container,
		Bundle savedInstanceState) {
		mListener.SetButtonDesactived(true);
		v = inflater.inflate(R.layout.fragment_setting, container, false);
		settings = getActivity().getSharedPreferences(HomeActivity.PREFS_NAME, 0);

		isSoundEffect = settings.getBoolean(
				HomeActivity.SOUND_EFFECT, true);
		isVibration = settings.getBoolean(HomeActivity.VIBRATION,
				true);

		toggleSoundEffect = (ToggleButton) v.findViewById(R.id.toggleSoundEffect);
		toggleSoundEffect.setOnClickListener(this);
		toggleSoundEffect.setText(null);
		toggleSoundEffect.setChecked(isSoundEffect);

		toggleVibration = (ToggleButton) v.findViewById(R.id.toggleVibration);
		toggleVibration.setOnClickListener(this);
		toggleVibration.setText(null);
		toggleVibration.setChecked(isVibration);

		return v;
	}


    public void onClick(View v) {
		Log.i("info", "Start");

		switch (v.getId()) {
		case R.id.toggleSoundEffect:
			SharedPreferences.Editor editor = settings.edit();
			Log.i("info", "" + toggleSoundEffect.isChecked());
			editor = settings.edit();
			editor.putBoolean(HomeActivity.SOUND_EFFECT,
					toggleSoundEffect.isChecked());
			editor.commit();
			break;
		case R.id.toggleVibration:
			Log.i("info", "" + toggleVibration.isChecked());
			editor = settings.edit();
			editor.putBoolean(HomeActivity.VIBRATION,
					toggleVibration.isChecked());
			editor.commit();
			break;
		}
	}
 

}
