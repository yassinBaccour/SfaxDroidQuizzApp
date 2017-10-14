package com.islammicapp.islamicquizz.beans;

import java.util.List;

import com.islammicapp.islamicquizz.beans.PlayQuizQuestion;
import com.islammicapp.islamicquizz.beans.QuestionsDAO;

public class QuestionHandler {
	QuestionsDAO questions;
	public QuestionHandler(String packageName,int levelNo) {
		levelNo++;
	    questions = new QuestionsDAO(packageName);
	}
	public QuestionHandler(String packageName) {
	    questions = new QuestionsDAO(packageName);
	}
	public List<PlayQuizQuestion> getAllGameQuestion()
	{
		return questions.getAllGameQuestion();
	}
	
}
