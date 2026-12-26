package tn.fsb.nutri.model;

import java.io.Serializable;

/**
 * Single meal line inside a user's daily menu.
 */
public class LigneMenu implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int menuId;
    private Repas repas;
    private int portions;

    public LigneMenu() {
    }

    public LigneMenu(Repas repas, int portions) {
        this.repas = repas;
        this.portions = portions;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }

    public Repas getRepas() {
        return repas;
    }

    public void setRepas(Repas repas) {
        this.repas = repas;
    }

    public int getPortions() {
        return portions;
    }

    public void setPortions(int portions) {
        this.portions = portions;
    }

    public double getTotalGlucides() {
        return repas == null ? 0.0 : repas.getGlucides() * portions;
    }

    public double getTotalProteines() {
        return repas == null ? 0.0 : repas.getProteines() * portions;
    }

    public double getTotalLipides() {
        return repas == null ? 0.0 : repas.getLipides() * portions;
    }

    public double getTotalCalories() {
        return repas == null ? 0.0 : repas.getCalories() * portions;
    }
}
