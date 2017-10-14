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

import com.islammicapp.islamicquizz.ui.activity.HomeActivity;
import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;

public class TrueFalseGameFinishedDialogFragment extends Fragment implements OnClickListener {
	Listener mListener = null;

	private View view;
    public Activity c;
    private ImageView imageView;
    private TextView txtLevelHeading, txtLevelScore,txtLevelTotalScore;
    private SharedPreferences settings;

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
		view = inflater.inflate(R.layout.fragment_finished_true_false, container, false);
        txtLevelHeading = (TextView)view.findViewById(R.id.txtLevelHeading);
        txtLevelScore = (TextView)view.findViewById(R.id.txtLevelScore);
        imageView = (ImageView)view. findViewById(R.id.imageView);
        txtLevelTotalScore = (TextView)view.findViewById(R.id.txtLevelTotalScore);
        imageView.setOnClickListener(this);
        txtLevelScore.setText(settings.getInt("trueVSfalseCorrect", 0) + " نقطة ");
        if(settings.getString("isOver", "").equals("gamewin")){
            txtLevelHeading.setText("  " + getActivity().getResources().getString(R.string.win_true_false));
        }else{
            txtLevelHeading.setText("  " + getActivity().getResources().getString(R.string.not_completed_true_false));
        }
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
