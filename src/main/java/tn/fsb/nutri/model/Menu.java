package tn.fsb.nutri.model;

import java.io.Serializable;
import java.sql.Date;
import java.util.ArrayList;

/**
 * User's daily menu composed of multiple LigneMenu items.
 */
public class Menu implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String nom = "Menu du jour";
    private Date menuDate;
    private ArrayList<LigneMenu> lignes;

    public Menu() {
        this.lignes = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Date getMenuDate() {
        return menuDate;
    }

    public void setMenuDate(Date menuDate) {
        this.menuDate = menuDate;
    }

    public ArrayList<LigneMenu> getLignes() {
        return lignes;
    }

    public void setLignes(ArrayList<LigneMenu> lignes) {
        this.lignes = lignes != null ? lignes : new ArrayList<>();
    }

    public void ajouter(Repas r, int portions) {
        if (r == null || portions <= 0) {
            return;
        }
        for (LigneMenu ligne : this.lignes) {
            if (ligne.getRepas() != null && ligne.getRepas().getId() == r.getId()) {
                ligne.setPortions(ligne.getPortions() + portions);
                return;
            }
        }
        this.lignes.add(new LigneMenu(r, portions));
    }

    public void retirer(int id) {
        for (int i = 0; i < this.lignes.size(); i++) {
            LigneMenu ligne = this.lignes.get(i);
            if (ligne.getRepas() != null && ligne.getRepas().getId() == id) {
                this.lignes.remove(i);
                return;
            }
        }
    }

    public void vider() {
        this.lignes.clear();
    }

    public double getTotalGlucides() {
        double total = 0.0;
        for (LigneMenu ligne : this.lignes) {
            total += ligne.getTotalGlucides();
        }
        return total;
    }

    public double getTotalProteines() {
        double total = 0.0;
        for (LigneMenu ligne : this.lignes) {
            total += ligne.getTotalProteines();
        }
        return total;
    }

    public double getTotalLipides() {
        double total = 0.0;
        for (LigneMenu ligne : this.lignes) {
            total += ligne.getTotalLipides();
        }
        return total;
    }

    public double getTotalCalories() {
        double total = 0.0;
        for (LigneMenu ligne : this.lignes) {
            total += ligne.getTotalCalories();
        }
        return total;
    }

    public int getTotalPortions() {
        int total = 0;
        for (LigneMenu ligne : this.lignes) {
            total += ligne.getPortions();
        }
        return total;
    }

    public boolean isVide() {
        return this.lignes.isEmpty();
    }
}
