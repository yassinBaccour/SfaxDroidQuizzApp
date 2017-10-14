package com.islammicapp.islamicquizz.beans;

import java.util.ArrayList;

public class PlayQuizQuestion {
    private String question;
    private ArrayList<String> options = new ArrayList<String>();
    private String trueAns;

    public PlayQuizQuestion(String question) {
        super();
        this.question = question;
    }


    public String getQuestion() {
        return question;
    }

    public boolean addOption(String option) {
        return this.options.add(option);
    }


    public ArrayList<String> getOptions() {
        return options;
    }

    public String getTrueAns() {
        return trueAns;
    }

    public void setTrueAns(String trueAns) {
        this.trueAns = trueAns;
    }

    @Override
    public String toString() {
        return "Question: " + question + " OptionS: " + options;
    }


}
