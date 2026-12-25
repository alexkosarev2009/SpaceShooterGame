package ru.k1riesshka.spaceshooter.utilities;

import com.badlogic.gdx.utils.TimeUtils;

import java.util.ArrayList;

import ru.k1riesshka.spaceshooter.constants.GameSettings;
import ru.k1riesshka.spaceshooter.constants.GameState;

public class SessionManager {

    private long nextTrashSpawnTime;
    private long sessionStartTime;

    public int getScore() {
        return score;
    }

    private int score = 0;
    public void updateScore(int score) {
        this.score = score;
    }
    public void endGame() {
        state = GameState.OVER;
        ArrayList<Integer> recordsTable = MemoryManager.loadRecordsTable();
        if (recordsTable == null) {
            recordsTable = new ArrayList<>();
        }
        int foundIdx = 0;
        for (; foundIdx < recordsTable.size(); foundIdx++) {
            if (recordsTable.get(foundIdx) < getScore() ) break;
        }
        recordsTable.add(foundIdx, getScore());
        MemoryManager.saveTableOfRecords(recordsTable);
    }

    public GameState getState() {
        return state;
    }

    private GameState state;
    private long lastPauseTime;

    public void startGame() {
        state = GameState.PLAYING;
        sessionStartTime = TimeUtils.millis();
        nextTrashSpawnTime = sessionStartTime + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN
            * getTrashPeriodCoolDown());
    }

    public boolean shouldSpawnTrash() {
        if (nextTrashSpawnTime <= TimeUtils.millis()) {
            nextTrashSpawnTime = TimeUtils.millis() + (long) (GameSettings.STARTING_TRASH_APPEARANCE_COOL_DOWN
                * getTrashPeriodCoolDown());
            return true;
        }
        return false;
    }

    private float getTrashPeriodCoolDown() {
        float factor = 1f / (1f + score * 0.015f);
        return Math.max(0.35f, factor);
    }
    public float getSpeedMultiplier() {
        return Math.min(2.2f, 1f + (score * 0.004f));
    }

    public void pauseGame() {
        state = GameState.PAUSED;
        lastPauseTime = TimeUtils.millis();
    }
    public void resumeGame() {
        state = GameState.PLAYING;
        sessionStartTime += TimeUtils.millis() - lastPauseTime;
    }
}
