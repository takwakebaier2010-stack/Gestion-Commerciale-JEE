# Documentation du projet — Gestion des ventes (JEE)

## 1. Architecture (MVC en couches)

| Couche | Rôle | Fichiers |
|---|---|---|
| Présentation | Afficher les pages | JSP + `css/style.css` (dans `WEB-INF/jsp`, donc jamais appelées directement) |
| Contrôle | Recevoir les requêtes, vérifier les paramètres, choisir la page | Servlets du package `controller`, `AuthFilter` |
| Modèle | Représenter les objets métier | JavaBeans du package `model` |
| Accès aux données | SQL via JDBC | Classes `dao` (`DriverManager`, `Connection`, `PreparedStatement`, `ResultSet`) |

Déroulement type : le navigateur appelle un Servlet (`doGet` ou `doPost`) → le Servlet appelle un DAO → le DAO lit ou écrit
dans SQL Server → le Servlet place les résultats dans la requête (`setAttribute`) → `RequestDispatcher.forward()` vers la JSP,
qui affiche les JavaBeans. Après un `POST`, on fait une redirection (`sendRedirect`) pour éviter le double envoi du formulaire.

Notions du cours utilisées : `HttpServlet`, `doGet/doPost`, `getParameter`, `RequestDispatcher.forward`, `HttpSession`
(utilisateur connecté + messages), annotations `@WebServlet` / `@WebFilter`, `web.xml` (session, page d'accueil, pages d'erreur),
directives JSP (`page`, `include`), actions (`jsp:useBean`, `jsp:getProperty`), objets implicites (`request`, `session`),
JavaBeans, JDBC avec transactions (`setAutoCommit(false)`, `commit`, `rollback`).
Aucun framework (pas de Spring, Hibernate ni JPA).

## 2. Modèle relationnel

PK = clé primaire, FK = clé étrangère.

| Table | Colonnes principales |
|---|---|
| utilisateur | **id_utilisateur** (PK), nom, prenom, email (unique), mot_de_passe (hash SHA-256), role (ex. `COMMERCIAL,COMPTABLE`), actif |
| client | **id_client** (PK), raison_sociale, adresse, telephone, email, identifiant_fiscal, actif |
| produit | **id_produit** (PK), reference (unique), designation, prix_ht DECIMAL(12,3), taux_tva DECIMAL(5,2), quantite_stock (>= 0), actif |
| commande | **id_commande** (PK), numero (unique), date_commande, statut, id_client (FK), id_utilisateur (FK) |
| ligne_commande | **id_ligne** (PK), id_commande (FK), id_produit (FK), quantite (> 0), prix_unitaire_ht, taux_tva — unique (id_commande, id_produit) |
| bon_livraison | **id_bl** (PK), numero (unique), date_bl, statut (EMIS / ANNULE), id_commande (FK) |
| ligne_bl | **id_ligne_bl** (PK), id_bl (FK), id_ligne_commande (FK), quantite_livree (> 0) |
| facture | **id_facture** (PK), numero (unique), date_facture, montant_ht, montant_tva, montant_ttc, statut, id_commande (FK) |
| ligne_facture | **id_ligne_facture** (PK), id_facture (FK), id_ligne_bl (FK), quantite_facturee (> 0), prix_unitaire_ht, taux_tva |
| reglement | **id_reglement** (PK), date_reglement, montant (> 0), mode_reglement, reference, id_facture (FK) |
| historique | **id_historique** (PK), date_operation, id_utilisateur (FK, facultatif), action, details |

Cardinalités : un client a 0..n commandes ; une commande a 1..n lignes et 0..n BL et 0..n factures ;
un BL a 1..n lignes ; une ligne de commande peut apparaître dans plusieurs lignes de BL (livraisons successives) ;
une ligne de BL est facturée au plus une fois (hors facture annulée) ; une facture a 0..n règlements.

Statuts : commande = BROUILLON, VALIDEE, PARTIELLEMENT_LIVREE, LIVREE, ANNULEE ;
facture = NON_REGLEE, PARTIELLEMENT_REGLEE, REGLEE, ANNULEE ; BL = EMIS, ANNULE.
Les contraintes `CHECK`, `UNIQUE`, `FOREIGN KEY` du script SQL protègent aussi la base si l'application a un défaut.

## 3. Comment le modèle gère les cas demandés

**Livraisons partielles.** `ligne_bl` enregistre, pour chaque BL, la quantité réellement livrée d'une ligne de commande.
Une même ligne de commande peut donc avoir plusieurs lignes de BL. La quantité déjà livrée = somme des `quantite_livree`
des BL *émis* ; le reste à livrer = quantité commandée − quantité déjà livrée. Le statut de la commande est recalculé après
chaque BL : rien livré → VALIDEE, livraison incomplète → PARTIELLEMENT_LIVREE, tout livré → LIVREE.

**Facturation des quantités livrées.** Une facture ne contient que des `ligne_facture` qui pointent vers des `ligne_bl` :
on ne peut donc facturer que du livré. Choix de conception retenu : *une facture porte sur une seule commande et regroupe un ou
plusieurs BL de cette commande*. Les prix et la TVA sont recopiés depuis la commande dans la ligne de facture.
Double facturation : une ligne de BL déjà présente dans une facture non annulée n'est plus proposée, et ce contrôle est refait
dans la transaction de création (la commande est verrouillée avec `UPDLOCK`). Annuler une facture libère ses quantités.

