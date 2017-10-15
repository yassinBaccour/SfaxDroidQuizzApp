package com.islammicapp.islamicquizz.utils;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

/**
 * Created by yassin baccour on 28/12/2016.
 */

public class MyDevice {
    public Context context;
    SharedPreferences mPref;
    private SharedPreferences.Editor prefsEditor;
    public MyDevice(Context context) {
        this.context = context;
        mPref = context.getSharedPreferences("IslamicQuizz",
                Context.MODE_PRIVATE);
        prefsEditor = mPref.edit();
    }

    public void RateApplication(Context context) {
        String appPackageName = context.getPackageName();
        Intent marketIntent = new Intent(Intent.ACTION_VIEW,
                Uri.parse("market://details?id=" + appPackageName));
        marketIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
                | Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);
        context.startActivity(marketIntent);
    }
}
