package com.islammicapp.islamicquizz.base;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.support.annotation.Nullable;

import com.islammicapp.islamicquizz.IslamicQuizzApplication;
import com.islammicapp.islamicquizz.utils.Constants;

import butterknife.ButterKnife;
import butterknife.Unbinder;

/**
 * Created by yassin baccour on 15/10/2017.
 */

public abstract class SimpleActivity extends Activity {

    protected Activity mContext;
    protected SharedPreferences settings;
    protected SharedPreferences.Editor edit;
    private Unbinder mUnBinder;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getLayout());
        mUnBinder = ButterKnife.bind(this);
        mContext = this;
        onViewCreated();
        IslamicQuizzApplication.getInstance().addActivity(this);
        initEventAndData();
    }

    protected void onViewCreated() {
        settings = getSharedPreferences(Constants.preferenceName, 0);
        edit = settings.edit();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        IslamicQuizzApplication.getInstance().removeActivity(this);
        mUnBinder.unbind();
    }

    protected abstract int getLayout();

    protected abstract void initEventAndData();
}