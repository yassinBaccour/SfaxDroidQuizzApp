package com.islammicapp.islamicquizz.ui.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.beans.PlayQuizLevel;
import com.islammicapp.islamicquizz.ui.activity.HomeActivity;

import java.util.ArrayList;
import java.util.Collections;

public class VsNormalGameFragment extends Fragment implements OnClickListener {

    public static boolean inActivity = false;
    private static int levelNo = 1;
    private final Handler mHandler = new Handler();
    private SharedPreferences settings;
    private SharedPreferences.Editor editor;
    private boolean isSoundEffect;
    private boolean isVibration;
    private boolean isSoundOn = false;
    private int NO_OF_QUESTION = 10;
    private int totalScore = 0;
    private int score = 0;
    private int correctQuestion = 0;
    private int inCorrectQuestion = 0;
    private int quextionIndex = 0;
    private PlayQuizLevel level;
    private Button btnOpt1, btnOpt2, btnOpt3, btnOpt4;
    private TextView txtQuestion, txtScore, txtLevel, quizImage, txtTrueQuestion, txtFalseQuestion;
    private MediaPlayer rightAnsware, wrongeAnsware;
    private View v;
    private Listener mListener = null;
    private final Runnable mUpdateUITimerTask = new Runnable() {
        public void run() {
            btnOpt1.setBackgroundResource(R.drawable.button_blue);
            btnOpt2.setBackgroundResource(R.drawable.button_blue);
            btnOpt3.setBackgroundResource(R.drawable.button_blue);
            btnOpt4.setBackgroundResource(R.drawable.button_blue);
            nextQuizQuestion();
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        inActivity = true;
        v = inflater.inflate(R.layout.fragment_normal_game, container, false);
        settings = getActivity().getSharedPreferences(
                HomeActivity.PREFS_NAME, 0);
        InitWidget();
        InitAdmob();
        return v;
    }

    public void InitAdmob() {
    }

    void UpdateUi() {
        if (getActivity() == null)
            return;
        getActivity().findViewById(R.id.linearLayout1).setVisibility(View.GONE);
    }

    void SaveQuestionCompletedAndUnlockAchivement(int count_question_completed) {
        mListener.getGameData().setCountHowManyQuestionCompleted(
                count_question_completed);
        unlockhowManyQuestionCompleted(count_question_completed);
    }

    private void nextQuizQuestion() {
        if (inActivity) {
            int count_question_completed = mListener.getGameData()
                    .getCountHowManyQuestionCompleted();
            count_question_completed++;
            SaveQuestionCompletedAndUnlockAchivement(count_question_completed);
            //Fin Niveau
            if (quextionIndex >= NO_OF_QUESTION) {
                if (score == 100) {
                    mListener.unlockAchievement(R.string.achievement_perfectionist,
                            "Perfectionist");
                }
                if (score >= 1 && score < 50) {
                    mListener.unlockAchievement(R.string.achievement_sadness,
                            "Sadness");
                }
                mListener.updateLeaderboards(totalScore);
                int howManyTimesPlayQuiz = mListener.getGameData()
                        .getCountHowManyTimePlay();
                howManyTimesPlayQuiz++;
                unlockPlayTime(howManyTimesPlayQuiz);
                mListener.getGameData().setCountHowManyTimePlay(
                        howManyTimesPlayQuiz);
                count_question_completed = mListener.getGameData()
                        .getCountHowManyQuestionCompleted();
                count_question_completed--;
                mListener.getGameData().setCountHowManyQuestionCompleted(
                        count_question_completed);
                saveScore();
                blankAllValue();
                //DialogQuestionComplete DialogueGameOver = new DialogQuestionComplete(getActivity());
                //DialogueGameOver.show();
                mListener.ReturnToHomeActivityFromNormalGameAndDispalyPopUp();
                return;
            }

            btnOpt1.setClickable(true);
            btnOpt2.setClickable(true);
            btnOpt3.setClickable(true);
            btnOpt4.setClickable(true);

            btnOpt1.setTextColor(getResources().getColor(R.color.text_color));
            btnOpt2.setTextColor(getResources().getColor(R.color.text_color));
            btnOpt3.setTextColor(getResources().getColor(R.color.text_color));
            btnOpt4.setTextColor(getResources().getColor(R.color.text_color));

            //Chargement des question
            if (quextionIndex < level.getNoOfQuestion()) {
                int temp = quextionIndex;
                txtQuestion.setText("" + ++temp + "/" + NO_OF_QUESTION);
                String TextQ = level.getQuestion().get(quextionIndex)
                        .getQuestion();
                quizImage.setText(TextQ.replace("\n", "").trim());
                ArrayList<String> options = new ArrayList<String>();
                options.addAll(level.getQuestion().get(quextionIndex).getOptions());
                Collections.shuffle(options);
                btnOpt1.setText("" + options.get(0).trim());
                btnOpt2.setText("" + options.get(1).trim());
                btnOpt3.setText("" + options.get(2).trim());
                btnOpt4.setText("" + options.get(3).trim());
                Log.e("Rep", level.getQuestion().get(quextionIndex).getTrueAns().toString());
            } else {
                Log.d("rrr", "eurreur");
            }

        }
    }

    @Override
    public void onClick(View v) {

        if (quextionIndex < level.getNoOfQuestion()) {
            btnOpt1.setClickable(false);
            btnOpt2.setClickable(false);
            btnOpt3.setClickable(false);
            btnOpt4.setClickable(false);
            switch (v.getId()) {
                case R.id.btnOpt1:
                    if (btnOpt1
                            .getText()
                            .toString()
                            .trim()
                            .equalsIgnoreCase(
                                    level.getQuestion().get(quextionIndex)
                                            .getTrueAns().trim())) {
                        quextionIndex++;
                        AddScoreIfCorrect();
                        btnOpt1.setBackgroundResource(R.drawable.button_green);
                    } else {
                        btnOpt1.setBackgroundResource(R.drawable.button_red);
                        wrongeQuestion();
                        quextionIndex++;
                    }
                    break;
                case R.id.btnOpt2:
                    if (btnOpt2
                            .getText()
                            .toString()
                            .trim()
                            .equalsIgnoreCase(
                                    level.getQuestion().get(quextionIndex)
                                            .getTrueAns().trim())) {
                        quextionIndex++;
                        AddScoreIfCorrect();
                        btnOpt2.setBackgroundResource(R.drawable.button_green);
                    } else {
                        btnOpt2.setBackgroundResource(R.drawable.button_red);
                        wrongeQuestion();
                        quextionIndex++;
                    }
                    break;
                case R.id.btnOpt3:
                    if (btnOpt3
                            .getText()
                            .toString()
                            .trim()
                            .equalsIgnoreCase(
                                    level.getQuestion().get(quextionIndex)
                                            .getTrueAns().trim())) {
                        quextionIndex++;
                        AddScoreIfCorrect();
                        btnOpt3.setBackgroundResource(R.drawable.button_green);
                    } else {
                        btnOpt3.setBackgroundResource(R.drawable.button_red);
                        wrongeQuestion();
                        quextionIndex++;
                    }
                    break;
                case R.id.btnOpt4:
                    if (btnOpt4
                            .getText()
                            .toString()
                            .trim()
                            .equalsIgnoreCase(
                                    level.getQuestion().get(quextionIndex)
                                            .getTrueAns().trim())) {
                        quextionIndex++;
                        AddScoreIfCorrect();
                        btnOpt4.setBackgroundResource(R.drawable.button_green);
                    } else {
                        btnOpt4.setBackgroundResource(R.drawable.button_red);
                        wrongeQuestion();
                        quextionIndex++;
                    }
                    break;
            }
        } else {
            mHandler.postDelayed(mUpdateUITimerTask, 2 * 10);
        }
        mHandler.postDelayed(mUpdateUITimerTask, 2 * 250);
        txtScore.setText("" + totalScore);
    }

    private void AddScoreIfCorrect() {
        rightSound();
        correctQuestion++;
        txtTrueQuestion.setText(" " + correctQuestion + " ");
        totalScore = totalScore + 10;
        score = score + 10;
        txtScore.setText(" " + totalScore + " ");
        int rightAns = mListener.getGameData()
                .getCountHowManyRightAnswareQuestion();
        rightAns++;
        unlockGoodAnswareAchivement(rightAns);
        mListener.getGameData().setCountHowManyRightAnswareQuestion(rightAns);
        mListener.getGameData().setTotalScore(totalScore);
        mListener.getGameData().saveDataLocal(settings);
    }

    private void wrongeQuestion() {
        playWrongSound();
        saveScore();
        inCorrectQuestion++;
        totalScore = totalScore - 3;
        score = score - 3;
        txtFalseQuestion.setText(" " + inCorrectQuestion + " ");

        if (btnOpt1
                .getText()
                .toString()
                .equalsIgnoreCase(
                        level.getQuestion().get(quextionIndex).getTrueAns())) {
            btnOpt1.setBackgroundResource(R.drawable.button_green);
        }
        if (btnOpt2
                .getText()
                .toString()
                .equalsIgnoreCase(
                        level.getQuestion().get(quextionIndex).getTrueAns())) {
            btnOpt2.setBackgroundResource(R.drawable.button_green);
        }
        if (btnOpt3
                .getText()
                .toString()
                .equalsIgnoreCase(
                        level.getQuestion().get(quextionIndex).getTrueAns())) {
            btnOpt3.setBackgroundResource(R.drawable.button_green);
        }
        if (btnOpt4
                .getText()
                .toString()
                .equalsIgnoreCase(
                        level.getQuestion().get(quextionIndex).getTrueAns())) {
            btnOpt4.setBackgroundResource(R.drawable.button_green);
        }

        if (totalScore < 0) {
            totalScore = 0;
        }
    }

    private void saveScore() {
        editor = settings.edit();
        mListener.getGameData().setTotalScore(totalScore);
        editor.putInt(HomeActivity.LAST_LEVEL_SCORE, score);
        if (correctQuestion >= 7) {
            unlockLevelCompletedAchivement(levelNo);
            levelNo++;
            editor.putBoolean(HomeActivity.IS_LAST_LEVEL_COMPLETED,
                    true);
            mListener.getGameData().setLevelCompleted(levelNo);
            mListener.updateNormalGameScore(levelNo);
        } else {
            editor.putBoolean(HomeActivity.IS_LAST_LEVEL_COMPLETED,
                    false);
        }
        mListener.getGameData().saveDataLocal(settings);
        editor.commit();
    }

    public void rightSound() {
        if (isSoundEffect) {
            AudioManager meng = (AudioManager) getActivity().getSystemService(
                    Context.AUDIO_SERVICE);
            int volume = meng.getStreamVolume(AudioManager.STREAM_NOTIFICATION);

            if (volume != 0) {
                if (rightAnsware == null)
                    rightAnsware = MediaPlayer.create(getActivity(),
                            R.raw.right_ans);
                if (rightAnsware != null)
                    rightAnsware.start();
            }
        }
    }

    private void playWrongSound() {
        if (isSoundEffect) {
            AudioManager meng = (AudioManager) getActivity().getSystemService(
                    Context.AUDIO_SERVICE);
            int volume = meng.getStreamVolume(AudioManager.STREAM_NOTIFICATION);

            if (volume != 0) {
                if (wrongeAnsware == null)
                    wrongeAnsware = MediaPlayer.create(getActivity(),
                            R.raw.wronge_ans);
                if (wrongeAnsware != null)
                    wrongeAnsware.start();
            }
        }
        if (isVibration) {
            Vibrator myVib = (Vibrator) getActivity().getSystemService(
                    getActivity().VIBRATOR_SERVICE);
            myVib.vibrate(200);
        }
    }

    private void InitWidget() {
        isSoundOn = settings.getBoolean("silentMode", true);
        levelNo = mListener.getGameData().getLevelCompleted();
        txtQuestion = (TextView) v.findViewById(R.id.txt_question);
        txtLevel = (TextView) v.findViewById(R.id.txtLevel);
        txtLevel.setText(levelNo + "");
        btnOpt1 = (Button) v.findViewById(R.id.btnOpt1);
        btnOpt1.setOnClickListener(this);
        btnOpt2 = (Button) v.findViewById(R.id.btnOpt2);
        btnOpt2.setOnClickListener(this);
        btnOpt3 = (Button) v.findViewById(R.id.btnOpt3);
        btnOpt3.setOnClickListener(this);
        btnOpt4 = (Button) v.findViewById(R.id.btnOpt4);
        btnOpt4.setOnClickListener(this);
        btnOpt1.setBackgroundResource(R.drawable.button_blue);
        btnOpt2.setBackgroundResource(R.drawable.button_blue);
        btnOpt3.setBackgroundResource(R.drawable.button_blue);
        btnOpt4.setBackgroundResource(R.drawable.button_blue);
        txtTrueQuestion = (TextView) v.findViewById(R.id.txtTrueQuestion);
        txtTrueQuestion.setText("0");
        txtFalseQuestion = (TextView) v.findViewById(R.id.txtFalseQuestion);
        txtFalseQuestion.setText("0");
        quizImage = (TextView) v.findViewById(R.id.imgQuiz);
        isSoundEffect = settings.getBoolean(
                HomeActivity.SOUND_EFFECT, true);
        isVibration = settings.getBoolean(HomeActivity.VIBRATION,
                true);
        totalScore = mListener.getGameData().getTotalScore();
        txtScore = (TextView) v.findViewById(R.id.txtScore);
        txtScore.setText("" + totalScore);
        level = new PlayQuizLevel(levelNo, NO_OF_QUESTION, getActivity());
        if (level.getLevelNo() < 16) {
            level.setQuestionRendomFromDatabase();
            nextQuizQuestion();
        }else
        {
            btnOpt1.setVisibility(View.GONE);
            btnOpt2.setVisibility(View.GONE);
            btnOpt3.setVisibility(View.GONE);
            btnOpt4.setVisibility(View.GONE);
            quizImage.setText(getString(R.string.gamefinished));
        }
    }

    public void blankAllValue() {
        quextionIndex = 0;
        isSoundEffect = false;
        isVibration = false;
        totalScore = 0;
        score = 0;
        correctQuestion = 0;
        inCorrectQuestion = 0;
    }

    private void unlockLevelCompletedAchivement(int levelNo) {
        if (levelNo >= 1 && levelNo <= 2) {
            mListener
                    .unlockAchievement(R.string.achievement_started, "Started");
        }
        if (levelNo >= 10 && levelNo <= 11) {
            mListener.unlockAchievement(R.string.achievement_right_track,
                    "Right Track");
        }
        if (levelNo >= 20 && levelNo <= 21) {
            mListener.unlockAchievement(R.string.achievement_good_in_gk,
                    "Good in GK");
        }
        if (levelNo >= 50 && levelNo <= 51) {
            mListener.unlockAchievement(R.string.achievement_master_in_gk,
                    "Master in GK");
        }
        if (levelNo >= 100 && levelNo <= 101) {
            mListener.unlockAchievement(R.string.achievement_expert_in_gk,
                    "Expert in GK");
        }

    }

    private void unlockPlayTime(int playTime) {
        if (playTime >= 2 && playTime <= 3) {
            mListener.unlockAchievement(R.string.achievement_good_luck,
                    "Good Luck");
        }
        if (playTime >= 50 && playTime <= 51) {
            mListener.unlockAchievement(R.string.achievement_fifty, "Fifty");
        }
        if (playTime >= 100 && playTime <= 101) {
            mListener
                    .unlockAchievement(R.string.achievement_hundred, "Hundred");
        }
        if (playTime >= 500 && playTime <= 501) {
            mListener.unlockAchievement(R.string.achievement_no_higher,
                    "No Higher");
        }
    }

    private void unlockhowManyQuestionCompleted(int count_question_completed) {
        if (count_question_completed > 50 && count_question_completed < 55) {
            mListener.unlockAchievement(R.string.achievement_fifty_qustions,
                    "fifty qustions");
        }
        if (count_question_completed > 100 && count_question_completed < 105) {
            mListener.unlockAchievement(R.string.achievement_century_qustions,
                    "century qustions");
        }
        if (count_question_completed > 1000 && count_question_completed < 1005) {
            mListener.unlockAchievement(
                    R.string.achievement_sustained_questions,
                    "sustained questions");
        }
    }

    private void unlockGoodAnswareAchivement(int totalGoodAnsware) {
        if (totalGoodAnsware >= 50 && totalGoodAnsware <= 52) {
            mListener.unlockAchievement(R.string.achievement_fifly_good_answer,
                    "Fifty Good Asware");
        }
        if (totalGoodAnsware >= 300 && totalGoodAnsware <= 301) {
            mListener.unlockAchievement(R.string.achievement_batter_and_batter,
                    "Batter and Batter");
        }
        if (totalGoodAnsware >= 500 && totalGoodAnsware <= 501) {
            mListener.unlockAchievement(R.string.achievement_cool, "Cool");
        }
        if (totalGoodAnsware >= 700 && totalGoodAnsware <= 701) {
            mListener.unlockAchievement(R.string.achievement_very_good,
                    "Very Good");
        }
        if (totalGoodAnsware >= 1000 && totalGoodAnsware <= 1001) {
            mListener.unlockAchievement(R.string.achievement_fentastic,
                    "Fentastic");
        }
        if (totalGoodAnsware >= 1200 && totalGoodAnsware <= 1201) {
            mListener.unlockAchievement(R.string.achievement_phenomenal,
                    "Phenomenal");
        }
        if (totalGoodAnsware >= 1500 && totalGoodAnsware <= 1501) {
            mListener
                    .unlockAchievement(R.string.achievement_perfect, "Perfect");
        }
    }

    public void setListener(Listener l) {
        mListener = l;
    }

    @Override
    public void onStart() {
        super.onStart();
        UpdateUi();
    }


    @Override
    public void onResume() {
        super.onResume();
        UpdateUi();

    }

    @Override
    public void onPause() {
        // Pause the AdView.

        super.onPause();
    }

    @Override
    public void onDestroy() {
        // Destroy the AdView.

        super.onDestroy();
    }

}
