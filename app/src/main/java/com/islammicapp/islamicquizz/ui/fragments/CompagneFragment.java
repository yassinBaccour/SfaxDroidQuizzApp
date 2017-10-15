package com.islammicapp.islamicquizz.ui.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Vibrator;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.beans.Compagne;
import com.islammicapp.islamicquizz.beans.GameLevel;
import com.islammicapp.islamicquizz.beans.GameType;
import com.islammicapp.islamicquizz.beans.QuestionReponse;
import com.islammicapp.islamicquizz.ui.activity.HomeActivity;

import java.util.List;

import co.mobiwise.library.ProgressLayout;

/**
 * Created by yassin baccour on 26/07/2016.
 */
public class CompagneFragment extends Fragment implements View.OnClickListener {

    private View v;
    private boolean isSoundOn = false;
    private SharedPreferences settings;
    private boolean isSoundEffect;
    private boolean isVibration;
    private MediaPlayer rightAnsware, wrongeAnsware;
    private TextView txtQuestion;
    private ProgressLayout progressLayout;
    private Button btnOpt1, btnOpt2, btnOpt3, btnOpt4;
    private int CurrentLevel = 1;
    private GameLevel CurrentGameLevel;
    private List<QuestionReponse> ListeQ;
    private int CurrentQuestion = 1;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        settings = getActivity().getSharedPreferences(
                HomeActivity.PREFS_NAME, 0);
        Compagne compagne = new Compagne();
        CurrentGameLevel = compagne.GetLevel(CurrentLevel);
        ListeQ = CurrentGameLevel.getListeQuestion();
        v = inflater.inflate(R.layout.fragment_compagne, container, false);
        InitWidget();
        return v;
    }

    private void InitWidget() {
        isSoundOn = settings.getBoolean("silentMode", true);
        isSoundEffect = settings.getBoolean(
                HomeActivity.SOUND_EFFECT, true);
        isVibration = settings.getBoolean(HomeActivity.VIBRATION,
                true);
        progressLayout = (ProgressLayout) v.findViewById(R.id.progressLayout);
        btnOpt1 = (Button) v.findViewById(R.id.btnOpt1);
        btnOpt1.setOnClickListener(this);
        btnOpt2 = (Button) v.findViewById(R.id.btnOpt2);
        btnOpt2.setOnClickListener(this);
        btnOpt3 = (Button) v.findViewById(R.id.btnOpt3);
        btnOpt3.setOnClickListener(this);
        btnOpt4 = (Button) v.findViewById(R.id.btnOpt4);
        btnOpt4.setOnClickListener(this);
        txtQuestion = (TextView) v.findViewById(R.id.txt_question);
        progressLayout.start();
    }


    public void NextQuestionAndSetUI()
    {
        QuestionReponse currentQ = ListeQ.get(CurrentQuestion);
        txtQuestion.setText(currentQ.getQuestion());
        GameType type = currentQ.getType();
        if (type == GameType.FourQuestion)
        {
            btnOpt1.setText(currentQ.getReponse1());
            btnOpt2.setText(currentQ.getReponse2());
            btnOpt3.setText(currentQ.getReponse3());
            btnOpt4.setText(currentQ.getReponse4());

        }else if (type == GameType.FourQuestionWithTimer)
        {
            btnOpt1.setText(currentQ.getReponse1());
            btnOpt2.setText(currentQ.getReponse2());
            btnOpt3.setText(currentQ.getReponse3());
            btnOpt4.setText(currentQ.getReponse4());
        }else if (type == GameType.QuranQuestion)
        {
            btnOpt1.setText(currentQ.getReponse1());
            btnOpt2.setText(currentQ.getReponse2());
            btnOpt3.setText(currentQ.getReponse3());
            btnOpt4.setText(currentQ.getReponse4());
        }else if (type == GameType.FourQuestionWithTimer)
        {
            btnOpt1.setText(currentQ.getReponse1());
            btnOpt2.setText(currentQ.getReponse2());
            btnOpt3.setText(currentQ.getReponse3());
            btnOpt4.setText(currentQ.getReponse4());
        }else if (type == GameType.TrueFalse)
        {
            btnOpt1.setText(getString(R.string.trueQ));
            btnOpt2.setText(getString(R.string.falseQ));
        }
        else if (type == GameType.TrueFalseWithTimer)
        {
            btnOpt1.setText(currentQ.getReponse1());
            btnOpt2.setText(currentQ.getReponse2());
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.btnOpt1:
                break;
            case R.id.btnOpt2:
                break;
            case R.id.btnOpt3:
                break;
            case R.id.btnOpt4:
                break;
        }
    }

    private void PlayWrongSound() {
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

    public void RightSound() {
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
}
