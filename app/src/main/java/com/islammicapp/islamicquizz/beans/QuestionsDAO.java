package com.islammicapp.islamicquizz.beans;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;


public class QuestionsDAO {
	private String packageName;
	private static final String DATABASE_NAME = "database.db";

	public QuestionsDAO(String packageName) {
		this.packageName = packageName;
	}

	public List<PlayQuizQuestion> getFourOptionQuestionRendom(int noOfQuestion,
			int level) {
		List<PlayQuizQuestion> playQuizquestions = new ArrayList<PlayQuizQuestion>();
		String sql = "select *  FROM questions WHERE quiz_level = " + level
				+ " ORDER BY RANDOM() LIMIT " + noOfQuestion;
		SQLiteDatabase db = SQLiteDatabase.openDatabase("/data/data/"
				+ packageName + "/databases/" + DATABASE_NAME, null, 0);
		Cursor cursor = db.rawQuery(sql, null);
		if (cursor.moveToFirst()) {
			do {
				PlayQuizQuestion question = new PlayQuizQuestion(
						cursor.getString(cursor.getColumnIndex("question")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_a")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_b")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_c")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_d")));
				String rightAns = cursor.getString(cursor
						.getColumnIndex("right_ans"));

				if (rightAns.trim().equalsIgnoreCase("A")) {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_a")));
				} else if (rightAns.trim().equalsIgnoreCase("B")) {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_b")));
				} else if (rightAns.trim().equalsIgnoreCase("C")) {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_c")));
				} else {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_d")));
				}
				if (question.getOptions().size() == 4) {
					playQuizquestions.add(question);
				}
			} while (cursor.moveToNext());
		}
		cursor.close();
		db.close();
		Collections.shuffle(playQuizquestions);
		playQuizquestions = playQuizquestions.subList(0, noOfQuestion);
		return playQuizquestions;
	}

	public List<PlayQuizQuestion> getAllGameQuestion() {
		List<PlayQuizQuestion> playQuizquestions = new ArrayList<PlayQuizQuestion>();
		String sql = "select * FROM questions ";
		SQLiteDatabase db = SQLiteDatabase.openDatabase("/data/data/"
				+ packageName + "/databases/" + DATABASE_NAME, null, 0);
		Cursor cursor = db.rawQuery(sql, null);
		if (cursor.moveToFirst()) {
			do {
				PlayQuizQuestion question = new PlayQuizQuestion(
						cursor.getString(cursor.getColumnIndex("question")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_a")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_b")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_c")));
				question.addOption(cursor.getString(cursor
						.getColumnIndex("option_d")));

				String rightAns = cursor.getString(cursor
						.getColumnIndex("right_ans"));

				if (rightAns.equalsIgnoreCase("A")) {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_a")));
				} else if (rightAns.equalsIgnoreCase("B")) {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_b")));
				} else if (rightAns.equalsIgnoreCase("C")) {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_c")));
				} else {
					question.setTrueAns(cursor.getString(cursor
							.getColumnIndex("option_d")));
				}

				if (question.getOptions().size() == 4) {
					playQuizquestions.add(question);
				}
			} while (cursor.moveToNext());
		}
		cursor.close();
		db.close();
		return playQuizquestions;
	}
}
