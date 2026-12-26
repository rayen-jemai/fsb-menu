package tn.fsb.nutri.service;

import tn.fsb.nutri.dao.CategoryDao;
import tn.fsb.nutri.dao.RepasDao;
import tn.fsb.nutri.model.Category;
import tn.fsb.nutri.model.Repas;
import tn.fsb.nutri.util.InputValidator;

import java.util.List;

/**
 * Business logic for browsing, filtering, and managing meals in the catalogue.
 */
public class CatalogueService {

    private final RepasDao repasDao = new RepasDao();
    private final CategoryDao categoryDao = new CategoryDao();

    public List<Repas> searchMeals(String search, String category, Double minCal, Double maxCal,
                                   String sortBy, boolean includeInactive) {
        return repasDao.findFiltered(search, category, minCal, maxCal, sortBy, includeInactive);
    }

    public Repas getMealById(int id, boolean includeInactive) {
        Repas r = repasDao.findById(id);
        if (r == null) {
            return null;
        }
        if (!includeInactive && !r.isActive()) {
            return null;
        }
        return r;
    }

    public List<Category> getAllCategories() {
        return categoryDao.findAll();
    }

    public Repas saveMeal(Integer id, String nom, int categoryId, double glucides, double proteines,
                          double lipides, String imageUrl, String description, boolean active) {
        String cleanNom = InputValidator.trimToNull(nom);
        if (cleanNom == null || cleanNom.length() < 2 || cleanNom.length() > 120) {
            throw new ServiceException("Le nom du repas doit contenir entre 2 et 120 caracteres.");
        }
        Category cat = categoryDao.findById(categoryId);
        if (cat == null) {
            throw new ServiceException("Categorie invalide.");
        }
        if (glucides < 0 || proteines < 0 || lipides < 0) {
            throw new ServiceException("Les valeurs nutritionnelles ne peuvent pas etre negatives.");
        }

        Repas r = new Repas();
        r.setNom(cleanNom);
        r.setCategoryId(categoryId);
        r.setCategorie(cat.getName());
        r.setGlucides(glucides);
        r.setProteines(proteines);
        r.setLipides(lipides);
        r.setImageUrl(InputValidator.sanitizeImageUrl(imageUrl));
        String cleanDesc = InputValidator.trimToNull(description);
        if (cleanDesc != null && cleanDesc.length() > 500) {
            cleanDesc = cleanDesc.substring(0, 500);
        }
        r.setDescription(cleanDesc);
        r.setActive(active);

        if (id == null) {
            return repasDao.create(r);
        } else {
            if (repasDao.findById(id) == null) {
                throw new ServiceException("Repas introuvable.");
            }
            r.setId(id);
            repasDao.update(r);
            return repasDao.findById(id);
        }
    }

    public void toggleActive(int id) {
        if (repasDao.findById(id) == null) {
            throw new ServiceException("Repas introuvable.");
        }
        repasDao.toggleActive(id);
    }

    public void deleteMeal(int id) {
        if (repasDao.findById(id) == null) {
            throw new ServiceException("Repas introuvable.");
        }
        repasDao.delete(id);
    }
}
