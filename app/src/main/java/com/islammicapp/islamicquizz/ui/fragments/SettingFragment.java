package com.islammicapp.islamicquizz.ui.fragments;

import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ToggleButton;

import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.base.SimpleFragment;
import com.islammicapp.islamicquizz.utils.Constants;

public class SettingFragment extends SimpleFragment implements OnClickListener {

    private Listener mListener = null;
    private ToggleButton toggleSoundEffect,
			toggleVibration;
	private boolean isSoundEffect, isVibration;
    private SharedPreferences settings;

	@Override
	public void onDestroyView() {
		mListener.SetButtonDesactived(false);
		super.onDestroyView();
	}

	@Override
	protected int getLayoutId() {
		return R.layout.fragment_setting;
	}

	@Override
	protected void initEventAndData() {
		mListener.SetButtonDesactived(true);
		settings = getActivity().getSharedPreferences(Constants.PREFS_NAME, 0);
		isSoundEffect = settings.getBoolean(
				Constants.SOUND_EFFECT, true);
		isVibration = settings.getBoolean(Constants.VIBRATION,
				true);
		toggleSoundEffect = (ToggleButton) mView.findViewById(R.id.toggleSoundEffect);
		toggleSoundEffect.setOnClickListener(this);
		toggleSoundEffect.setText(null);
		toggleSoundEffect.setChecked(isSoundEffect);
		toggleVibration = (ToggleButton) mView.findViewById(R.id.toggleVibration);
		toggleVibration.setOnClickListener(this);
		toggleVibration.setText(null);
		toggleVibration.setChecked(isVibration);
	}

	public void setListener(Listener l) {
		mListener = l;
	}

    public void onClick(View v) {
		Log.i("info", "Start");

		int clickedId = v.getId();
if (clickedId == R.id.toggleSoundEffect) {
			SharedPreferences.Editor editor = settings.edit();
			Log.i("info", "" + toggleSoundEffect.isChecked());
			editor.putBoolean(Constants.SOUND_EFFECT,
					toggleSoundEffect.isChecked());
			editor.commit();
} else if (clickedId == R.id.toggleVibration) {
			Log.i("info", "" + toggleVibration.isChecked());
			SharedPreferences.Editor editor = settings.edit();
			editor.putBoolean(Constants.VIBRATION,
					toggleVibration.isChecked());
			editor.commit();
}
	}
 

}
