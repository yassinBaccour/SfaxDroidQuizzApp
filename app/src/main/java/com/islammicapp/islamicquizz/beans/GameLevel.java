package com.islammicapp.islamicquizz.beans;

import java.util.List;

/**
 * Created by yassin baccour on 22/07/2016.
 */

public class GameLevel {
    public List<QuestionReponse> listeQuestion;
    public int level;

    public GameLevel(int level, List<QuestionReponse> listeQuestion) {
        this.level = level;
        this.listeQuestion = listeQuestion;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public List<QuestionReponse> getListeQuestion() {
        return listeQuestion;
    }

    public void setListeQuestion(List<QuestionReponse> listeQuestion) {
        this.listeQuestion = listeQuestion;
    }
}
