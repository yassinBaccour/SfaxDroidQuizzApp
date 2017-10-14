package com.islammicapp.islamicquizz.beans;

/**
 * Created by yassin baccour on 26/07/2016.
 */
public class QuestionReponse {
    public WithTimer isWithTime;
    public GameType Type;
    public String question;
    public String reponse1;
    public String reponse2;
    public String reponse3;
    public String reponse4;
    public String reponseCorrecte;
    public int level;

    public QuestionReponse(){}

    public QuestionReponse(int level, WithTimer isWithTime, GameType type, String question, String reponse1, String reponse2, String reponse3, String reponse4, String reponseCorrecte) {
        this.level = level;
        this.isWithTime = isWithTime;
        Type = type;
        this.question = question;
        this.reponse1 = reponse1;
        this.reponse2 = reponse2;
        this.reponse3 = reponse3;
        this.reponse4 = reponse4;
        this.reponseCorrecte = reponseCorrecte;
    }

    public QuestionReponse(WithTimer isWithTime, GameType type, String question, String reponseCorrecte) {
        this.isWithTime = isWithTime;
        Type = type;
        this.question = question;
        this.reponse1 = "True";
        this.reponse2 = "False";
        this.reponseCorrecte = reponseCorrecte;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public WithTimer getIsWithTime() {
        return isWithTime;
    }

    public void setIsWithTime(WithTimer isWithTime) {
        this.isWithTime = isWithTime;
    }

    public GameType getType() {
        return Type;
    }

    public void setType(GameType type) {
        Type = type;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getReponse1() {
        return reponse1;
    }

    public void setReponse1(String reponse1) {
        this.reponse1 = reponse1;
    }

    public String getReponse2() {
        return reponse2;
    }

    public void setReponse2(String reponse2) {
        this.reponse2 = reponse2;
    }

    public String getReponse3() {
        return reponse3;
    }

    public void setReponse3(String reponse3) {
        this.reponse3 = reponse3;
    }

    public String getReponse4() {
        return reponse4;
    }

    public void setReponse4(String reponse4) {
        this.reponse4 = reponse4;
    }

    public String getReponseCorrecte() {
        return reponseCorrecte;
    }

    public void setReponseCorrecte(String reponseCorrecte) {
        this.reponseCorrecte = reponseCorrecte;
    }
}
