package com.islammicapp.islamicquizz;


import android.app.Activity;
import android.app.Application;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.islammicapp.islamicquizz.beans.ViewModel;
import com.islammicapp.islamicquizz.utils.FileUtils;
import com.islammicapp.islamicquizz.utils.MyDevice;

import java.util.HashSet;
import java.util.Set;

public class IslamicQuizzApplication extends Application {
  public static int height = 0;
  public static int width = 0;
    private static IslamicQuizzApplication instance;
    private Set<Activity> allActivities;

    public static synchronized IslamicQuizzApplication getInstance() {
        return instance;
    }


  @Override
  public void onCreate() {
    super.onCreate();
      instance = this;
    WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    final DisplayMetrics displayMetrics = new DisplayMetrics();
    if (wm != null) {
      wm.getDefaultDisplay().getMetrics(displayMetrics);
      height = displayMetrics.heightPixels;
      width = displayMetrics.widthPixels;
    }
    ViewModel.Current = new ViewModel(new MyDevice(getApplicationContext()), new FileUtils(getApplicationContext()));
  }

    public void addActivity(Activity act) {
        if (allActivities == null) {
            allActivities = new HashSet<>();
        }
        allActivities.add(act);
    }

    public void removeActivity(Activity act) {
        if (allActivities != null) {
            allActivities.remove(act);
        }
    }

    public void exitApp() {
        if (allActivities != null) {
            synchronized (allActivities) {
                for (Activity act : allActivities) {
                    act.finish();
                }
            }
        }
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }

}
