package com.islammicapp.islamicquizz.ui.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.gms.appindexing.Action;
import com.google.android.gms.appindexing.AppIndex;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.games.Games;
import com.islammicapp.islamicquizz.Listener;
import com.islammicapp.islamicquizz.ProgressWheel;
import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.base.BaseGameActivity;
import com.islammicapp.islamicquizz.beans.GameData;
import com.islammicapp.islamicquizz.ui.fragments.NormalGameFinishedDialogFragment;
import com.islammicapp.islamicquizz.ui.fragments.SettingFragment;
import com.islammicapp.islamicquizz.ui.fragments.TrueFalseGameFinishedDialogFragment;
import com.islammicapp.islamicquizz.ui.fragments.VsIsTrueOrFalseFragment;
import com.islammicapp.islamicquizz.ui.fragments.VsNormalGameFragment;
import com.islammicapp.islamicquizz.utils.Constants;

import net.hockeyapp.android.CrashManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import de.keyboardsurfer.android.widget.crouton.Crouton;
import de.keyboardsurfer.android.widget.crouton.Style;

public class HomeActivity extends BaseGameActivity implements
        View.OnClickListener, GoogleApiClient.OnConnectionFailedListener,
        Listener {
    public static final String PREFS_NAME = "preferences";
    public static final String SOUND_EFFECT = "sound_effect";
    public static final String VIBRATION = "vibration";
    public static final String TOTAL_SCORE = "total_score";
    // Achivement
    public static final String LEVEL_COMPLETED = "level_completed";
    public static final String IS_LAST_LEVEL_COMPLETED = "is_last_level_completed";
    public static final String LAST_LEVEL_SCORE = "last_level_score";
    public static final String HOW_MANY_TIMES_PLAY_QUIZ = "how_many_time_play_quiz";
    public static final String COUNT_QUESTION_COMPLETED = "count_question_completed";
    public static final String COUNT_RIGHT_ANSWARE_QUESTIONS = "count_right_answare_questions";
    public static final String VERY_CURIOUS_UNLOCK = "is_very_curious_unlocked";
    private static final String DATABASE_NAME = "database.db";
    private static long back_pressed;
    final int RC_UNUSED = 5001;
    public boolean isAfterNormalOpen = false;
    public boolean isInTrueFalseGame = false;
    public int CompagneCurrentLevel = 1;
    SharedPreferences settings;
    VsNormalGameFragment mQuizPlayFragment;
    VsIsTrueOrFalseFragment copie;
    SettingFragment mSettings;
    NormalGameFinishedDialogFragment mafterNormalGame;
    TrueFalseGameFinishedDialogFragment mafterTrueOrFalse;
    Context context;
    private Button btnPlay, btnLeaderboard, btnAchievement, btnLearning,
            btnVsTime, btnQuran, btnTrueFalse;
    private ImageView btnRate, btnSetting;
    private GameData gameData;
    private GoogleApiClient client;

    public HomeActivity() {
        super(BaseGameActivity.CLIENT_GAMES | BaseGameActivity.CLIENT_APPSTATE);
    }

    public void SetFalse() {
        if (copie != null)
            copie.SetFalse();
    }

    public void SetCorrect() {
        if (copie != null)
            copie.SetCorrect();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_home);
        context = getApplicationContext();
        settings = getSharedPreferences(HomeActivity.PREFS_NAME, 0);
        gameData = new GameData(
                getSharedPreferences(HomeActivity.PREFS_NAME, 0));
        Intent intent = getIntent();
        InitWidget();
        InitFragment();
        checkDB();
        beginUserInitiatedSignIn();
        client = new GoogleApiClient.Builder(this).addApi(AppIndex.API).build();
    }

    private void checkForCrashes() {
        CrashManager.register(this);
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
        copie = new VsIsTrueOrFalseFragment();
        copie.setListener(this);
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
                RateApplication();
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
                .replace(R.id.fragment_container, copie)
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
            edit.putInt(VERY_CURIOUS_UNLOCK, 1);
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

    public void RateApplication() {
        String appPackageName = getPackageName();
        Intent marketIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + appPackageName));
        marketIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
                | Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);
        startActivity(marketIntent);
    }

    public void checkDB() {
        try {
            String packageName = this.getPackageName();
            String destPath = "/data/data/" + packageName + "/databases";
            String fullPath = "/data/data/" + packageName + "/databases/"
                    + DATABASE_NAME;
            // this database folder location
            File f = new File(destPath);
            // this database file location
            File obj = new File(fullPath);
            // check if databases folder exists or not. if not create it
            if (!f.exists()) {
                f.mkdirs();
                f.createNewFile();
            } else {
                boolean isDelete = f.delete();
                Log.i("Delete", "Delete" + isDelete);

            }
            // check database file exists or not, if not copy database from
            // assets
            if (!obj.exists()) {
                this.CopyDB(fullPath);
            } else {
                this.CopyDB(fullPath);
            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void CopyDB(String path) throws IOException {

        InputStream databaseInput = null;
        String outFileName = path;
        OutputStream databaseOutput = new FileOutputStream(outFileName);

        byte[] buffer = new byte[1024];
        int length;

        // open database file from asset folder
        databaseInput = this.getAssets().open(DATABASE_NAME);
        while ((length = databaseInput.read(buffer)) > 0) {
            databaseOutput.write(buffer, 0, length);
            databaseOutput.flush();
        }
        databaseInput.close();
        databaseOutput.flush();
        databaseOutput.close();
    }

    @Override
    public void onSignInFailed() {
        // TODO Auto-generated method stub
    }

    @Override
    public void onSignInSucceeded() {
        // TODO Auto-generated method stub
        SharedPreferences.Editor edit = settings.edit();
        edit.putInt("isConnected", 1);
        edit.commit();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onConnectionFailed(ConnectionResult arg0) {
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
            copie.StopTimer();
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

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        client.connect();
        Action viewAction = Action.newAction(
                Action.TYPE_VIEW, // TODO: choose an action type.
                "Home Page", // TODO: Define a title for the content shown.
                // TODO: If you have web page content that matches this app activity's content,
                // make sure this auto-generated web page URL is correct.
                // Otherwise, set the URL to null.
                Uri.parse("http://host/path"),
                // TODO: Make sure this auto-generated app URL is correct.
                Uri.parse("android-app://com.islammicapp.islamicquizz/http/host/path")
        );
        AppIndex.AppIndexApi.start(client, viewAction);
    }

    @Override
    public void onStop() {
        super.onStop();

        // ATTENTION: This was auto-generated to implement the App Indexing API.
        // See https://g.co/AppIndexing/AndroidStudio for more information.
        Action viewAction = Action.newAction(
                Action.TYPE_VIEW, // TODO: choose an action type.
                "Home Page", // TODO: Define a title for the content shown.
                // TODO: If you have web page content that matches this app activity's content,
                // make sure this auto-generated web page URL is correct.
                // Otherwise, set the URL to null.
                Uri.parse("http://host/path"),
                // TODO: Make sure this auto-generated app URL is correct.
                Uri.parse("android-app://com.islammicapp.islamicquizz/http/host/path")
        );
        AppIndex.AppIndexApi.end(client, viewAction);
        client.disconnect();
    }
}
