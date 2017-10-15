package com.islammicapp.islamicquizz.base;

import android.content.SharedPreferences;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;

/**
 * Created by yassin baccour on 15/10/2017.
 */

public class GameServiceBaseActivity extends BaseGameActivity implements GoogleApiClient.OnConnectionFailedListener {

    protected GameServiceBaseActivity(int requestedClients) {
        super(BaseGameActivity.CLIENT_GAMES | BaseGameActivity.CLIENT_APPSTATE);
    }

    @Override
    public void onSignInFailed() {

    }

    @Override
    public void onSignInSucceeded() {
        // TODO Auto-generated method stub
        SharedPreferences.Editor edit = settings.edit();
        edit.putInt("isConnected", 1);
        edit.commit();
    }

    @Override
    public void onConnectionFailed(ConnectionResult arg0) {
    }

}
