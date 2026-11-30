package controller.lifecyclemanager;

import model.weather.Weather;
import model.weather.WeatherType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class GameManager {
    private static final class Holder {
        static final GameManager INSTANCE = new GameManager();
    }
    public static GameManager getInstance() {
        return Holder.INSTANCE;
    }
    private GameManager() {
        reset();
    }

    private int currentDay;
    private int consecutiveLostDays;
    private Weather currentWeather;
    private GameStatus status;
    private final List<DayObserver> observers = new ArrayList<>();

    public void addObserver(DayObserver observer) {
        Objects.requireNonNull(observer, "Observer must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public int getCurrentDay() {
        return currentDay;
    }
    public void setCurrentDay(int day) {
        this.currentDay = Math.max(1, day);
    }
    int getConsecutiveLostDays() {
        return consecutiveLostDays;
    }

    /** Record one completed day's outcome and return the length of the current losing streak. */
    int recordDayResult(GameStatus result) {
        if (result == GameStatus.LOST) {
            consecutiveLostDays++;
        } else {
            consecutiveLostDays = 0;
        }
        return consecutiveLostDays;
    }

    void restoreDayProgress(int day, int lostDays) {
        int restoredDay = Math.max(1, day);
        if (lostDays < 0 || lostDays >= restoredDay) {
            throw new IllegalArgumentException("Invalid bankruptcy streak for the saved day");
        }
        currentDay = restoredDay;
        consecutiveLostDays = lostDays;
    }

    public Weather getCurrentWeather() {
        return currentWeather;
    }
    public void setCurrentWeather(Weather currentWeather) {
        this.currentWeather = currentWeather;
    }

    public GameStatus getStatus() {
        return status;
    }
    public void setStatus(GameStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public void reset() {
        observers.clear();
        currentDay = 1;
        consecutiveLostDays = 0;
        currentWeather = Weather.of(WeatherType.SUNNY);
        status = GameStatus.RUNNING;
    }

    public void advanceDay() {
        if (status != GameStatus.RUNNING) {
            return;
        }
        List<DayObserver> snapshot = new ArrayList<>(observers);
        for (DayObserver obs : snapshot) {
            obs.dayEnded();
        }
        currentDay++;
    }
}
