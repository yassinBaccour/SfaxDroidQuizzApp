package com.islammicapp.islamicquizz.utils;

import android.content.Context;

import com.islammicapp.islamicquizz.beans.GameType;
import com.islammicapp.islamicquizz.beans.QuestionReponse;
import com.islammicapp.islamicquizz.beans.WithTimer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Created by yassin baccour on 28/12/2016.
 */

public class FileUtils {
    Context mContext;
    public FileUtils(Context context) {
        this.mContext = context;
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
}
