package tn.fsb.nutri.service;

import tn.fsb.nutri.dao.MenuDao;
import tn.fsb.nutri.dao.RepasDao;
import tn.fsb.nutri.dao.UserDao;
import tn.fsb.nutri.model.Role;
import tn.fsb.nutri.model.User;

import java.util.List;

/**
 * Administrative operations: KPIs, user role/status management.
 */
public class AdminService {

    private final UserDao userDao = new UserDao();
    private final RepasDao repasDao = new RepasDao();
    private final MenuDao menuDao = new MenuDao();

    public DashboardStats getDashboardStats() {
        return new DashboardStats(
                userDao.countAll(),
                userDao.countActive(),
                repasDao.countAll(),
                menuDao.countAllMenus(),
                repasDao.findTopPopular(5)
        );
    }

    public List<User> listAllUsers() {
        return userDao.findAll();
    }

    public void toggleUserActive(int actingAdminId, int targetUserId) {
        if (actingAdminId == targetUserId) {
            throw new ServiceException("Vous ne pouvez pas suspendre ou desactiver votre propre compte.");
        }
        User target = userDao.findById(targetUserId);
        if (target == null) {
            throw new ServiceException("Utilisateur introuvable.");
        }
        userDao.updateActive(targetUserId, !target.isActive());
    }

    public void changeUserRole(int actingAdminId, int targetUserId, Role newRole) {
        if (actingAdminId == targetUserId) {
            throw new ServiceException("Vous ne pouvez pas modifier votre propre role.");
        }
        User target = userDao.findById(targetUserId);
        if (target == null) {
            throw new ServiceException("Utilisateur introuvable.");
        }
        userDao.updateRole(targetUserId, newRole);
    }

    public static class DashboardStats {
        private final int totalUsers;
        private final int activeUsers;
        private final int totalMeals;
        private final int totalMenus;
        private final List<RepasDao.PopularMealStat> topMeals;

        public DashboardStats(int totalUsers, int activeUsers, int totalMeals, int totalMenus,
                              List<RepasDao.PopularMealStat> topMeals) {
            this.totalUsers = totalUsers;
            this.activeUsers = activeUsers;
            this.totalMeals = totalMeals;
            this.totalMenus = totalMenus;
            this.topMeals = topMeals;
        }

        public int getTotalUsers() {
            return totalUsers;
        }

        public int getActiveUsers() {
            return activeUsers;
        }

        public int getTotalMeals() {
            return totalMeals;
        }

        public int getTotalMenus() {
            return totalMenus;
        }

        public List<RepasDao.PopularMealStat> getTopMeals() {
            return topMeals;
        }
    }
}
