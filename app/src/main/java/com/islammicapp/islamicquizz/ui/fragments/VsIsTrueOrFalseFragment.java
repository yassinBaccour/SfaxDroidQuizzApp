package com.islammicapp.islamicquizz.ui.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;

import com.islammicapp.islamicquizz.ui.activity.HomeActivity;
import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.ProgressWheel;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.ui.adapters.AdapterTrueFalseGame;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;

import java.util.ArrayList;
import java.util.List;

import de.keyboardsurfer.android.widget.crouton.Crouton;

public class VsIsTrueOrFalseFragment extends Fragment {
	String parseTableName = "truefalse";
	private TextView textViewCorrectQ, textViewRestQ;
	public int NBcorrectQ = 0;
	public int NbRestFalseQ = 10;
	public MyCount timer;
	public int nbImage = 0;
	SharedPreferences settings;
	ProgressWheel processRound;
	List<ParseQuery<ParseObject>> queries;
	public ListView maListViewPerso;
	public AdapterTrueFalseGame adapter;
	private MediaPlayer rightAnsware, wrongeAnsware;
	AudioManager meng;
	int volume;
	Vibrator myVib;
	private boolean isSoundEffect;
	private boolean isVibration;
	public int nbCorrectQuestionToWinTrueFalse = 100;
	private View view;
	Listener mListener = null;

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
		super.onCreate(savedInstanceState);
		mListener.SetButtonDesactived(true);
		view = inflater.inflate(R.layout.fragment_is_true_or_false, container, false);
		settings = getActivity().getSharedPreferences(HomeActivity.PREFS_NAME, 0);
		timer = new MyCount(120000, 1000);
		InitWidget(view);
		InitSoundAndVibes();
		ChargementAvecPosition();
		return view;
	}

	public void InitSoundAndVibes() {
		isSoundEffect = settings.getBoolean(HomeActivity.SOUND_EFFECT, true);
		isVibration = settings.getBoolean(HomeActivity.VIBRATION, true);
		if (isSoundEffect) {
			meng = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
			volume = meng.getStreamVolume(AudioManager.STREAM_NOTIFICATION);
			wrongeAnsware = MediaPlayer.create(getActivity(), R.raw.wronge_ans);
			rightAnsware = MediaPlayer.create(getActivity(), R.raw.right_ans);
		}
		if (isVibration) {
			myVib = (Vibrator) getActivity().getSystemService(getActivity().VIBRATOR_SERVICE);
		}
	}

	public void InitWidget(View v) {
		processRound = (ProgressWheel) v.findViewById(R.id.pw_spinner);
		maListViewPerso = (ListView) v.findViewById(R.id.listviewpersonelle);
		textViewCorrectQ = (TextView) v.findViewById(R.id.textViewCorrectQ);
		textViewRestQ = (TextView) v.findViewById(R.id.textViewFalseQ);
		NbRestFalseQ = 10;
		textViewCorrectQ.setText(0 + "");
		textViewRestQ.setText(NbRestFalseQ + "");
	}

	public void StartTimer() {
		timer.start();
	}

	public void StopTimer() {
        nbImage = 0;
        NBcorrectQ = 0;
        NbRestFalseQ = 0;
		processRound.setProgress(0);
		processRound.resetCount();
		timer.start();
		timer.cancel();
		timer = null;
	}

	public void ChargementAvecPosition() {
		queries = new ArrayList<ParseQuery<ParseObject>>();
		queries.add(ParseQuery.getQuery(parseTableName));
		ParseQuery<ParseObject> mainQuery = ParseQuery.or(queries);
		mainQuery.clearCachedResult();
		mainQuery.findInBackground(new FindCallback<ParseObject>() {
			@Override
			public void done(List<ParseObject> results, ParseException e) {
				try {
					ArrayList<ParseObject> objects = new ArrayList<ParseObject>();
					if (results != null && results.size() > 0) {
						for (int i = 0; i < results.size(); i++) {
							objects.add(results.get(i));
						}
						if (objects != null && objects.size() > 0) {
							adapter = new AdapterTrueFalseGame(
									getActivity(),
									R.layout.colonne_true_false, objects);
							maListViewPerso.setAdapter(adapter);
							StartTimer();
						}
					}
				} catch (Exception e1) {
				}
			}
		});
	}

	public void SetFalse() {
		Crouton.cancelAllCroutons();
		NbRestFalseQ--;
		textViewRestQ.setText(NbRestFalseQ + "");
		playWrongSound();
		if (NbRestFalseQ == 0) {
			UpdateQSharedPref();
			StopTimer();
			Gameover();
		}
	}


	public void SetCorrect() {
		Crouton.cancelAllCroutons();
		NBcorrectQ++;
		textViewCorrectQ.setText(NBcorrectQ + "");
		rightSound();
		if (NBcorrectQ == nbCorrectQuestionToWinTrueFalse) {
			UpdateQSharedPref();
			StopTimer();
			//gamewin;
			mListener.ReturnToHomeActivityFromTrueAndFalseGameAndDispalyPopUp();
		}
        unlockLevelCompletedAchivement(NBcorrectQ);
	}

	public void UpdateQSharedPref() {
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt("trueVSfalseCorrect", NBcorrectQ);
		edit.commit();
	}

	public void playWrongSound() {
		if (isSoundEffect && volume != 0 && wrongeAnsware != null)
					wrongeAnsware.start();
		if (isVibration)
			myVib.vibrate(200);
	}

	public void rightSound() {
		if (isSoundEffect && volume != 0 && rightAnsware != null)
					rightAnsware.start();
	}

	public void Gameover() {
		NbRestFalseQ = 10;
		NBcorrectQ = 0;
		textViewRestQ.setText(NbRestFalseQ + "");
		textViewCorrectQ.setText(NBcorrectQ + "");
		//gameover
		mListener.ReturnToHomeActivityFromTrueAndFalseGameAndDispalyPopUp();
	}

	public class MyCount extends CountDownTimer {
		public MyCount(long millisInFuture, long countDownInterval) {
			super(millisInFuture, countDownInterval);
		}

		@Override
		public void onFinish() {
			UpdateQSharedPref();
			StopTimer();
			Gameover();
		}

		@Override
		public void onTick(long millisUntilFinished) {
			nbImage++;
			if (millisUntilFinished < 2000) {
			}
			if (millisUntilFinished > 50000 && millisUntilFinished < 60000) {
			}
			if (millisUntilFinished > 60000 && millisUntilFinished < 90000) {
			}
			if (millisUntilFinished > 90000) {
			}
			processRound.setProgress(nbImage * 3);
		}
	}

    private void unlockLevelCompletedAchivement(int score)
    {
        if (score == 5) {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_1, "True Flase Level 1");
        }
        if (score == 10)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_2, "True Flase Level 2");
        }
        if (score == 20)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_3, "True False Level 3");
        }
        if (score == 25)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_4, "True False Level 4");
        }
        if (score == 30)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_5, "True False Level 5");
        }
        if (score == 50)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_6, "True False Level 6");
        }
        if (score == 80)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_7, "True False Level 7");
        }
        if (score == 90)
        {
            mListener
                    .unlockAchievement(R.string.achievement_true_false_level_8, "True False Level 8");
        }
    }
}
