package com.islammicapp.islamicquizz.ui.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.base.SimpleFragment;
import com.islammicapp.islamicquizz.utils.Constants;

public class TrueFalseGameFinishedDialogFragment extends SimpleFragment implements OnClickListener {

    private Listener mListener = null;
    private ImageView imageView;
    private TextView txtLevelHeading, txtLevelScore,txtLevelTotalScore;
    private SharedPreferences settings;

	@Override
	public void onDestroyView() {
		mListener.SetButtonDesactived(false);
		super.onDestroyView();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_finished_true_false;
    }

    @Override
    protected void initEventAndData() {
        settings = getActivity().getSharedPreferences(Constants.PREFS_NAME, 0);
        txtLevelHeading = (TextView) mView.findViewById(R.id.txtLevelHeading);
        txtLevelScore = (TextView) mView.findViewById(R.id.txtLevelScore);
        imageView = (ImageView) mView.findViewById(R.id.imageView);
        txtLevelTotalScore = (TextView) mView.findViewById(R.id.txtLevelTotalScore);
        imageView.setOnClickListener(this);
        txtLevelScore.setText(settings.getInt("trueVSfalseCorrect", 0) + " نقطة ");
        if (settings.getString("isOver", "").equals("gamewin")) {
            txtLevelHeading.setText("  " + getActivity().getResources().getString(R.string.win_true_false));
        } else {
            txtLevelHeading.setText("  " + getActivity().getResources().getString(R.string.not_completed_true_false));
        }
    }

	public void setListener(Listener l) {
		mListener = l;
	}

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container,
		Bundle savedInstanceState) {
        getActivity().findViewById(R.id.linearLayout1).setVisibility(View.GONE);
		mListener.SetButtonDesactived(true);
        super.onCreateView(inflater, container, savedInstanceState);
        return mView;
    }

	public void onClick(View v) {
		int clickedId = v.getId();
if (clickedId == R.id.imageView) {
            getActivity().onBackPressed();
}
	}
}
