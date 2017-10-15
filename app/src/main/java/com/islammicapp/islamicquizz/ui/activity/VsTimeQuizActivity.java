package com.islammicapp.islamicquizz.ui.activity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.islammicapp.islamicquizz.ProgressWheel;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.base.SimpleActivity;
import com.islammicapp.islamicquizz.beans.PlayQuizQuestion;
import com.islammicapp.islamicquizz.beans.QuestionHandler;
import com.islammicapp.islamicquizz.utils.Constants;

import java.util.List;

import de.keyboardsurfer.android.widget.crouton.Crouton;

public class VsTimeQuizActivity extends SimpleActivity implements OnClickListener {

	private final Handler mHandler = new Handler();
	private Button btnQ1, btnQ2, btnQ3, btnQ4;
	private TextView txtQuestion, txtQuestionNO, textViewFalseQ,
			textViewCorrectQ, textViewRestQ;
	private int currentQuestion = 0;
	private QuestionHandler questionHandler;
	private List<PlayQuizQuestion> getAllGameQuestion;
	private int NBFalseQ = 0;
	private int NbRestFalseQ = 10;
	private ProgressWheel pw;
	private int nbImage = 0;
	private int nbCorrectEncien;
	private Activity ac;
	private SharedPreferences settings;
	private ImageView imageViewCinquente, imageViewJoker, imageViewLifePlus,
			imageViewJokerTime;
	private int niveau;
	private int nbCorrectQuestionPerLevel = 0;
	private MyCount timer;
	private final Runnable mUpdateUITimerTask = new Runnable() {
		public void run() {
			btnQ1.setBackgroundResource(R.drawable.button_blue);
			btnQ2.setBackgroundResource(R.drawable.button_blue);
			btnQ3.setBackgroundResource(R.drawable.button_blue);
			btnQ4.setBackgroundResource(R.drawable.button_blue);
			SetButtonClickable(true);
			NextAndReset();
		}
	};
	private MediaPlayer rightAnsware, wrongeAnsware;
	private AudioManager meng;
	private int volume;
	private Vibrator myVib;
	private boolean isSoundEffect;
	private boolean isVibration;


	@Override
	protected int getLayout() {
		return R.layout.activity_vs_time;
	}

	@Override
	protected void initEventAndData() {
		ac = this;
		InitWidget();
		InitSharedPref();

		Intent intent = getIntent();
		Bundle bundle = intent.getExtras();
		if (bundle != null) {
			niveau = bundle.getInt(Constants.bundleKeyQuranPlayWithLevel);
		}else
		{
			niveau = 1;
		}

		SetCurrentQuestionFromLevel(niveau);
		timer = new MyCount(240000, 1000);
		questionHandler = new QuestionHandler(getPackageName());
		getAllGameQuestion = questionHandler.getAllGameQuestion();

		NextQuestion();
		InitSoundAndVibes();
		StartTimer();
	}


	public void RemoveToast()
	{
		Crouton.cancelAllCroutons();
	}

	public void InitSharedPref() {
		settings = getSharedPreferences("preferences", 0);
		//niveau = settings.getInt("NiveauVsTime", 1);
		nbCorrectEncien = settings.getInt("CorrectVsTimeGenerale", 0);
	}

	public void InitWidget() {
		pw = (ProgressWheel) findViewById(R.id.pw_spinner);
		txtQuestionNO = (TextView) findViewById(R.id.txtQuestionNO);
		txtQuestion = (TextView) findViewById(R.id.txtQuestion);
		textViewFalseQ = (TextView) findViewById(R.id.textViewFalseQ);
		textViewCorrectQ = (TextView) findViewById(R.id.textViewCorrectQ);
		textViewRestQ = (TextView) findViewById(R.id.textViewRestQ);
		imageViewCinquente = (ImageView) findViewById(R.id.imageViewCinquente);
		imageViewCinquente.setOnClickListener(this);
		imageViewJoker = (ImageView) findViewById(R.id.imageViewJoker);
		imageViewJoker.setOnClickListener(this);
		imageViewLifePlus = (ImageView) findViewById(R.id.imageViewLifePlus);
		imageViewLifePlus.setOnClickListener(this);
		imageViewJokerTime = (ImageView) findViewById(R.id.imageViewJokerTime);
		imageViewJokerTime.setOnClickListener(this);
		btnQ1 = (Button) findViewById(R.id.btnQ1);
		btnQ1.setOnClickListener(this);
		btnQ2 = (Button) findViewById(R.id.btnQ2);
		btnQ2.setOnClickListener(this);
		btnQ3 = (Button) findViewById(R.id.btnQ3);
		btnQ3.setOnClickListener(this);
		btnQ4 = (Button) findViewById(R.id.btnQ4);
		btnQ4.setOnClickListener(this);
		imageViewCinquente.setVisibility(View.VISIBLE);
		imageViewCinquente.setEnabled(true);
		imageViewJoker.setVisibility(View.VISIBLE);
		imageViewJoker.setEnabled(true);
		NbRestFalseQ = 10;
		textViewFalseQ.setText(0 + "");
		textViewCorrectQ.setText(0 + "");
		textViewRestQ.setText(NbRestFalseQ + "");
	}
	
