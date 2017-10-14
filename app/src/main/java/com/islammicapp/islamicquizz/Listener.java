package com.islammicapp.islamicquizz;

import com.islammicapp.islamicquizz.beans.GameData;

public interface Listener {

    void unlockAchievement(int achievementId, String fallbackString);

    void updateLeaderboards(int finalScore);

    void updateNormalGameScore(int finalScore);

    void updateLeaderboardsVsTime(int finalScore);

    void updateLeaderboardsQuran(int finalScore);

    GameData getGameData();

    void SetButtonDesactived(boolean isDesactived);

    void updateLeaderboardsLevelQuran(int finalScore);

    void updateLeaderboardsLevelVsTime(int finalScore);

    void updateLeaderboardsTrueOrFalse(int finalScore);

    void ReturnToHomeActivityFromNormalGameAndDispalyPopUp();

    void ReturnToHomeActivityFromTrueAndFalseGameAndDispalyPopUp();
}