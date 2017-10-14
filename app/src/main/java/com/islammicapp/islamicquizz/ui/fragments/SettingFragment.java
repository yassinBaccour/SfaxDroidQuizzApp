package com.islammicapp.islamicquizz.ui.fragments;

import com.islammicapp.islamicquizz.ui.activity.HomeActivity;
import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.ToggleButton;
import android.support.v4.app.Fragment;

public class SettingFragment extends Fragment implements OnClickListener {
	Listener mListener = null;
	private ToggleButton toggleSoundEffect,
			toggleVibration;
	private boolean isSoundEffect, isVibration;
	SharedPreferences settings;
	ImageView imageViewQuraGame;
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

		imageViewQuraGame = (ImageView) v.findViewById(R.id.imageViewQuraGame);
		imageViewQuraGame.setOnClickListener(new OnClickListener() {
			
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				RateApplication();
			}
		});
		
		return v;
	}
	
	public void RateApplication() {
		Intent marketIntent = new Intent(Intent.ACTION_VIEW,
				Uri.parse("market://details?id=com.coran.quizzzz"));
		marketIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
				| Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);
		startActivity(marketIntent);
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
