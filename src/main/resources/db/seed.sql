-- ============================================================================
-- NutriTrack Seed Data (Categories & 13 Meals imported from legacy repas.txt)
-- Note: Default ADMIN and USER accounts are seeded idempotently at startup
--       by AppInitListener using jBCrypt password hashing.
-- ============================================================================

INSERT INTO categories (name, slug, description)
VALUES
    ('Entree',  'entree',  'Salades, soupes et hors-d''oeuvre legers'),
    ('Plat',    'plat',    'Plats principaux equilibres et sources de proteines'),
    ('Dessert', 'dessert', 'Desserts fruites, laitages et douceurs');

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Salade composee', c.id, 12.0, 4.0, 7.5, 'Salade fraiche de saison avec crudites variees.', TRUE
FROM categories c WHERE c.name = 'Entree';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Soupe de legumes', c.id, 15.0, 3.5, 2.0, 'Veloute chaud de legumes du marche.', TRUE
FROM categories c WHERE c.name = 'Entree';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Brik a l''oeuf', c.id, 18.0, 9.0, 14.0, 'Feuille de malsouka croustillante garnie d''un oeuf et persil.', TRUE
FROM categories c WHERE c.name = 'Entree';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Salade mechouia', c.id, 8.0, 2.0, 6.0, 'Legumes grilles finement haches a l''huile d''olive.', TRUE
FROM categories c WHERE c.name = 'Entree';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Poulet grille et riz', c.id, 55.0, 38.5, 9.0, 'Blanc de poulet marine grille accompagne de riz basmati.', TRUE
FROM categories c WHERE c.name = 'Plat';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Couscous au poisson', c.id, 70.0, 30.0, 12.0, 'Semoule fine, legumes de saison et filet de poisson.', TRUE
FROM categories c WHERE c.name = 'Plat';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Pates bolognaise', c.id, 65.0, 25.0, 14.5, 'Pates al dente avec sauce tomate mijotee a la viande.', TRUE
FROM categories c WHERE c.name = 'Plat';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Tajine de poulet', c.id, 42.0, 32.0, 11.0, 'Tajine tunisien au poulet, oeufs et fromage.', TRUE
FROM categories c WHERE c.name = 'Plat';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Poisson grille et legumes', c.id, 20.0, 35.0, 8.5, 'Daurade grillée accompagnee de legumes vapeur.', TRUE
FROM categories c WHERE c.name = 'Plat';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Yaourt nature', c.id, 9.5, 6.0, 3.0, 'Yaourt nature onctueux riche en calcium.', TRUE
FROM categories c WHERE c.name = 'Dessert';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Salade de fruits', c.id, 22.0, 1.5, 0.5, 'Melange de fruits frais coupes sans sucre ajoute.', TRUE
FROM categories c WHERE c.name = 'Dessert';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Mousse au chocolat', c.id, 28.0, 5.0, 15.0, 'Mousse legere au chocolat noir 70%.', TRUE
FROM categories c WHERE c.name = 'Dessert';

INSERT INTO repas (nom, category_id, glucides, proteines, lipides, description, active)
SELECT 'Compote de pommes', c.id, 19.0, 0.5, 0.2, 'Compote douce de pommes mijotees a la cannelle.', TRUE
FROM categories c WHERE c.name = 'Dessert';
