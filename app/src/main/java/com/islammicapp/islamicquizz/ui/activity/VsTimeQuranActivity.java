package com.islammicapp.islamicquizz.ui.activity;
import java.util.ArrayList;
import java.util.List;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.islammicapp.islamicquizz.ProgressWheel;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.ui.adapters.AdapterListeQuestion;
import com.islammicapp.islamicquizz.ui.adapters.AdapterListeQuestionOffline;
import com.islammicapp.islamicquizz.beans.GameType;
import com.islammicapp.islamicquizz.beans.QuestionReponse;
import com.islammicapp.islamicquizz.beans.ViewModel;
import com.islammicapp.islamicquizz.beans.WithTimer;
import com.islammicapp.islamicquizz.utils.Constants;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import de.keyboardsurfer.android.widget.crouton.Crouton;

public class VsTimeQuranActivity extends Activity {
	public int nbImage = 0;
	private TextView textViewFalseQ, textViewCorrectQ, textViewRestQ;
	public static ArrayList<ParseObject> listeQuestion;
	ProgressWheel processRound;
	public AdapterListeQuestion adapter;
	public AdapterListeQuestionOffline adapterOffline;
	public ListView maListViewPerso;
	public Activity activity;
	Activity ac;
	public ImageView imageViewLevel, imageViewAchiv, imageViewCorrectAllGame;
	public int NBcorrectQ = 0;
	public int NBFalseQ = 0;
	public int NbRestFalseQ = 5;
	public int NbCorrectQAllGQuran = 0;
	public int niveau;
	SharedPreferences settings;
	ParseQuery<ParseObject> lotsOfWins;
	List<ParseQuery<ParseObject>> queries;
	public Boolean IsWinOneLevel = false;
	public MyCount timer;
	private boolean isSoundEffect, isVibration;
	private MediaPlayer rightAnsware, wrongeAnsware;
	AudioManager meng;
	int volume;
	Vibrator myVib;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_quran);
		InitWidget();
		settings = getSharedPreferences(Constants.preferenceName, 0);
		timer = new MyCount(120000, 1000);
		ac = this;
		if (settings.getInt(Constants.settingKeyIsScoreSeven, 0) == 1) {
			SharedPreferences.Editor edit = settings.edit();
			edit.putInt(Constants.settingKeyIsScoreSeven, 3);
			edit.commit();
			NbRestFalseQ = 7;
		} else {
			NbRestFalseQ = 5;
		}
		NBcorrectQ = 0;
		NBFalseQ = 0;
		textViewFalseQ.setText(0 + "");
		textViewCorrectQ.setText(0 + "");
		textViewRestQ.setText(NbRestFalseQ + "");
		niveau = settings.getInt(Constants.settingKeyNiveauQuizzQuaran, 1);
		NbCorrectQAllGQuran = settings.getInt(Constants.settingKeyNbCorrectQAllGQuran, 1);
		int ifPlayWithLevel = 0;
		SetSessionDrawableOnOpen();
		SetAllGameDrawableOnOpen();
		Intent intent = getIntent();
		Bundle bundle = intent.getExtras();
		InitSoundAndVibes();
		if (bundle != null) {
			ifPlayWithLevel = bundle.getInt(Constants.bundleKeyQuranPlayWithLevel);
		}
		if (ifPlayWithLevel > 0) {
			niveau = ifPlayWithLevel;
			ChargementAvecPositionOffline(ifPlayWithLevel);
		} else {
			ChargementAvecPositionOffline(niveau);
		}
	}
	
	public void InitSoundAndVibes() {
		isSoundEffect = settings.getBoolean(HomeActivity.SOUND_EFFECT, true);
		isVibration = settings.getBoolean(HomeActivity.VIBRATION, true);
		if (isSoundEffect) {
			meng = (AudioManager) this.getSystemService(Context.AUDIO_SERVICE);
			volume = meng.getStreamVolume(AudioManager.STREAM_NOTIFICATION);
			wrongeAnsware = MediaPlayer.create(this, R.raw.wronge_ans);
			rightAnsware = MediaPlayer.create(this, R.raw.right_ans);
		}
		if (isVibration) {
			myVib = (Vibrator) this.getSystemService(this.VIBRATOR_SERVICE);
		}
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

	public void StartTimer() {
		timer.start();
	}

	public void UpdateLevelToParseUser(int level, int score) {
		ParseUser currentUser = ParseUser.getCurrentUser();
		if (currentUser != null) {
			currentUser.put("level", level);
			currentUser.put("score", score);
			currentUser.saveInBackground();
		}
	}

	public void StopTimer() {
		timer.start();
		timer.cancel();
		timer = null;
	}

	public void ChargementAvecPosition(int pos) {
		SetLevelBackground(pos);
		listeQuestion = new ArrayList<ParseObject>();
		listeQuestion.clear();
		lotsOfWins = ParseQuery.getQuery(Constants.parseTableQuizzz);
		queries = new ArrayList<ParseQuery<ParseObject>>();
		queries.add(lotsOfWins);
		ParseQuery<ParseObject> mainQuery = ParseQuery.or(queries);
		mainQuery.clearCachedResult();
		mainQuery.whereEqualTo("Level", pos);
		setProgressBarIndeterminateVisibility(true);
		mainQuery.findInBackground(new FindCallback<ParseObject>() {
			@Override
			public void done(List<ParseObject> results, ParseException e) {
				try {
					if (results != null && results.size() > 0)
					{
					ArrayList<ParseObject> objects = new ArrayList<ParseObject>();
					for (int i = 0; i < results.size(); i++) {
						objects.add(results.get(i));
					}
					adapter = new AdapterListeQuestion(ac,
							R.layout.colonne_quizz, objects);
					maListViewPerso.setAdapter(adapter);
					setProgressBarIndeterminateVisibility(false);
					StartTimer();
					}
				} catch (Exception e1)
				{
				}
			}
		});
	}

	public void ChargementAvecPositionOffline(int pos)
	{

		SetLevelBackground(pos);
		adapterOffline = new AdapterListeQuestionOffline(ac,
				R.layout.colonne_quizz, GetQuestionWithLevel(pos));
		maListViewPerso.setAdapter(adapterOffline);
		StartTimer();
	}

	public ArrayList<QuestionReponse> GetQuestionWithLevel(int pos)
	{
		ArrayList<QuestionReponse> LevelsQuestion = new ArrayList<QuestionReponse>();
		ArrayList<QuestionReponse> objects = ViewModel.Current.fileUtils.ParseJasonFile("quizzz.json", GameType.FourQuestion,
				WithTimer.WITH_TIMER);
		for (int i = 0; i < objects.size(); i++)
		{
			if (objects.get(i).getLevel() == pos)
				LevelsQuestion.add(objects.get(i));
		}
		return LevelsQuestion;
	}

	public void SetFalse() {
        RemoveToast();
		NBFalseQ++;
		if (NBFalseQ == 2 && niveau == 1) {
			ShowInfoToast(getString(R.string.info2));
		}
		if (NBFalseQ == 2 && niveau == 2) {
			ShowAchivementToast(getString(R.string.infoShareFb),
					R.drawable.ic_facebook_icon);
		}
		NbRestFalseQ--;
		if (NbRestFalseQ == 1 && niveau == 1) {
			ShowInfoToast(getString(R.string.info3));
		}
		textViewFalseQ.setText(NBFalseQ + "");
		textViewRestQ.setText(NbRestFalseQ + "");
		if (NbRestFalseQ == 0) {
			StopTimer();
			Gameover();
		}
	}

	public void SetCorrect() {
		RemoveToast();
		NBcorrectQ++;
		int nbCorrectQuestionAllGame = NbCorrectQAllGQuran
				+ NBcorrectQ;
		UnlockAchivmentBestSession(NBcorrectQ); // question correcte sans
		SetAllGameCorrectQuestionDrawableAndPref(nbCorrectQuestionAllGame);
		textViewCorrectQ.setText(NBcorrectQ + "");									// s'arrete
		if (NBcorrectQ == 3 && niveau == 1) {
			ShowInfoToast(getString(R.string.info1));
		}
		if (NBcorrectQ == 15) {
			IsWinOneLevel = true;
			niveau++;
			UpdateLevelToParseUser(niveau, nbCorrectQuestionAllGame);
			SaveLevelQuranToShared(niveau);
			UnlockAchivmentNiveau(niveau);
			UpdateQSharedPref();
			StopTimer();
			WinGameActivty();
		}
	}
	
	public void SaveLevelQuranToShared(int level)
	{
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt(Constants.settingKeyNiveauQuizzQuaran, level);
		switch (level) {
		case 2:
			edit.putInt("QuaranL2", 1);
			break;
		case 3:
			edit.putInt("QuaranL3", 1);
			break;
		case 4:
			edit.putInt("QuaranL4", 1);
			break;
		case 5:
			edit.putInt("QuaranL5", 1);
			break;
		case 6:
			edit.putInt("QuaranL6", 1);
			break;
		case 7:
			edit.putInt("QuaranL7", 1);
			break;
		case 8:
			edit.putInt(Constants.settingKeyIsWinQuran, 1);
			break;
		default:
			break;
		}
		edit.commit();
	}

	public void WinGameActivty() {
		Intent quranintent = new Intent(getApplicationContext(),
				StarOrOverActivity.class);
		quranintent.putExtra(Constants.isOver, Constants.winGameValue);
		quranintent.putExtra(Constants.isFrom, Constants.fromQuranActivity);
		if (IsWinOneLevel)
			quranintent.putExtra(Constants.isWinOneLevel, Constants.winGameValue);
		startActivity(quranintent);
		finish();
	}

	public void ShowAchivementToast(String txt, int drawableResource) {
		LayoutInflater inflater = getLayoutInflater();
		View layout = inflater.inflate(R.layout.toast_achivement,
				(ViewGroup) findViewById(R.id.rootLayout));
		TextView text = (TextView) layout.findViewById(R.id.message);
		text.setText(txt);
		LinearLayout img = (LinearLayout) layout.findViewById(R.id.imageToast);
		img.setBackgroundResource(drawableResource);
		Crouton.show(this, layout);
	}

	public void BestSessionPref(int value) {
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt(Constants.settingKeyBestSession, value);
		edit.commit();
	}

	public void AllGameCorrectQuestionPref(int value) {
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt(Constants.settingKeyBestCorrectAllGame, value);
		edit.commit();
	}

	public void SetAllGameCorrectQuestionDrawableAndPref(int value) {
		if (value > 130) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct10);
			AllGameCorrectQuestionPref(10);
		} else if (value > 120) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct9);
			AllGameCorrectQuestionPref(9);
		} else if (value > 100) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct8);
			AllGameCorrectQuestionPref(8);
		} else if (value > 80) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct7);
			AllGameCorrectQuestionPref(7);
		} else if (value > 60) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct6);
			AllGameCorrectQuestionPref(6);
		} else if (value > 50) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct5);
			AllGameCorrectQuestionPref(5);
		} else if (value > 40) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct4);
			AllGameCorrectQuestionPref(4);
		} else if (value > 20) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct3);
			AllGameCorrectQuestionPref(3);
		} else if (value > 10) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct2);
			AllGameCorrectQuestionPref(2);
		} else if (value > 5) {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct1);
			AllGameCorrectQuestionPref(1);
		} else {
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_no_correct);
		}
	}

	public void SetSessionDrawableOnOpen() {
		int bestSession = settings.getInt(Constants.settingKeyBestSession, 0);
		switch (bestSession) {
		case 1:
			imageViewAchiv.setImageResource(R.drawable.achivment_quran);
			break;
		case 2:
			imageViewAchiv.setImageResource(R.drawable.achivment_quran2);
			break;
		case 3:
			imageViewAchiv.setImageResource(R.drawable.achivment_quran3);
			break;
		case 4:
			imageViewAchiv.setImageResource(R.drawable.achivment_quran4);
			break;
		case 5:
			imageViewAchiv.setImageResource(R.drawable.achivment_quran5);
			break;
		}
	}

	public void SetAllGameDrawableOnOpen() {
		int correctAllGame = settings.getInt(Constants.settingKeyBestCorrectAllGame, 0);
		switch (correctAllGame) {
		case 1:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct1);
			break;
		case 2:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct2);
			break;
		case 3:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct3);
			break;
		case 4:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct4);
			break;
		case 5:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct5);
			break;
		case 6:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct6);
			break;
		case 7:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct7);
			break;
		case 8:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct8);
			break;
		case 9:
			imageViewCorrectAllGame
					.setImageResource(R.drawable.achivment_correct9);
			break;
		}
	}

	public void UnlockAchivmentBestSession(int score) {
		if (score == 10 && niveau == 1) {
			BestSessionPref(1);
			imageViewAchiv.setImageResource(R.drawable.achivment_quran);
			ShowAchivementToast(GetBestSessionName(1),
					GetBestSessionDrawable(1));
		}
		if (score == 10 && niveau == 2) {
			BestSessionPref(2);
			imageViewAchiv.setImageResource(R.drawable.achivment_quran2);
			ShowAchivementToast(GetBestSessionName(2),
					GetBestSessionDrawable(2));
		}
		if (score == 10 && niveau == 3) {
			BestSessionPref(3);
			imageViewAchiv.setImageResource(R.drawable.achivment_quran3);
			ShowAchivementToast(GetBestSessionName(3),
					GetBestSessionDrawable(3));
		}
		if (score == 10 && niveau == 6) {
			BestSessionPref(4);
			imageViewAchiv.setImageResource(R.drawable.achivment_quran4);
			ShowAchivementToast(GetBestSessionName(4),
					GetBestSessionDrawable(4));
		}
		if (score == 10 && niveau == 7) {
			BestSessionPref(5);
			imageViewAchiv.setImageResource(R.drawable.achivment_quran5);
			ShowAchivementToast(GetBestSessionName(5),
					GetBestSessionDrawable(5));
		}
	}

	public int GetBestSessionDrawable(int score) {
		switch (score) {
		case 1:
			return R.drawable.achivment_quran;
		case 2:
			return R.drawable.achivment_quran2;
		case 3:
			return R.drawable.achivment_quran3;
		case 4:
			return R.drawable.achivment_quran4;
		case 5:
			return R.drawable.achivment_quran5;
		default:
			return R.drawable.achivment_quran6;
		}
	}

	public String GetBestSessionName(int score) {
		switch (score) {
		case 1:
			return getString(R.string.BestSession1);
		case 2:
			return getString(R.string.BestSession2);
		case 3:
			return getString(R.string.BestSession3);
		case 4:
			return getString(R.string.BestSession4);
		case 5:
			return getString(R.string.BestSession5);
		default:
			return "";
		}
	}

	public void UnlockAchivmentNiveau(int niveau) {
		if (niveau == 1)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
		if (niveau == 2)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
		if (niveau == 3)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
		if (niveau == 4)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
		if (niveau == 5)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
		if (niveau == 6)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
		if (niveau == 7)
			ShowAchivementToast(GetLevelName(niveau), GetLevelDrawable(niveau));
	}

	public int GetLevelDrawable(int niveau) // fixme photo
	{
		switch (niveau) {
		case 1:
			return R.drawable.newlevel;
		case 2:
			return R.drawable.newlevel;
		case 3:
			return R.drawable.newlevel;
		case 4:
			return R.drawable.newlevel;
		case 5:
			return R.drawable.newlevel;
		case 6:
			return R.drawable.newlevel;
		case 7:
			return R.drawable.newlevel;
		default:
			return R.drawable.newlevel;
		}
	}

	public String GetLevelName(int score) {
		switch (score) {
		case 1:
			return getString(R.string.Level1);
		case 2:
			return getString(R.string.Level2);
		case 3:
			return getString(R.string.Level3);
		case 4:
			return getString(R.string.Level4);
		case 5:
			return getString(R.string.Level5);
		case 6:
			return getString(R.string.Level6);
		case 7:
			return getString(R.string.Level7);
		default:
			return "";
		}
	}

	public void Gameover() {
		UpdateQSharedPref();
		OpenBackActivityAndOver();
	}
	
	public void OpenBackActivityAndOver()
	{
		Intent quranintent = new Intent(getApplicationContext(),
				StarOrOverActivity.class);
		quranintent.putExtra(Constants.isOver, Constants.overGame);
		quranintent.putExtra(Constants.isFrom, Constants.fromQuranActivity);
		startActivity(quranintent);
		finish();
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
			UpdateQSharedPref();
			StopTimer();
			OpenStartOrOverQuitted();
	    	RemoveToast();
	}
	
	public void OpenStartOrOverQuitted()
	{
		Intent quranintent = new Intent(getApplicationContext(),
				StarOrOverActivity.class);
		quranintent.putExtra(Constants.isOver, Constants.quitGameValue);
		quranintent.putExtra(Constants.isFrom, Constants.fromQuranActivity);
		startActivity(quranintent);
		finish();
	}

	public void ShowInfoToast(String txt) {
		LayoutInflater inflater = getLayoutInflater();
		View layout = inflater.inflate(R.layout.toast_info,
				(ViewGroup) findViewById(R.id.rootLayout));
		TextView text = (TextView) layout.findViewById(R.id.message);
		text.setText(txt);
		Crouton.show(this, layout);
	}

	public void RemoveToast()
	{
		Crouton.cancelAllCroutons();
	}

	public void UpdateQSharedPref() {
		int nbCorrectAllGame = NbCorrectQAllGQuran + NBcorrectQ;
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt(Constants.settingKeyCorrectQQuarant, NBcorrectQ);
		edit.putInt(Constants.settingKeyFalseQQuran, NBFalseQ);
		edit.putInt(Constants.settingKeyNbCorrectQAllGQuran, nbCorrectAllGame); // All Game Correct question
		edit.commit();
	}

	@Override
	public void onResume() {
		super.onResume();
	}

	@Override
	public void onPause() {
		super.onPause();
	}

	@Override
	public void onDestroy() {
		super.onDestroy();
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
				processRound.setTextColor(getResources().getColor(
						R.color.pwniv4));
				processRound.setText("هياااااااا");
			}
			if (millisUntilFinished > 50000 && millisUntilFinished < 60000) {
				processRound.setTextColor(getResources().getColor(
						R.color.pwniv3));
				processRound.setText("هيا هيا");
			}
			if (millisUntilFinished > 60000 && millisUntilFinished < 90000) {
				processRound.setTextColor(getResources().getColor(
						R.color.pwniv2));
				processRound.setText("خطر");
			}
			if (millisUntilFinished > 90000) {
				processRound.setTextColor(getResources().getColor(
						R.color.pwniv2));
				processRound.setText("إسرع");
			}
			processRound.setProgress(nbImage * 3);
		}
	}

	public void SetLevelBackground(int pos) {
		switch (pos) {
		case 1:
			imageViewLevel.setImageResource(R.drawable.level);
			break;
		case 2:
			imageViewLevel.setImageResource(R.drawable.level2);
			break;
		case 3:
			imageViewLevel.setImageResource(R.drawable.level3);
			break;
		case 4:
			imageViewLevel.setImageResource(R.drawable.level4);
			break;
		case 5:
			imageViewLevel.setImageResource(R.drawable.level5);
			break;
		case 6:
			imageViewLevel.setImageResource(R.drawable.level6);
			break;
		case 7:
			imageViewLevel.setImageResource(R.drawable.level7);
			break;
		default:
			imageViewLevel.setImageResource(R.drawable.level);
			break;
		}
	}

	public void InitWidget() {
		maListViewPerso = (ListView) findViewById(R.id.listviewpersonelle);
		textViewFalseQ = (TextView) findViewById(R.id.textViewFalseQ);
		textViewCorrectQ = (TextView) findViewById(R.id.textViewCorrectQ);
		textViewRestQ = (TextView) findViewById(R.id.textViewRestQ);
		processRound = (ProgressWheel) findViewById(R.id.pw_spinner);
		imageViewLevel = (ImageView) findViewById(R.id.imageViewLevel);
		imageViewAchiv = (ImageView) findViewById(R.id.imageViewAchiv);
		imageViewCorrectAllGame = (ImageView) findViewById(R.id.imageViewCorrectAllGame);
	}

}
