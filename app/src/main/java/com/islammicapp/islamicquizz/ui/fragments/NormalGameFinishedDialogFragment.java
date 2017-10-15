package com.islammicapp.islamicquizz.ui.fragments;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.ui.activity.HomeActivity;

public class NormalGameFinishedDialogFragment extends Fragment implements OnClickListener {

    private Listener mListener = null;
    private View view;
    private Activity c;
    private ImageView imageView;
    private TextView txtLevelHeading, txtLevelScore,txtLevelTotalScore, textViewNextLevel1, textViewNextLevel2;
    private SharedPreferences settings;
    private int levelNo = 1;
    private int lastLevelScore = 0;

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
        getActivity().findViewById(R.id.linearLayout1).setVisibility(View.GONE);
        settings = getActivity().getSharedPreferences(HomeActivity.PREFS_NAME, 0);
		mListener.SetButtonDesactived(true);
		view = inflater.inflate(R.layout.fragment_finished_dialog, container, false);

        txtLevelHeading = (TextView)view.findViewById(R.id.txtLevelHeading);
        txtLevelScore = (TextView)view.findViewById(R.id.txtLevelScore);
        imageView = (ImageView)view. findViewById(R.id.imageView);
        txtLevelTotalScore = (TextView)view.findViewById(R.id.txtLevelTotalScore);
        textViewNextLevel1 = (TextView)view.findViewById(R.id.textViewNextLevel1);
        textViewNextLevel2= (TextView)view.findViewById(R.id.textViewNextLevel2);

        imageView.setOnClickListener(this);
        int totalScore = settings.getInt(HomeActivity.TOTAL_SCORE, 0);
        txtLevelScore.setText(totalScore + " نقطة ");
        lastLevelScore = settings.getInt(HomeActivity.LAST_LEVEL_SCORE, 0);
        txtLevelTotalScore.setText(lastLevelScore + " نقطة ");
        boolean islevelcomplted = settings.getBoolean(HomeActivity.IS_LAST_LEVEL_COMPLETED, false);
        levelNo = settings.getInt(HomeActivity.LEVEL_COMPLETED, 1);
        if(islevelcomplted){
            levelNo--;
            txtLevelHeading.setText("  " + getActivity().getResources().getString(R.string.finished));
            textViewNextLevel1.setVisibility(View.VISIBLE);
            textViewNextLevel2.setVisibility(View.VISIBLE);
        }else{
            txtLevelHeading.setText("  " + getActivity().getResources().getString(R.string.not_completed));
            textViewNextLevel1.setVisibility(View.GONE);
            textViewNextLevel2.setVisibility(View.GONE);
        }
		settings = getActivity().getSharedPreferences(HomeActivity.PREFS_NAME, 0);
		return view;
	}

	public void onClick(View v) {
		switch (v.getId()) {
		case R.id.imageView:
            getActivity().onBackPressed();
			break;
		}
	}
}
