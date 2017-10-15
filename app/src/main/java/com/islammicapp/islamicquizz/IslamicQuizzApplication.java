package com.islammicapp.islamicquizz;


import android.app.Application;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.islammicapp.islamicquizz.beans.ViewModel;
import com.islammicapp.islamicquizz.utils.FileUtils;
import com.islammicapp.islamicquizz.utils.MyDevice;

public class IslamicQuizzApplication extends Application {
  public static int height = 0;
  public static int width = 0;
  @Override
  public void onCreate() {
    super.onCreate();
    WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    final DisplayMetrics displayMetrics = new DisplayMetrics();
    if (wm != null) {
      wm.getDefaultDisplay().getMetrics(displayMetrics);
      height = displayMetrics.heightPixels;
      width = displayMetrics.widthPixels;
    }
    ViewModel.Current = new ViewModel(new MyDevice(getApplicationContext()), new FileUtils(getApplicationContext()));
  }
}
