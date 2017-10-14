package com.islammicapp.islamicquizz.beans;

import android.app.Activity;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

/**
 * Created by yassin baccour on 28/12/2016.
 */

public class ViewModel {

    public static ViewModel Current;
    public FileUtils fileUtils;
    public MyDevice device;

    public ViewModel(MyDevice device, FileUtils fileUtils)
    {
        this.device = device;
        this.fileUtils = fileUtils;
        ViewModel.Current = this;
    }
}
