package tn.fsb.nutri.model;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class Catalogue {
    private ArrayList<Repas> repas;

    public Catalogue() {
        this.repas = new ArrayList<>();
    }

    public void chargerDepuisFichier(String chemin) {
        this.repas.clear();
        if (chemin == null) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(chemin), StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length != 6) {
                    continue;
                }
                try {
                    int id = Integer.parseInt(parts[0].trim());
                    String nom = parts[1].trim();
                    String categorie = parts[2].trim();
                    double glucides = Double.parseDouble(parts[3].trim());
                    double proteines = Double.parseDouble(parts[4].trim());
                    double lipides = Double.parseDouble(parts[5].trim());

                    if (id <= 0 || nom.isEmpty() || categorie.isEmpty()
                            || glucides < 0 || proteines < 0 || lipides < 0) {
                        continue;
                    }

                    Repas r = new Repas();
                    r.setId(id);
                    r.setNom(nom);
                    r.setCategorie(categorie);
                    r.setGlucides(glucides);
                    r.setProteines(proteines);
                    r.setLipides(lipides);
                    this.repas.add(r);
                } catch (NumberFormatException e) {
                    continue;
                }
            }
        } catch (IOException e) {
            this.repas.clear();
        }
    }

    public ArrayList<Repas> getTous() {
        return new ArrayList<>(this.repas);
    }

    public ArrayList<Repas> getParCategorie(String c) {
        if (c == null || c.trim().isEmpty()) {
            return getTous();
        }
        ArrayList<Repas> resultat = new ArrayList<>();
        String cible = c.trim();
        for (Repas r : this.repas) {
            if (r.getCategorie() != null && r.getCategorie().equalsIgnoreCase(cible)) {
                resultat.add(r);
            }
        }
        return resultat;
    }

    public Repas getParId(int id) {
        for (Repas r : this.repas) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public ArrayList<String> getCategories() {
        ArrayList<String> categories = new ArrayList<>();
        for (Repas r : this.repas) {
            String cat = r.getCategorie();
            if (cat != null && !categories.contains(cat)) {
                categories.add(cat);
            }
        }
        return categories;
    }
}
