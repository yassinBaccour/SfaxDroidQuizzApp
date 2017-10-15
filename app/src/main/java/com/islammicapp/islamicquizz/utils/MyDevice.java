package com.islammicapp.islamicquizz.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.ui.activity.StarOrOverActivity;

import de.keyboardsurfer.android.widget.crouton.Crouton;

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

    public void OpenVsTimeActivity(Context context) {
        Intent vstimeintent = new Intent(context, StarOrOverActivity.class);
        vstimeintent.putExtra("isFrom", "time");
        vstimeintent.putExtra("isOver", "new");
        context.startActivity(vstimeintent);
    }

    public void OpenQuranActivty(Context context) {
        Intent quranintent = new Intent(context, StarOrOverActivity.class);
        quranintent.putExtra("isFrom", "quran");
        quranintent.putExtra("isOver", "new");
        context.startActivity(quranintent);
    }

    public void ShowToast(String txttitre, String txtmessage, Activity activity) {
        LayoutInflater inflater = activity.getLayoutInflater();
        View layout = inflater.inflate(R.layout.toast_need_login,
                (ViewGroup) activity.findViewById(R.id.rootLayout));
        TextView titre = (TextView) layout.findViewById(R.id.title);
        titre.setText(txttitre);
        TextView messsage = (TextView) layout.findViewById(R.id.message);
        messsage.setText(txtmessage);
        Crouton.show(activity, layout);
    }

    public void ShowToast(Activity activity) {
        View customView = activity.getLayoutInflater().inflate(R.layout.toast_need_login, null);
        Crouton.show(activity, customView);
    }

}
