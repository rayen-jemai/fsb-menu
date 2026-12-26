package tn.fsb.nutri.tags;

public class NutriUtils {

    public static double calculerCalories(double glucides, double proteines, double lipides) {
        return 4.0 * glucides + 4.0 * proteines + 9.0 * lipides;
    }

    public static String evaluerNiveau(double valeur, double objectif) {
        if (objectif <= 0) {
            return "Insuffisant";
        }
        double pourcentage = (valeur / objectif) * 100.0;
        if (pourcentage < 90.0) {
            return "Insuffisant";
        } else if (pourcentage <= 110.0) {
            return "Équilibré";
        } else {
            return "Excessif";
        }
    }
}