	public void InitSoundAndVibes() {
		isSoundEffect = settings.getBoolean(Constants.SOUND_EFFECT, true);
		isVibration = settings.getBoolean(Constants.VIBRATION, true);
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

	public void SetCurrentQuestionFromLevel(int key) {
		switch (key) {
		case 2:
			currentQuestion = 50;
			break;
		case 3:
			currentQuestion = 100;
			break;
		case 4:
			currentQuestion = 150;
			break;
		case 5:
			currentQuestion = 200;
			break;
		case 6:
			currentQuestion = 250;
			break;
		default:
			break;
		}
	}

	public void UnlockAchivmentForVsTimeActivity(int NBcorrectQ) {
		if (NBcorrectQ == 20 && niveau == 1)
			ShowAchivementToast(GetAchivmentNameWithScore(1),
					GetAchivementDrawableFromScore(1));
		if (NBcorrectQ == 20 && niveau == 2)
			ShowAchivementToast(GetAchivmentNameWithScore(2),
					GetAchivementDrawableFromScore(2));
		if (NBcorrectQ == 20 && niveau == 3)
			ShowAchivementToast(GetAchivmentNameWithScore(3),
					GetAchivementDrawableFromScore(3));
		if (NBcorrectQ == 20 && niveau == 4)
			ShowAchivementToast(GetAchivmentNameWithScore(4),
					GetAchivementDrawableFromScore(4));
		if (NBcorrectQ == 10 && niveau == 5)
			ShowAchivementToast(GetAchivmentNameWithScore(5),
					GetAchivementDrawableFromScore(5));
		if (NBcorrectQ == 20 && niveau == 5)
			ShowAchivementToast(GetAchivmentNameWithScore(6),
					GetAchivementDrawableFromScore(6));
		if (NBcorrectQ == 20 && niveau == 6)
			ShowAchivementToast(GetAchivmentNameWithScore(7),
					GetAchivementDrawableFromScore(7));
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

	public int GetAchivementDrawableFromScore(int score) {
		switch (score) {
		case 122:
			return R.drawable.time_122;
		case 1:
			return R.drawable.time_1;
		case 2:
			return R.drawable.time_20;
		case 3:
			return R.drawable.time_50;
		case 4:
			return R.drawable.time_100;
		case 5:
			return R.drawable.time_150;
		case 6:
			return R.drawable.time_200;
		case 7:
			return R.drawable.time_300;
		default:
			return R.drawable.time_20;
		}
	}

	public String GetAchivmentNameWithScore(int score) {
		switch (score) {
		case 1:
			return getString(R.string.AchivmentScore1);
		case 2:
			return getString(R.string.AchivmentScore20);
		case 3:
			return getString(R.string.AchivmentScore50);
		case 4:
			return getString(R.string.AchivmentScore100);
		case 5:
			return getString(R.string.AchivmentScore150);
		case 6:
			return getString(R.string.AchivmentScore200);
		case 7:
			return getString(R.string.AchivmentScore300);
		default:
			return "";
		}
	}

	public void NextQuestion() {
		pw.setTextColor(getResources().getColor(R.color.pwniv1));
		pw.setText("إسرع");
		btnQ1.setVisibility(View.VISIBLE);
		btnQ2.setVisibility(View.VISIBLE);
		btnQ3.setVisibility(View.VISIBLE);
		btnQ4.setVisibility(View.VISIBLE);
		if (NbRestFalseQ == 0) {
			UpdateQSharedPref();
			Gameover();
		} else {
			PlayQuizQuestion quiz = getAllGameQuestion.get(currentQuestion);
			txtQuestion.setText(quiz.getQuestion());
			btnQ1.setText(quiz.getOptions().get(0).trim().replace("\n", ""));
			btnQ2.setText(quiz.getOptions().get(1).trim().replace("\n", ""));
			btnQ3.setText(quiz.getOptions().get(2).trim().replace("\n", ""));
			btnQ4.setText(quiz.getOptions().get(3).trim().replace("\n", ""));
			currentQuestion++;
			txtQuestionNO.setText(currentQuestion + "/"
					+ getAllGameQuestion.size());
			UpdateQSharedPref();
		}
		SetGameLevel();
	}

	public void SetGameLevel() {
		if (nbCorrectQuestionPerLevel == 30) {
			ShowAchivementToast(getString(R.string.correctQuestionPack),
					GetAchivementDrawableFromScore(122));
			niveau++;
			SaveLevelShared(niveau);
			SaveNbCorrectAllGame();
			timer.start();
			timer.cancel();
			timer = null;
			WinGameActivty();
		}
	}

	public void WinGameActivty() {
		Intent quranintent = new Intent(getApplicationContext(),
				StarOrOverActivity.class);
		quranintent.putExtra("isOver", "win");
		quranintent.putExtra("isFrom", "time");
		startActivity(quranintent);
		finish();
	}

	public void UpdateQSharedPref() {
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt("NBcorrectQ", nbCorrectQuestionPerLevel);
		edit.putInt("NBFalseQ", NBFalseQ);
		edit.commit();
	}

	public void SaveNbCorrectAllGame() {
		SharedPreferences.Editor edit = settings.edit();
		int nbCorrectAllGame = nbCorrectQuestionPerLevel + nbCorrectEncien;
		edit.putInt("CorrectVsTimeGenerale", nbCorrectAllGame);
		edit.commit();
	}

	public void SaveLevelShared(int level) {
		SharedPreferences.Editor edit = settings.edit();
		edit.putInt("NiveauVsTime", level);
		edit.commit();
	}

	public void ShowJokerToast(String txt) {
		LayoutInflater inflater = getLayoutInflater();
		View layout = inflater.inflate(R.layout.toast_joker,
				(ViewGroup) findViewById(R.id.rootLayout));
		TextView text = (TextView) layout.findViewById(R.id.message);
		text.setText(txt);
		Crouton.show(this, layout);
	}

	public Boolean VerifQuestionForButton(String txtQ) {
		String trueQuestion = getAllGameQuestion.get(currentQuestion - 1)
				.getTrueAns().trim();

		if (txtQ.trim().equalsIgnoreCase(trueQuestion)) {
			return true;
		} else {
			return false;
		}
	}

	public boolean VerifQuestion(String txtQ) {
		String trueQuestion = getAllGameQuestion.get(currentQuestion - 1)
				.getTrueAns().trim();
		if (txtQ.trim().equalsIgnoreCase(trueQuestion)) {
			nbCorrectQuestionPerLevel++;
			textViewCorrectQ.setText(nbCorrectQuestionPerLevel + "/" + 30);
			UnlockAchivmentForVsTimeActivity(nbCorrectQuestionPerLevel);
			if (nbCorrectQuestionPerLevel == 25) {
				NbRestFalseQ = NbRestFalseQ + 5;
				textViewRestQ.setText(NbRestFalseQ + "");
				ShowInfoToast(getString(R.string.info4));
				imageViewCinquente.setVisibility(View.VISIBLE);
				imageViewCinquente.setEnabled(true);
			}
			return true;
		} else {
			NBFalseQ++;
			NbRestFalseQ--;
			if (NBFalseQ == 2 && niveau == 1) {
				ShowInfoToast(getString(R.string.info2));
			}
			if (NbRestFalseQ == 1 && niveau == 1) {
				ShowInfoToast(getString(R.string.info3));
			}
			textViewFalseQ.setText(NBFalseQ + "");
			textViewRestQ.setText(NbRestFalseQ + "");
			return false;
		}
	}

	public void ShowInfoToast(String txt) {
		LayoutInflater inflater = getLayoutInflater();
		View layout = inflater.inflate(R.layout.toast_info,
				(ViewGroup) findViewById(R.id.rootLayout));
		TextView text = (TextView) layout.findViewById(R.id.message);
		text.setText(txt);
		Crouton.show(this, layout);
	}

	public void NextAndReset() {
		NextQuestion();
	}

	public Button GetCorrectButton() {
		if (VerifQuestionForButton(btnQ1.getText().toString()))
			return btnQ1;
		else if (VerifQuestionForButton(btnQ2.getText().toString()))
			return btnQ2;
		else if (VerifQuestionForButton(btnQ3.getText().toString()))
			return btnQ3;
		else if (VerifQuestionForButton(btnQ4.getText().toString()))
			return btnQ4;
		else
			return null;
	}

	@Override
	public void onClick(View v) {
		RemoveToast();
		SetButtonClickable(false);
		switch (v.getId()) {
		case R.id.btnQ1:
			if (VerifQuestion(btnQ1.getText().toString())) {
				btnQ1.setBackgroundResource(R.drawable.button_green);
				rightSound();
			} else {
				btnQ1.setBackgroundResource(R.drawable.button_red);
				GetCorrectButton().setBackgroundResource(
						R.drawable.button_green);
				playWrongSound();
			}
			mHandler.postDelayed(mUpdateUITimerTask, 2 * 250);

			break;
		case R.id.btnQ2:
			if (VerifQuestion(btnQ2.getText().toString())) {
				btnQ2.setBackgroundResource(R.drawable.button_green);
				rightSound();
			} else {
				btnQ2.setBackgroundResource(R.drawable.button_red);
				GetCorrectButton().setBackgroundResource(
						R.drawable.button_green);
				playWrongSound();
			}
			mHandler.postDelayed(mUpdateUITimerTask, 2 * 250);
			break;
		case R.id.btnQ3:
			if (VerifQuestion(btnQ3.getText().toString())) {
				btnQ3.setBackgroundResource(R.drawable.button_green);
				rightSound();
			} else {
				btnQ3.setBackgroundResource(R.drawable.button_red);
				GetCorrectButton().setBackgroundResource(
						R.drawable.button_green);
				playWrongSound();
			}
			mHandler.postDelayed(mUpdateUITimerTask, 2 * 250);
			break;
		case R.id.btnQ4:
			if (VerifQuestion(btnQ4.getText().toString())) {
				btnQ4.setBackgroundResource(R.drawable.button_green);
				rightSound();
			} else {
				btnQ4.setBackgroundResource(R.drawable.button_red);
				GetCorrectButton().setBackgroundResource(
						R.drawable.button_green);
				playWrongSound();
			}
			mHandler.postDelayed(mUpdateUITimerTask, 2 * 250);
			break;
		case R.id.imageViewCinquente:
			JokerCinquente();
			ShowJokerToast(getString(R.string.joker50));
			SetButtonClickable(true);
			break;
		case R.id.imageViewJoker:
			JokerMoinUn();
			ShowJokerToast(getString(R.string.jokermoiun));
			SetButtonClickable(true);
			break;
		case R.id.imageViewLifePlus:
			NbRestFalseQ = NbRestFalseQ + 3;
			imageViewLifePlus.setVisibility(View.GONE);
			imageViewLifePlus.setEnabled(false);
			textViewRestQ.setText(NbRestFalseQ + "");
			ShowJokerToast(getString(R.string.jokerpluerror));
			SetButtonClickable(true);
			break;
		case R.id.imageViewJokerTime:
			NbRestFalseQ = NbRestFalseQ + 1;
			textViewRestQ.setText(NbRestFalseQ + "");
			imageViewJokerTime.setVisibility(View.GONE);
			imageViewJokerTime.setEnabled(false);
			ShowJokerToast(getString(R.string.jokerTime));
			SetButtonClickable(true);
		}
	}

	public void SetButtonClickable(Boolean isClickable) {
		btnQ1.setClickable(isClickable);
		btnQ2.setClickable(isClickable);
		btnQ3.setClickable(isClickable);
		btnQ4.setClickable(isClickable);
	}

	public void JokerMoinUn() {
		int randomNum;
		int nb = 0;
		if (btnQ1
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())) {
			nb = 1;
		}
		if (btnQ2
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())) {
			nb = 2;
		}
		if (btnQ3
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())
				&& nb < 2) {
			nb = 3;
		}
		if (btnQ4
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())
				&& nb < 2) {
			nb = 4;
		}
		while (true) {
			randomNum = 1 + (int) (Math.random() * 4);
			if (randomNum != nb) {
				SetBtnInvisible(false, randomNum);
				break;
			}
		}
		imageViewJoker.setVisibility(View.GONE);
		imageViewJoker.setEnabled(false);
	}

	public void SetBtnInvisible(boolean isVisible, int nb) {
		switch (nb) {
		case 1:
			if (isVisible)
				btnQ1.setVisibility(View.VISIBLE);
			else
				btnQ1.setVisibility(View.GONE);
			break;
		case 2:
			if (isVisible)
				btnQ2.setVisibility(View.VISIBLE);
			else
				btnQ2.setVisibility(View.GONE);
			break;
		case 3:
			if (isVisible)
				btnQ3.setVisibility(View.VISIBLE);
			else
				btnQ3.setVisibility(View.GONE);
			break;
		case 4:
			if (isVisible)
				btnQ4.setVisibility(View.VISIBLE);
			else
				btnQ4.setVisibility(View.GONE);
			break;
		}
	}

	public void JokerCinquente() {
		int nb = 0;
		if (!btnQ1
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())) {
			btnQ1.setVisibility(View.GONE);
			nb++;
		}
		if (!btnQ2
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())) {
			btnQ2.setVisibility(View.GONE);
			nb++;
		}
		if (!btnQ3
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())
				&& nb < 2) {
			btnQ3.setVisibility(View.GONE);
			nb++;
		}
		if (!btnQ4
				.getText()
				.toString()
				.equalsIgnoreCase(
						getAllGameQuestion.get(currentQuestion - 1)
								.getTrueAns())
				&& nb < 2) {
			btnQ4.setVisibility(View.GONE);
		}
		imageViewCinquente.setVisibility(View.GONE);
		imageViewCinquente.setEnabled(false);
	}

	@Override
	public void onBackPressed() {
		super.onBackPressed();
			UpdateQSharedPref();
			timer.cancel();
			timer = null;
			Intent quranintent = new Intent(getApplicationContext(),
					StarOrOverActivity.class);
			quranintent.putExtra("isOver", "quit");
			quranintent.putExtra("isFrom", "time");
			startActivity(quranintent);
			finish();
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

	public void Gameover() {
		timer.start();
		timer.cancel();
		timer = null;
		Intent quranintent = new Intent(getApplicationContext(),
				StarOrOverActivity.class);
		quranintent.putExtra("isOver", "over");
		quranintent.putExtra("isFrom", "time");
		startActivity(quranintent);
		finish();
	}

	public class MyCount extends CountDownTimer {
		public MyCount(long millisInFuture, long countDownInterval) {
			super(millisInFuture, countDownInterval);
		}

		@Override
		public void onFinish() {
			UpdateQSharedPref();
			SaveNbCorrectAllGame();
			Gameover();
		}

		@Override
		public void onTick(long millisUntilFinished) {
			nbImage++;
			if (millisUntilFinished < 2000) {
				pw.setTextColor(getResources().getColor(R.color.pwniv4));
				pw.setText("هياااااااا");
			}
			if (millisUntilFinished > 50000 && millisUntilFinished < 100000) {
				pw.setTextColor(getResources().getColor(R.color.pwniv3));
				pw.setText("هيا هيا");
			}
			if (millisUntilFinished > 100000 && millisUntilFinished < 200000) {
				pw.setTextColor(getResources().getColor(R.color.pwniv2));
				pw.setText("خطر");
			}
			if (millisUntilFinished > 200000) {
				pw.setTextColor(getResources().getColor(R.color.pwniv2));
				pw.setText("إسرع");
			}
			long roundedPorgress = Math.round(((float) nbImage * 1.5));
			pw.setProgress((int) roundedPorgress);
		}
	}

}
