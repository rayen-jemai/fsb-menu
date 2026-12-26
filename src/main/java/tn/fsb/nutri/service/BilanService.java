package tn.fsb.nutri.service;

import tn.fsb.nutri.dao.DailyLogDao;
import tn.fsb.nutri.dao.NutritionGoalDao;
import tn.fsb.nutri.model.DailyLog;
import tn.fsb.nutri.model.Menu;
import tn.fsb.nutri.model.NutritionGoal;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for personal nutrition goals and daily nutritional balance assessment.
 */
public class BilanService {

    private final NutritionGoalDao goalDao = new NutritionGoalDao();
    private final DailyLogDao logDao = new DailyLogDao();

    public NutritionGoal getOrCreateGoal(int userId) {
        NutritionGoal goal = goalDao.findByUserId(userId);
        if (goal == null) {
            goal = goalDao.upsert(new NutritionGoal(userId));
        }
        return goal;
    }

    public NutritionGoal saveGoal(int userId, double calories, double proteines, double glucides, double lipides) {
        if (calories <= 0 || calories > 15000) {
            throw new ServiceException("L'objectif calorique doit etre compris entre 1 et 15 000 kcal.");
        }
        if (proteines < 0 || glucides < 0 || lipides < 0) {
            throw new ServiceException("Les objectifs en macronutriments ne peuvent pas etre negatifs.");
        }
        NutritionGoal goal = new NutritionGoal(userId);
        goal.setTargetCalories(calories);
        goal.setTargetProteines(proteines);
        goal.setTargetGlucides(glucides);
        goal.setTargetLipides(lipides);
        return goalDao.upsert(goal);
    }

    public void recordDailySnapshot(int userId, Menu menu) {
        if (menu == null) {
            return;
        }
        DailyLog log = new DailyLog();
        log.setUserId(userId);
        log.setLogDate(Date.valueOf(LocalDate.now()));
        log.setTotalCalories(menu.getTotalCalories());
        log.setTotalGlucides(menu.getTotalGlucides());
        log.setTotalProteines(menu.getTotalProteines());
        log.setTotalLipides(menu.getTotalLipides());
        logDao.upsert(log);
    }

    public List<DailyLog> getRecentLogs(int userId, int limit) {
        return logDao.findRecentByUserId(userId, limit);
    }
}