**Règlements partiels.** `reglement` est séparée de `facture` : une facture peut avoir plusieurs règlements.
Reste à payer = TTC − somme des règlements. Après chaque règlement : somme = TTC → REGLEE, sinon PARTIELLEMENT_REGLEE.

**Prix conservés.** Le prix et la TVA sont copiés dans `ligne_commande` (et `ligne_facture`) : un changement du prix du
produit n'affecte pas les documents déjà créés.

## 4. Règles de gestion et où elles sont contrôlées

| Règle | Contrôle |
|---|---|
| Commande validée seulement avec au moins 1 ligne, quantités > 0, client actif | `CommandeDAO.valider` |
| Quantité de ligne strictement positive, prix non négatif | `CommandeDAO.ajouterLigne` + `CHECK` SQL |
| Commande modifiable seulement en brouillon | `CommandeDAO.verifierBrouillon` |
| Livraison ≤ reste à livrer et ≤ stock ; quantité négative refusée | `BonLivraisonDAO.creer` |
| BL, lignes, stock et statut dans une seule transaction | `BonLivraisonDAO.creer` (`commit` / `rollback`) |
| Pas de facture sur du non livré, pas de double facturation | `FactureDAO.creer` |
| Règlement > 0 et ≤ reste à payer, pas de date future | `ReglementDAO.enregistrer` |
| Documents émis non supprimables : annulation avec statut | `annuler` des DAO (BL, facture, commande) ; seul un brouillon est supprimable |
| Client avec historique non supprimable (désactivation) | `ClientDAO.supprimer` |
| Droits par profil | `AuthFilter` + `Droits` + boutons masqués dans les JSP |

Choix métier documentés : le total des règlements ne peut **jamais** dépasser le TTC (aucune exception) ;
un BL ou une facture non réglée peut être annulé tant qu'il n'est pas utilisé par un document suivant.

## 5. Profils et droits

| Module | Administrateur | Commercial | Magasinier | Comptable |
|---|---|---|---|---|
| Utilisateurs, historique | lecture/écriture | non | non | non |
| Clients | lecture | lecture/écriture | non | lecture |
| Produits et stock | lecture | lecture/écriture | lecture/écriture | lecture |
| Commandes | lecture | lecture/écriture | lecture | lecture |
| Bons de livraison | lecture | lecture | lecture/écriture | lecture |
| Factures et règlements | lecture | lecture | lecture | lecture/écriture |

Un utilisateur peut cumuler plusieurs rôles (champ `role` : `COMMERCIAL,COMPTABLE`). Un accès non autorisé affiche
la page « Accès refusé » (code HTTP 403).

## 6. Scénarios de test (avec le compte demo@ventes.tn / CHANGE_ME_DEMO_PASSWORD)

1. **Clients et produits** : Clients → Ajouter un client ; Produits → Ajouter 2 produits ; vérifier leur présence dans les listes.
2. **Commande** : Commandes → Nouvelle commande, ajouter 2 produits ; vérifier HT, TVA et TTC (ex. 3 × 45,000 à 19 % → HT 135,000, TVA 25,650).
3. **BL partiel** : Valider la commande, puis « Créer un bon de livraison » et livrer une partie. Le statut devient *Partiellement livrée* et le stock baisse.
4. **BL du solde** : créer un 2e BL pour le reste ; essayer une quantité trop grande → message de refus ; le statut devient *Livrée*.
5. **Facture** : « Créer une facture », cocher les BL ; revenir sur « Créer une facture » : plus rien à facturer (pas de double facturation).
6. **Règlement partiel** : saisir un montant inférieur au TTC ; vérifier le reste à payer et le statut *Partiellement réglée*.
7. **Règlement du solde** : saisir le reste ; la facture passe à *Réglée*.
8. **Opérations interdites** : quantité négative, livraison excessive, règlement supérieur au solde → refus avec message ;
   connexion avec `magasinier@ventes.tn` puis ouverture de `/ProjetCommercialJEE/factures?action=nouveau&commande=1` → *Accès refusé*.

## 7. Sécurité
Mots de passe hachés (SHA-256), requêtes `PreparedStatement` (pas d'injection SQL), échappement HTML de tout texte affiché
(`Util.h`), nouvelle session à la connexion, déconnexion automatique après 30 minutes, accès contrôlé côté serveur.
Limite connue : pas de jeton anti-CSRF (hors du périmètre du cours).

## 8. Utilisation des outils d'intelligence artificielle (à vérifier et compléter par l'équipe)

> Cette section doit refléter ce que **vous** avez réellement fait. Relisez-la et corrigez-la avant de rendre le projet.

- **Outil utilisé** : Claude (Anthropic).
- **Tâches** : génération d'une première version complète du projet (script SQL, classes Java, pages JSP, CSS) à partir du sujet ; rédaction de cette documentation.
- **Exemple de requête (prompt)** : « Réaliser le projet complet décrit dans le sujet, avec un code simple de niveau étudiant, une interface simple, organisée et user-friendly, en choisissant les couleurs. »
- **Éléments conservés / modifiés** : *(à compléter : ce que vous avez gardé, changé ou réécrit)*.
- **Vérifications effectuées** : *(à compléter : exécution du script SQL, déroulement des 8 scénarios, relecture et explication du code de chaque module)*.
- Chaque membre de l'équipe doit pouvoir expliquer et modifier n'importe quelle partie du code lors de la soutenance.
