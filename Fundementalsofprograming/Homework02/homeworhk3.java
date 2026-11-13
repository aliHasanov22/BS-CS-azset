package Homework02;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Queue;
import java.util.Stack;

class Workout {
    private final String date;
    private final String activityType;
    private final int durationMinutes;
    private final int caloriesBurned;

    public Workout(String date, String activityType, int durationMinutes, int caloriesBurned) {
        this.date = Objects.requireNonNull(date, "date cannot be null");
        this.activityType = Objects.requireNonNull(activityType, "activityType cannot be null");
        if (durationMinutes < 0 || caloriesBurned < 0) {
            throw new IllegalArgumentException("Duration and calories cannot be negative");
        }
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
    }

    public String getDate() {
        return date;
    }

    public String getActivityType() {
        return activityType;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getCaloriesBurned() {
        return caloriesBurned;
    }

    @Override
    public String toString() {
        return "Workout{date='" + date + "', activityType='" + activityType
                + "', durationMinutes=" + durationMinutes
                + ", caloriesBurned=" + caloriesBurned + "}";
    }
}

class FitnessLog {
    private final List<Workout> workouts = new ArrayList<>();
    private final Queue<Workout> workoutPlan = new ArrayDeque<>();
    private final Stack<Workout> historyStack = new Stack<>();

    public void logWorkout(Workout workout) {
        Objects.requireNonNull(workout, "workout cannot be null");
        workouts.add(workout);
        historyStack.push(workout);
    }

    public boolean undoLastLog() {
        if (historyStack.empty()) {
            return false;
        }

        Workout lastLoggedWorkout = historyStack.pop();
        ListIterator<Workout> iterator = workouts.listIterator(workouts.size());
        while (iterator.hasPrevious()) {
            if (iterator.previous() == lastLoggedWorkout) {
                iterator.remove();
                break;
            }
        }
        return true;
    }

    public void addPlannedWorkout(Workout workout) {
        workoutPlan.add(Objects.requireNonNull(workout, "workout cannot be null"));
    }

    public Workout completeNextPlannedWorkout() {
        Workout nextWorkout = workoutPlan.poll();
        if (nextWorkout != null) {
            logWorkout(nextWorkout);
        }
        return nextWorkout;
    }

    public List<Workout> findWorkoutsByDate(String date) {
        List<Workout> matches = new ArrayList<>();
        for (Workout workout : workouts) {
            if (workout.getDate().equals(date)) {
                matches.add(workout);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    public int calculateTotalCalories() {
        int total = 0;
        for (Workout workout : workouts) {
            total = Math.addExact(total, workout.getCaloriesBurned());
        }
        return total;
    }

    public int purgeWorkoutsBelowCalories(int threshold) {
        int originalSize = workouts.size();
        workouts.removeIf(workout -> workout.getCaloriesBurned() < threshold);
        int removedCount = originalSize - workouts.size();
        historyStack.removeIf(workout -> workout.getCaloriesBurned() < threshold);
        return removedCount;
    }

    public List<Workout> getWorkouts() {
        return Collections.unmodifiableList(new ArrayList<>(workouts));
    }

    public List<Workout> getPlannedWorkouts() {
        return Collections.unmodifiableList(new ArrayList<>(workoutPlan));
    }
}

public class homeworhk3 {
    public static void main(String[] args) {
        FitnessLog log = new FitnessLog();
        check(log.undoLastLog() == false, "Undo should be safe with an empty history");
        check(log.completeNextPlannedWorkout() == null, "Completion should be safe with an empty plan");

        Workout first = new Workout("2026-10-06", "Run", 30, 250);
        Workout second = new Workout("2026-10-06", "Swim", 40, 400);
        Workout third = new Workout("2026-10-07", "Walk", 20, 100);
        log.logWorkout(first);
        log.logWorkout(second);
        log.logWorkout(third);
        check(log.findWorkoutsByDate("2026-10-06").size() == 2, "Date search should return every match");
        check(log.calculateTotalCalories() == 750, "Total calories should include all logged workouts");

        check(log.undoLastLog(), "First undo should succeed");
        check(log.getWorkouts().get(1) == second, "Undo should remove the latest log (LIFO)");
        check(log.undoLastLog(), "Second undo should succeed");
        check(log.getWorkouts().size() == 1 && log.getWorkouts().get(0) == first,
                "Repeated undo should continue in LIFO order");

        FitnessLog planLog = new FitnessLog();
        Workout plannedFirst = new Workout("2026-10-08", "Skate", 25, 180);
        Workout plannedSecond = new Workout("2026-10-09", "Slide", 35, 300);
        planLog.addPlannedWorkout(plannedFirst);
        planLog.addPlannedWorkout(plannedSecond);
        check(planLog.completeNextPlannedWorkout() == plannedFirst, "Plan should complete in FIFO order");
        check(planLog.getWorkouts().get(0) == plannedFirst, "Completed planned workouts should be logged");
        check(planLog.completeNextPlannedWorkout() == plannedSecond, "Second plan item should complete next");
        check(planLog.undoLastLog() && planLog.getWorkouts().get(0) == plannedFirst,
                "Undo should remain LIFO after FIFO plan completion");

        FitnessLog purgeLog = new FitnessLog();
        Workout lowCalories = new Workout("2026-10-10", "Stretch", 10, 50);
        Workout mediumCalories = new Workout("2026-10-11", "Cycle", 20, 150);
        Workout highCalories = new Workout("2026-10-12", "Row", 30, 300);
        purgeLog.logWorkout(lowCalories);
        purgeLog.logWorkout(mediumCalories);
        purgeLog.logWorkout(highCalories);
        check(purgeLog.purgeWorkoutsBelowCalories(50) == 0, "Purge should handle no matches");
        check(purgeLog.purgeWorkoutsBelowCalories(100) == 1,
                "Purge should remove matching low-calorie workouts");
        check(purgeLog.getWorkouts().size() == 2 && purgeLog.getWorkouts().get(0) == mediumCalories,
                "Purge should preserve workouts at or above the threshold");
        check(purgeLog.undoLastLog() && purgeLog.getWorkouts().size() == 1
                        && purgeLog.getWorkouts().get(0) == mediumCalories,
                "Undo history should remain consistent after purging");
        check(purgeLog.purgeWorkoutsBelowCalories(301) == 1, "Purge should remove all remaining matches");
        check(purgeLog.getWorkouts().isEmpty(), "All qualifying workouts should be removed");

        System.out.println("All FitnessLog checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
