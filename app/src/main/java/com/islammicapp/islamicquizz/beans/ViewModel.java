package com.islammicapp.islamicquizz.beans;

import com.islammicapp.islamicquizz.utils.FileUtils;
import com.islammicapp.islamicquizz.utils.MyDevice;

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
