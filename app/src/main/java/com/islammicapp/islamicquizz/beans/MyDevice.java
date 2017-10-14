package com.islammicapp.islamicquizz.beans;

import android.content.Context;
import android.content.SharedPreferences;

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
}
