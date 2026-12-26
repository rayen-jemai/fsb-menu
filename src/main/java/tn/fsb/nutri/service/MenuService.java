package tn.fsb.nutri.service;

import tn.fsb.nutri.dao.MenuDao;
import tn.fsb.nutri.dao.RepasDao;
import tn.fsb.nutri.model.LigneMenu;
import tn.fsb.nutri.model.Menu;
import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.model.Repas;

import java.util.Locale;

/**
 * Business logic for user-scoped daily menu operations.
 */
public class MenuService {

    public static final int MAX_PORTIONS_PER_LINE = 20;

    private final MenuDao menuDao = new MenuDao();
    private final RepasDao repasDao = new RepasDao();

    public Menu getUserMenu(int userId) {
        return menuDao.findOrCreateCurrentMenu(userId);
    }

    public Menu addMeal(int userId, int repasId, int portions) {
        if (portions < 1 || portions > MAX_PORTIONS_PER_LINE) {
            throw new ServiceException("Le nombre de portions doit etre compris entre 1 et " + MAX_PORTIONS_PER_LINE + ".");
        }
        Repas repas = repasDao.findById(repasId);
        if (repas == null || !repas.isActive()) {
            throw new ServiceException("Ce repas n'est pas disponible.");
        }
        Menu menu = menuDao.findOrCreateCurrentMenu(userId);
        menuDao.addOrIncrementLine(menu.getId(), repasId, portions, MAX_PORTIONS_PER_LINE);
        return menuDao.findOrCreateCurrentMenu(userId);
    }

    public Menu updatePortions(int userId, int repasId, int portions) {
        if (portions < 0 || portions > MAX_PORTIONS_PER_LINE) {
            throw new ServiceException("Le nombre de portions doit etre compris entre 0 et " + MAX_PORTIONS_PER_LINE + ".");
        }
        Menu menu = menuDao.findOrCreateCurrentMenu(userId);
        menuDao.setLinePortions(menu.getId(), repasId, portions);
        return menuDao.findOrCreateCurrentMenu(userId);
    }

    public Menu removeMeal(int userId, int repasId) {
        Menu menu = menuDao.findOrCreateCurrentMenu(userId);
        menuDao.removeLine(menu.getId(), repasId);
        return menuDao.findOrCreateCurrentMenu(userId);
    }

    public Menu clearMenu(int userId) {
        Menu menu = menuDao.findOrCreateCurrentMenu(userId);
        menuDao.clearMenu(menu.getId());
        return menuDao.findOrCreateCurrentMenu(userId);
    }

    public String exportCsv(Menu menu, NutritionGoal goal) {
        StringBuilder sb = new StringBuilder();
        sb.append("Repas;Categorie;Portions;Glucides (g);Proteines (g);Lipides (g);Calories (kcal)\n");
        for (LigneMenu l : menu.getLignes()) {
            sb.append(escapeCsv(l.getRepas().getNom())).append(';')
              .append(escapeCsv(l.getRepas().getCategorie())).append(';')
              .append(l.getPortions()).append(';')
              .append(String.format(Locale.US, "%.1f", l.getTotalGlucides())).append(';')
              .append(String.format(Locale.US, "%.1f", l.getTotalProteines())).append(';')
              .append(String.format(Locale.US, "%.1f", l.getTotalLipides())).append(';')
              .append(String.format(Locale.US, "%.1f", l.getTotalCalories())).append('\n');
        }
        sb.append("TOTAL;;")
          .append(menu.getTotalPortions()).append(';')
          .append(String.format(Locale.US, "%.1f", menu.getTotalGlucides())).append(';')
          .append(String.format(Locale.US, "%.1f", menu.getTotalProteines())).append(';')
          .append(String.format(Locale.US, "%.1f", menu.getTotalLipides())).append(';')
          .append(String.format(Locale.US, "%.1f", menu.getTotalCalories())).append('\n');
        if (goal != null) {
            sb.append("OBJECTIF;;;")
              .append(String.format(Locale.US, "%.1f", goal.getTargetGlucides())).append(';')
              .append(String.format(Locale.US, "%.1f", goal.getTargetProteines())).append(';')
              .append(String.format(Locale.US, "%.1f", goal.getTargetLipides())).append(';')
              .append(String.format(Locale.US, "%.1f", goal.getTargetCalories())).append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\"", "\"\"");
        if (sanitized.contains(";") || sanitized.contains("\"") || sanitized.contains("\n")) {
            return "\"" + sanitized + "\"";
        }
        return sanitized;
    }
}
