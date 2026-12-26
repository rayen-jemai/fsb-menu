package tn.fsb.nutri.service;

import tn.fsb.nutri.dao.NutritionGoalDao;
import tn.fsb.nutri.dao.UserDao;
import tn.fsb.nutri.model.NutritionGoal;
import tn.fsb.nutri.model.Role;
import tn.fsb.nutri.model.User;
import tn.fsb.nutri.util.InputValidator;
import tn.fsb.nutri.util.PasswordHasher;

/**
 * Handles user registration, authentication, profile updates, and password changes.
 */
public class AuthService {

    private final UserDao userDao = new UserDao();
    private final NutritionGoalDao goalDao = new NutritionGoalDao();

    public User register(String username, String email, String displayName, String password, String confirmPassword) {
        if (!InputValidator.isValidUsername(username)) {
            throw new ServiceException("Le nom d'utilisateur doit contenir entre 3 et 30 caracteres (lettres, chiffres, _, ., -).");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new ServiceException("Veuillez saisir une adresse email valide.");
        }
        String cleanName = InputValidator.trimToNull(displayName);
        if (cleanName == null || cleanName.length() < 2 || cleanName.length() > 100) {
            throw new ServiceException("Le nom affiche doit contenir entre 2 et 100 caracteres.");
        }
        if (!InputValidator.isStrongPassword(password)) {
            throw new ServiceException("Le mot de passe doit contenir au moins 8 caracteres, dont une lettre et un chiffre.");
        }
        if (!password.equals(confirmPassword)) {
            throw new ServiceException("La confirmation du mot de passe ne correspond pas.");
        }

        String cleanUsername = username.trim();
        String cleanEmail = email.trim().toLowerCase();

        if (userDao.findByUsername(cleanUsername) != null) {
            throw new ServiceException("Ce nom d'utilisateur est deja utilise.");
        }
        if (userDao.findByEmail(cleanEmail) != null) {
            throw new ServiceException("Cette adresse email est deja associee a un compte.");
        }

        User user = new User();
        user.setUsername(cleanUsername);
        user.setEmail(cleanEmail);
        user.setDisplayName(cleanName);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setRole(Role.USER); // Never allow self-registration as ADMIN
        user.setActive(true);

        User created = userDao.create(user);
        goalDao.upsert(new NutritionGoal(created.getId()));
        return created;
    }

    public User authenticate(String identifier, String password) {
        if (InputValidator.isBlank(identifier) || InputValidator.isBlank(password)) {
            throw new ServiceException("Veuillez saisir votre identifiant et votre mot de passe.");
        }
        User user = userDao.findByUsernameOrEmail(identifier.trim());
        if (user == null || !PasswordHasher.verify(password, user.getPasswordHash())) {
            throw new ServiceException("Identifiant ou mot de passe incorrect.");
        }
        if (!user.isActive()) {
            throw new ServiceException("Ce compte est suspendu. Contactez un administrateur.");
        }
        return user;
    }

    public User updateProfile(int userId, String displayName, String email) {
        String cleanName = InputValidator.trimToNull(displayName);
        if (cleanName == null || cleanName.length() < 2 || cleanName.length() > 100) {
            throw new ServiceException("Le nom affiche doit contenir entre 2 et 100 caracteres.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new ServiceException("Adresse email invalide.");
        }
        String cleanEmail = email.trim().toLowerCase();
        User existingByEmail = userDao.findByEmail(cleanEmail);
        if (existingByEmail != null && existingByEmail.getId() != userId) {
            throw new ServiceException("Cette adresse email est deja utilisee par un autre compte.");
        }
        userDao.updateProfile(userId, cleanName, cleanEmail);
        return userDao.findById(userId);
    }

    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw new ServiceException("Utilisateur introuvable.");
        }
        if (!PasswordHasher.verify(currentPassword, user.getPasswordHash())) {
            throw new ServiceException("Le mot de passe actuel est incorrect.");
        }
        if (!InputValidator.isStrongPassword(newPassword)) {
            throw new ServiceException("Le nouveau mot de passe doit contenir au moins 8 caracteres, une lettre et un chiffre.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new ServiceException("La confirmation du nouveau mot de passe ne correspond pas.");
        }
        userDao.updatePassword(userId, PasswordHasher.hash(newPassword));
    }
}
