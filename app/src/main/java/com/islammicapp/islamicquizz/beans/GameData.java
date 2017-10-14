package com.islammicapp.islamicquizz.beans;
import android.content.SharedPreferences;
import com.islammicapp.islamicquizz.ui.activity.HomeActivity;

public class GameData {
	private int totalScore;
	private int levelCompleted;
	private int countHowManyTimePlay;
	private int countHowManyQuestionCompleted;
	private int countHowManyRightAnswareQuestion;
	
	public GameData(SharedPreferences settings){
		levelCompleted = settings.getInt(HomeActivity.LEVEL_COMPLETED, 1);
		totalScore =  settings.getInt(HomeActivity.TOTAL_SCORE, 0);
		countHowManyTimePlay = settings.getInt(HomeActivity.HOW_MANY_TIMES_PLAY_QUIZ, 0);
		countHowManyQuestionCompleted = settings.getInt(HomeActivity.COUNT_QUESTION_COMPLETED, 0);
		countHowManyRightAnswareQuestion = settings.getInt(HomeActivity.COUNT_RIGHT_ANSWARE_QUESTIONS, 0);
	}
	
	public GameData(GameData gameData) {
		levelCompleted = gameData.getLevelCompleted();
		totalScore =  gameData.getTotalScore();
		countHowManyTimePlay = gameData.getCountHowManyTimePlay();
		countHowManyQuestionCompleted = gameData.getCountHowManyQuestionCompleted();
		countHowManyRightAnswareQuestion = gameData.getCountHowManyRightAnswareQuestion();
	}
	

	public GameData() {
		// TODO Auto-generated constructor stub
	}

    
	@Override
	public String toString() {
	return "";
	}

	public void saveDataLocal(SharedPreferences settings){
		SharedPreferences.Editor editor = settings.edit();
		editor.putInt(HomeActivity.LEVEL_COMPLETED,getLevelCompleted());
		editor.putInt(HomeActivity.TOTAL_SCORE, getTotalScore());
		editor.putInt(HomeActivity.HOW_MANY_TIMES_PLAY_QUIZ,getCountHowManyTimePlay());
		editor.putInt(HomeActivity.COUNT_QUESTION_COMPLETED,getCountHowManyQuestionCompleted());
		editor.putInt(HomeActivity.COUNT_RIGHT_ANSWARE_QUESTIONS,getCountHowManyRightAnswareQuestion());
		editor.commit();
	}

    /** Returns a clone of this SaveGame object. */
    public GameData clone() {
    	GameData result = new GameData();
    	result.setCountHowManyQuestionCompleted(countHowManyQuestionCompleted);
    	result.setCountHowManyRightAnswareQuestion(countHowManyRightAnswareQuestion);
    	result.setCountHowManyTimePlay(countHowManyTimePlay);
    	result.setLevelCompleted(levelCompleted);
    	result.setTotalScore(totalScore);
    	return result;
    }
	public int getTotalScore() {
		return totalScore;
	}
	public void setTotalScore(int totalScore) {
		this.totalScore = totalScore;
	}
	public int getLevelCompleted() {
		return levelCompleted;
	}
	public void setLevelCompleted(int levelCompleted) {
		this.levelCompleted = levelCompleted;
	}
	public int getCountHowManyTimePlay() {
		return countHowManyTimePlay;
	}
	public void setCountHowManyTimePlay(int countHowManyTimePlay) {
		this.countHowManyTimePlay = countHowManyTimePlay;
	}
	public int getCountHowManyQuestionCompleted() {
		return countHowManyQuestionCompleted;
	}
	public void setCountHowManyQuestionCompleted(int countHowManyQuestionCompleted) {
		this.countHowManyQuestionCompleted = countHowManyQuestionCompleted;
	}
	public int getCountHowManyRightAnswareQuestion() {
		return countHowManyRightAnswareQuestion;
	}
	public void setCountHowManyRightAnswareQuestion(
			int countHowManyRightAnswareQuestion) {
		this.countHowManyRightAnswareQuestion = countHowManyRightAnswareQuestion;
	}
}
