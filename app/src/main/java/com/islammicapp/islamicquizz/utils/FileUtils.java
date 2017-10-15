package com.islammicapp.islamicquizz.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Vibrator;
import android.util.Log;

import com.islammicapp.islamicquizz.R;
import com.islammicapp.islamicquizz.beans.GameType;
import com.islammicapp.islamicquizz.beans.QuestionReponse;
import com.islammicapp.islamicquizz.beans.WithTimer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by yassin baccour on 28/12/2016.
 */

public class FileUtils {

    Context mContext;
    private MediaPlayer rightAnsware, wrongeAnsware;
    private AudioManager meng;
    private int volume;
    private Vibrator myVib;
    private boolean isSoundEffect;
    private boolean isVibration;
    public FileUtils(Context context) {
        this.mContext = context;
        InitSoundAndVibes();
    }


    private String loadJSONFromAsset(String fileName) {
        String json = null;
        try {
            InputStream is = mContext.getAssets().open(fileName);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    public ArrayList<QuestionReponse> ParseJasonFile(String fileName, GameType type, WithTimer timer)
    {
        ArrayList<QuestionReponse> formList = new ArrayList<QuestionReponse>();
        JSONObject obj = null;
        try {
            obj = new JSONObject(loadJSONFromAsset(fileName));
            JSONArray m_jArry = obj.getJSONArray("questions");
            HashMap<String, String> m_li;
            if (type == GameType.FourQuestion || type == GameType.FourQuestionWithTimer)
            {
            for (int i = 0; i < m_jArry.length(); i++)
            {
                JSONObject jo_inside = m_jArry.getJSONObject(i);
                QuestionReponse question = new QuestionReponse();
                question.setIsWithTime(timer);
                question.setQuestion(jo_inside.getString("Question"));
                question.setReponseCorrecte(jo_inside.getString("RepCorrect"));
                question.setLevel(Integer.parseInt(jo_inside.getString("Level")));
                question.setReponse1(jo_inside.getString("rep1"));
                question.setReponse2(jo_inside.getString("rep2"));
                question.setReponse3(jo_inside.getString("rep3"));
                question.setReponse4(jo_inside.getString("rep4"));
                formList.add(question);
            }
            }
               else if (type == GameType.TrueFalse || type == GameType.TrueFalseWithTimer)
            {
                for (int i = 0; i < m_jArry.length(); i++)
                {
                    JSONObject jo_inside = m_jArry.getJSONObject(i);
                    QuestionReponse question = new QuestionReponse();
                    question.setIsWithTime(timer);
                    question.setQuestion(jo_inside.getString("question"));
                    question.setReponseCorrecte(jo_inside.getString("reponse"));
                    formList.add(question);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return formList;
    }

    public void checkDB(Context context) {
        try {
            String packageName = context.getPackageName();
            String destPath = "/data/data/" + packageName + "/databases";
            String fullPath = "/data/data/" + packageName + "/databases/"
                    + Constants.DATABASE_NAME;
            // this database folder location
            File f = new File(destPath);
            // this database file location
            File obj = new File(fullPath);
            // check if databases folder exists or not. if not create it
            if (!f.exists()) {
                f.mkdirs();
                f.createNewFile();
            } else {
                boolean isDelete = f.delete();
                Log.i("Delete", "Delete" + isDelete);

            }
            // check database file exists or not, if not copy database from
            // assets
            if (!obj.exists()) {
                CopyDB(fullPath, context);
            } else {
                CopyDB(fullPath, context);
            }

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void CopyDB(String path, Context context) throws IOException {

        InputStream databaseInput = null;
        String outFileName = path;
        OutputStream databaseOutput = new FileOutputStream(outFileName);

        byte[] buffer = new byte[1024];
        int length;

        // open database file from asset folder
        databaseInput = context.getAssets().open(Constants.DATABASE_NAME);
        while ((length = databaseInput.read(buffer)) > 0) {
            databaseOutput.write(buffer, 0, length);
            databaseOutput.flush();
        }
        databaseInput.close();
        databaseOutput.flush();
        databaseOutput.close();
    }

    public void InitSoundAndVibes() {
        SharedPreferences settings = mContext.getSharedPreferences(Constants.preferenceName, 0);
        isSoundEffect = settings.getBoolean(Constants.SOUND_EFFECT, true);
        isVibration = settings.getBoolean(Constants.VIBRATION, true);
        if (isSoundEffect) {
            meng = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
            volume = meng.getStreamVolume(AudioManager.STREAM_NOTIFICATION);
            wrongeAnsware = MediaPlayer.create(mContext, R.raw.wronge_ans);
            rightAnsware = MediaPlayer.create(mContext, R.raw.right_ans);
        }
        if (isVibration) {
            myVib = (Vibrator) mContext.getSystemService(mContext.VIBRATOR_SERVICE);
        }
    }

    public void playWrongSound() {
        if (isSoundEffect && volume != 0 && wrongeAnsware != null)
            wrongeAnsware.start();
        if (isVibration)
            myVib.vibrate(200);
    }

    public void rightSound() {
        if (isSoundEffect && volume != 0 && rightAnsware != null)
            rightAnsware.start();
    }
}
