package com.islammicapp.islamicquizz.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.FragmentActivity;

import com.islammicapp.islamicquizz.beans.GameData;
import com.islammicapp.islamicquizz.utils.Constants;

/**
 * Base activity of the app. The legacy Google Play Games v1 integration
 * (GoogleApiClient / GameHelper) has been shut down by Google and removed.
 */
public abstract class BaseGameActivity extends FragmentActivity {
    public GameData gameData;
    public SharedPreferences settings;
    public Context context;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = getApplicationContext();
        settings = getSharedPreferences(Constants.PREFS_NAME, 0);
        gameData = new GameData(settings);
    }
}
