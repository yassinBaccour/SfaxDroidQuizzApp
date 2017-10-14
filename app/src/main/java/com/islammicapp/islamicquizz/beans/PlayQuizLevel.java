package com.islammicapp.islamicquizz.beans;

import java.util.Collections;
import java.util.List;

import android.content.Context;

public class PlayQuizLevel {
	
	private int levelNo;
	private int noOfQuestion;
	private List<PlayQuizQuestion> question;
	QuestionsDAO questionsDao;
	public PlayQuizLevel(int levelNo, int noOfQuestion, Context context) {
		super();
		this.levelNo = levelNo;
		this.noOfQuestion = noOfQuestion;
		questionsDao = new QuestionsDAO(context.getPackageName());
	}
	
	public int getLevelNo() {
		return levelNo;
	}
	public int getNoOfQuestion() {
		return noOfQuestion;
	}
	public List<PlayQuizQuestion> getQuestion() {
		return question;
	}
	public void setQuestionRendomFromDatabase(){
		question = questionsDao.getFourOptionQuestionRendom(getNoOfQuestion(), getLevelNo());
		Collections.shuffle(question);
	}
}
