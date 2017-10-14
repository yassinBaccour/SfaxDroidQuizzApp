package com.islammicapp.islamicquizz.beans;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by yassin baccour on 26/07/2016.
 */
public class Compagne {
    public List<GameLevel> Levels;
    public List<QuestionReponse> AllQuestion;
    public int nbLevel;

    public Compagne() {
        Levels = new ArrayList<GameLevel>();
        AllQuestion = new ArrayList<QuestionReponse>();
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        AllQuestion.add(new QuestionReponse());
        //FIXME GetALLQuestion

        for (int i = 0; i <= nbLevel; nbLevel++) {

            List<QuestionReponse> QuestionToAdd = new ArrayList<QuestionReponse>();
            for (int j = 0; j <= AllQuestion.size(); j++) {
                if (AllQuestion.get(j).getLevel() == i)
                    QuestionToAdd.add(AllQuestion.get(j));
            }
            GameLevel level_1 = new GameLevel(i, QuestionToAdd);
            Levels.add(level_1);
        }
    }

    public GameLevel GetLevel(int level) {
        for (GameLevel lev : Levels) {
            if (lev.getLevel() == level)
                return lev;
        }
        return null;
    }
}
