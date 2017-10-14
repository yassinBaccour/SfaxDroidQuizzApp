package com.islammicapp.islamicquizz;

 

import com.islammicapp.islamicquizz.beans.FileUtils;
import com.islammicapp.islamicquizz.beans.MyDevice;
import com.islammicapp.islamicquizz.beans.ViewModel;

import android.app.Application;
import android.util.DisplayMetrics;
import android.view.WindowManager;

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
