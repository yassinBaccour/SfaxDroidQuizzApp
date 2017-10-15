package com.islammicapp.islamicquizz.ui.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.appindexing.Action;
import com.google.android.gms.appindexing.AppIndex;
import com.google.android.gms.games.Games;
import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.ProgressWheel;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.base.BaseGameActivity;
import com.islammicapp.islamicquizz.base.GameServiceBaseActivity;
import com.islammicapp.islamicquizz.beans.GameData;
import com.islammicapp.islamicquizz.beans.ViewModel;
import com.islammicapp.islamicquizz.ui.fragments.NormalGameFinishedDialogFragment;
import com.islammicapp.islamicquizz.ui.fragments.SettingFragment;
import com.islammicapp.islamicquizz.ui.fragments.TrueFalseGameFinishedDialogFragment;
import com.islammicapp.islamicquizz.ui.fragments.VsIsTrueOrFalseFragment;
import com.islammicapp.islamicquizz.ui.fragments.VsNormalGameFragment;
import com.islammicapp.islamicquizz.utils.Constants;

import de.keyboardsurfer.android.widget.crouton.Crouton;
import de.keyboardsurfer.android.widget.crouton.Style;

public class HomeActivity extends GameServiceBaseActivity implements
        View.OnClickListener,
        Listener {

    private static long back_pressed;
    final int RC_UNUSED = 5001;
    public boolean isAfterNormalOpen = false;
    public boolean isInTrueFalseGame = false;
    public int CompagneCurrentLevel = 1;
    VsNormalGameFragment mQuizPlayFragment;
    VsIsTrueOrFalseFragment vsIsTrueOrFalseFragment;
    SettingFragment mSettings;
    NormalGameFinishedDialogFragment mafterNormalGame;
    TrueFalseGameFinishedDialogFragment mafterTrueOrFalse;
    private Button btnPlay, btnLeaderboard, btnAchievement, btnLearning,
            btnVsTime, btnQuran, btnTrueFalse;
    private ImageView btnRate, btnSetting;

    public HomeActivity() {
        super(BaseGameActivity.CLIENT_GAMES | BaseGameActivity.CLIENT_APPSTATE);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_home);
        InitWidget();
        InitFragment();
        ViewModel.Current.fileUtils.checkDB(this);
        beginUserInitiatedSignIn();
    }

    public void InitWidget() {
        btnPlay = (Button) findViewById(R.id.btnPlay);
        btnPlay.setOnClickListener(this);
        btnLeaderboard = (Button) findViewById(R.id.btnLeaderboard);
        btnLeaderboard.setOnClickListener(this);
        btnAchievement = (Button) findViewById(R.id.btnAchievement);
        btnAchievement.setOnClickListener(this);
        btnLearning = (Button) findViewById(R.id.btnLearning);
        btnLearning.setOnClickListener(this);
        btnSetting = (ImageView) findViewById(R.id.btnSetting);
        btnSetting.setOnClickListener(this);
        btnRate = (ImageView) findViewById(R.id.btnRate);
        btnRate.setOnClickListener(this);
        btnVsTime = (Button) findViewById(R.id.btnVsTime);
        btnVsTime.setOnClickListener(this);
        btnQuran = (Button) findViewById(R.id.btnQuran);
        btnQuran.setOnClickListener(this);
        btnTrueFalse = (Button) findViewById(R.id.btnTrueFalse);
        btnTrueFalse.setOnClickListener(this);
    }

    public void InitFragment() {
        mQuizPlayFragment = new VsNormalGameFragment();
        mQuizPlayFragment.setListener(this);
        mSettings = new SettingFragment();
        mSettings.setListener(this);
        mafterNormalGame = new NormalGameFinishedDialogFragment();
        mafterNormalGame.setListener(this);
        mafterTrueOrFalse = new TrueFalseGameFinishedDialogFragment();
        mafterTrueOrFalse.setListener(this);
        vsIsTrueOrFalseFragment = new VsIsTrueOrFalseFragment();
        vsIsTrueOrFalseFragment.setListener(this);
    }

    public void SetFalse() {
        if (vsIsTrueOrFalseFragment != null)
            vsIsTrueOrFalseFragment.SetFalse();
    }

    public void SetCorrect() {
        if (vsIsTrueOrFalseFragment != null)
            vsIsTrueOrFalseFragment.SetCorrect();
    }
    @Override
    public void updateLeaderboardsVsTime(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_BestTimeScore),
                        finalScore);
            }
        }
    }

    @Override
    public void updateLeaderboardsQuran(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_QuranQuizzScore),
                        finalScore);
            }
        }
    }

    @Override
    public void updateLeaderboardsLevelQuran(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_level_quran_game),
                        finalScore);
            }
        }
    }

    @Override
    public void updateLeaderboardsLevelVsTime(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_level_vs_time),
                        finalScore);
            }
        }
    }

    @Override
    public void updateLeaderboards(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_quiz_power), finalScore);
            }
        }
    }

    public void UnlockAchivmentForVsTimeActivity(int NBcorrectQ) {
        // FIXME TOAST POUR LES ACHIVEMENT DE TIME
        if (NBcorrectQ > 20)
            unlockAchievement(R.string.achievement_good_time, "");
        if (NBcorrectQ > 50)
            unlockAchievement(R.string.achievement_wow_momteez, "");
        if (NBcorrectQ > 100)
            unlockAchievement(R.string.achievement_mothel_al_9owwa, "");
        if (NBcorrectQ > 150)
            unlockAchievement(R.string.achievement_3abiro_al_zaman, "");
        if (NBcorrectQ > 200)
            unlockAchievement(R.string.achievement_mo3addilo_al_zaman, "");
        if (NBcorrectQ > 300)
            unlockAchievement(R.string.achievement_the_winner, "");
    }

    public void UnlockAchivmentForQuranActivity() {
        // FIXME TOAST POUR LES ACHIVEMENT DE TIME
        if (settings.getInt("BestSession1", 0) == 1)
            unlockAchievement(R.string.achievement_quran_score_50, "");
        if (settings.getInt("BestSession2", 0) == 1)
            unlockAchievement(R.string.achievement_quran_score_100, "");
        if (settings.getInt("BestSession3", 0) == 1)
            unlockAchievement(R.string.achievement_quran_score_150, "");
        if (settings.getInt("BestSession4", 0) == 1)
            unlockAchievement(R.string.achievement_quran_score_200, "");
        if (settings.getInt("BestSession5", 0) == 1)
            unlockAchievement(R.string.achievement_quran_score_250, "");
    }

    public void UnlockAchivmentForQuranLevel() {
        // FIXME TOAST POUR LES ACHIVEMENT DE TIME
        if (settings.getInt("QuaranL2", 0) == 1)
            unlockAchievement(R.string.achievement_quran_level_2, "");
        if (settings.getInt("QuaranL3", 0) == 1)
            unlockAchievement(R.string.achievement_quran_level_3, "");
        if (settings.getInt("QuaranL4", 0) == 1)
            unlockAchievement(R.string.achievement_quran_level_4, "");
        if (settings.getInt("QuaranL5", 0) == 1)
            unlockAchievement(R.string.achievement_quran_level_5, "");
        if (settings.getInt("QuaranL6", 0) == 1)
            unlockAchievement(R.string.achievement_quran_level_6, "");
        if (settings.getInt("QuaranL7", 0) == 1)
            unlockAchievement(R.string.achievement_quran_level_7, "");
    }

    @Override
    public void onResume() {
        super.onResume();
        checkForCrashes();
        SetProgressWheel();
        if (!isSignedIn() && Constants.isFromActivity != null && !Constants.isFromActivity.isEmpty()) {
            if (Constants.isFromActivity.equalsIgnoreCase("time")) {
                int correctQuestionVsTime = settings.getInt(
                        "CorrectVsTimeGenerale", 0);
                UnlockAchivmentForVsTimeActivity(correctQuestionVsTime);
                updateLeaderboardsVsTime(correctQuestionVsTime);
                updateLeaderboardsLevelVsTime(settings.getInt("NiveauVsTime", 1));
            } else if (Constants.isFromActivity.equalsIgnoreCase(Constants.fromQuranActivity)) {
                updateLeaderboardsQuran(settings.getInt("NbCorrectQAllGQuran", 0));
                updateLeaderboardsLevelQuran(settings.getInt("NiveauQuizzQuaran", 1));
                UnlockAchivmentForQuranLevel();
                UnlockAchivmentForQuranActivity();
            }
        } else if (settings.getInt("isConnected", 0) == 0) {
            ShowToast();
        }
        Constants.isFromActivity = "";
        Constants.isOverGame = "";
    }

    public void SetProgressWheel() {
        int levelTime = settings.getInt("NiveauVsTime", 1);
        int levelQuran = settings.getInt("NiveauQuizzQuaran", 1);
        int levelNormal = getGameData().getLevelCompleted();
        ProgressWheel processRoundTime = (ProgressWheel) findViewById(R.id.pr_time);
        ProgressWheel processRoundNormal = (ProgressWheel) findViewById(R.id.pr_normal);
        ProgressWheel processRoundQuran = (ProgressWheel) findViewById(R.id.pr_quran);
        processRoundTime.setProgress(levelTime * 24);
        processRoundTime.setText(levelTime + "/14");
        processRoundNormal.setProgress(levelNormal * 24);
        processRoundNormal.setText(levelNormal + "/16");
        processRoundQuran.setProgress(levelQuran * 45);
        processRoundQuran.setText(levelQuran + "/8");
        if (levelNormal == 16)
            processRoundNormal.setBarColor(R.color.green);
    }

    // ************************ Toast ******************************
    public void ShowToast() {
        View customView = getLayoutInflater().inflate(R.layout.toast_need_login, null);
        Crouton.show(this, customView);
    }

    public void ShowToast(String txttitre, String txtmessage) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.toast_need_login,
                (ViewGroup) findViewById(R.id.rootLayout));
        TextView titre = (TextView) layout.findViewById(R.id.title);
        titre.setText(txttitre);
        TextView messsage = (TextView) layout.findViewById(R.id.message);
        messsage.setText(txtmessage);
        Crouton.show(this, layout);
    }

    @Override
    public void onClick(View v) {
        RemoveToast();
        switch (v.getId()) {
            case R.id.btnPlay:
                OpenNormalGameFragment();
                break;
            case R.id.btnLeaderboard:
                OpenLeaderboardList();
                break;
            case R.id.btnAchievement:
                OpenAchivementList();
                break;
            case R.id.btnLearning:
                OpenStadyActivity();
                break;
            case R.id.btnSetting:
                OpenSettingsFragment();
                break;
            case R.id.btnRate:
                ViewModel.Current.device.RateApplication(this);
                break;
            case R.id.btnVsTime:
                OpenVsTimeActivity();
                break;
            case R.id.btnQuran:
                OpenQuranActivty();
                break;
            case R.id.btnTrueFalse:
                OpenTrueOrFalseGame();
                break;
        }
    }

    public void OpenTrueOrFalseGame() {
        isInTrueFalseGame = true;
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, vsIsTrueOrFalseFragment)
                .addToBackStack("tag").commit();
    }

    public void OpenNormalGameFragment() {
        if (gameData.getLevelCompleted() == 0
                || gameData.getLevelCompleted() == 1) {
            if (isSignedIn()) {
                unlockAchievement(R.string.achievement_beginner, "Beginner");
            }
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, mQuizPlayFragment)
                .addToBackStack("tag").commit();
    }

    public void OpenLeaderboardList() {
        if (isSignedIn()) {
            SharedPreferences.Editor edit = settings.edit();
            edit.putInt(Constants.VERY_CURIOUS_UNLOCK, 1);
            edit.commit();
            unlockAchievement(R.string.achievement_very_curious,
                    "Very Curious");
            startActivityForResult(
                    Games.Leaderboards
                            .getAllLeaderboardsIntent(getApiClient()),
                    RC_UNUSED);
        } else {
            beginUserInitiatedSignIn();
        }
    }

    public void OpenAchivementList() {
        if (isSignedIn()) {
            unlockAchievement(R.string.achievement_curious, "Curious");
            startActivityForResult(
                    Games.Achievements
                            .getAchievementsIntent(getApiClient()),
                    RC_UNUSED);
        } else {
            beginUserInitiatedSignIn();
        }
    }

    public void OpenStadyActivity() {
    }

    public void OpenSettingsFragment() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, mSettings)
                .addToBackStack("tag").commit();
    }

    public void OpenAfterNormalGameFragment() {
        isAfterNormalOpen = true;
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, mafterNormalGame)
                .addToBackStack("tag").commit();
    }

    public void OpenAfterTrueFalseFragment() {
        isAfterNormalOpen = true;
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, mafterTrueOrFalse)
                .addToBackStack("tag").commit();
    }

    public void OpenQuranActivty() {
        Intent quranintent = new Intent(this, StarOrOverActivity.class);
        quranintent.putExtra("isFrom", "quran");
        quranintent.putExtra("isOver", "new");
        startActivity(quranintent);

    }

    public void OpenVsTimeActivity() {
        Intent vstimeintent = new Intent(this, StarOrOverActivity.class);
        vstimeintent.putExtra("isFrom", "time");
        vstimeintent.putExtra("isOver", "new");
        startActivity(vstimeintent);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }


    public void unlockAchievement(int achievementId, String fallbackString) {
        if (isSignedIn()) {
            Games.Achievements.unlock(getApiClient(), getString(achievementId));
        } else {
            ShowToast(getString(R.string.achievement) + " - " + fallbackString,
                    getString(R.string.messagetosingup));
        }
    }

    public void RemoveToast() {
        Crouton.cancelAllCroutons();
    }

    public void RemoveAllFragmentAndRestoreView() {
        for (int i = 0; i <= getSupportFragmentManager().getBackStackEntryCount(); i++) {
            getSupportFragmentManager().popBackStack();
        }
        this.findViewById(R.id.linearLayout1).setVisibility(View.VISIBLE);
    }

    public void ExitIfNoOpenFragment() {
        if (getSupportFragmentManager().getBackStackEntryCount() == 0
                && back_pressed + 2000 > System.currentTimeMillis()) {
            super.onBackPressed();
        } else {
            Crouton.makeText(
                    this,
                    getString(R.string.txtrate6),
                    Style.CONFIRM)
                    .show();
        }
    }

    @Override
    public void onBackPressed() {
        if (isInTrueFalseGame) {
            isInTrueFalseGame = false;
            vsIsTrueOrFalseFragment.StopTimer();
        }
        RemoveToast();
        RemoveAllFragmentAndRestoreView();
        VsNormalGameFragment.inActivity = false;
        if (isAfterNormalOpen) {
            isAfterNormalOpen = false;
        }
        ExitIfNoOpenFragment();
        back_pressed = System.currentTimeMillis();
    }

    @Override
    public GameData getGameData() {
        return this.gameData;
    }

    @Override
    public void SetButtonDesactived(boolean isDesactived) {
    }

    @Override
    public void updateNormalGameScore(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_Level_normal_game),
                        finalScore);
            }
        }
    }

    @Override
    public void updateLeaderboardsTrueOrFalse(int finalScore) {
        if (isSignedIn()) {
            if (finalScore >= 0) {
                Games.Leaderboards.submitScore(getApiClient(),
                        getString(R.string.leaderboard_True_Or_false),
                        finalScore);
            }
        }
    }

    @Override
    public void ReturnToHomeActivityFromNormalGameAndDispalyPopUp() {
        getSupportFragmentManager().popBackStack();
        this.findViewById(R.id.linearLayout1).setVisibility(View.VISIBLE);
        VsNormalGameFragment.inActivity = false;
        OpenAfterNormalGameFragment();
    }

    @Override
    public void ReturnToHomeActivityFromTrueAndFalseGameAndDispalyPopUp() {
        isInTrueFalseGame = false;
        getSupportFragmentManager().popBackStack();
        this.findViewById(R.id.linearLayout1).setVisibility(View.VISIBLE);
        updateLeaderboardsTrueOrFalse(settings.getInt(
                "trueVSfalseCorrect", 0));
        OpenAfterTrueFalseFragment();
    }

    @Override
    public void onStart() {
        super.onStart();
        client.connect();
        Action viewAction = Action.newAction(
                Action.TYPE_VIEW,
                "Home Page",
                Uri.parse("http://host/path"),
                Uri.parse("android-app://com.islammicapp.islamicquizz/http/host/path")
        );
        AppIndex.AppIndexApi.start(client, viewAction);
    }

    @Override
    public void onStop() {
        super.onStop();
        Action viewAction = Action.newAction(
                Action.TYPE_VIEW,
                "Home Page",
                Uri.parse("http://host/path"),
                Uri.parse("android-app://com.islammicapp.islamicquizz/http/host/path")
        );
        AppIndex.AppIndexApi.end(client, viewAction);
        client.disconnect();
    }
}
