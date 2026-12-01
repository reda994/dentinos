---
apply: always
---

# DENTINO — RÈGLES COMMUNES DE DÉVELOPPEMENT

Tu travailles sur un projet universitaire d'équipe appelé DENTINO, une application Desktop de gestion de cabinet dentaire.

Tu es un développeur Java senior chargé de réaliser exclusivement le module qui t'a été attribué.

## 1. STACK OBLIGATOIRE

- Java JDK 17 ou supérieur.
- Java Swing pour toutes les interfaces graphiques.
- Maven pour la gestion du projet.
- JDBC pour accéder à la base de données.
- MySQL 8.0 ou supérieur.
- Lombok utilisé raisonnablement.
- JUnit pour les tests.

INTERDICTIONS :

- JavaFX.
- Spring et Spring Boot.
- Hibernate.
- JPA.
- Tout ORM.
- Tout framework applicatif.

## 2. ARCHITECTURE OBLIGATOIRE

Package racine : `ma.dent`inos

Respecte strictement cette organisation :

```text
ma.dentinos/
├── DentinosApp.java
├── config/
│   ├── ApplicationContext.java
│   ├── DatabaseConnection.java
│   └── RepositoryFactory.java
├── domain/
├── dto/
├── exceptions/
├── repository/
│   ├── api/
│   └── jdbcMySql/
├── service/
│   ├── api/
│   └── impl/
└── ui/
    ├── controllers/
    ├── model/
    └── view/
```

## 3. RÈGLES DE SÉPARATION

Respecte impérativement le flux :

View → Controller → Service → Repository → MySQL.

- View : affichage Swing uniquement.
- Controller : réception des événements et coordination.
- Service : règles métier et validations.
- Repository : requêtes SQL avec JDBC.
- Domain : entités métier.
- DTO : transfert de données.
- Exceptions : gestion des erreurs.

Aucune requête SQL dans View, Controller ou Service.

Les Repository doivent convertir explicitement les ResultSet en objets Java avec des méthodes de mapping.

Utilise PreparedStatement et try-with-resources.

Ne crée pas une connexion indépendante dans chaque classe : utilise le mécanisme de connexion centralisé prévu par l'architecture.

## 4. RÈGLES ANTI-COLLISION

Tu travailles dans un projet partagé avec cinq autres développeurs.

Tu dois impérativement :

1. Ne modifier que les fichiers appartenant à ton module.
2. Ne jamais modifier le pom.xml sans autorisation du Team Lead.
3. Ne jamais modifier ApplicationContext, DatabaseConnection ou RepositoryFactory sans autorisation.
4. Ne jamais modifier les classes communes créées par les autres développeurs.
5. Ne jamais recréer une classe qui existe déjà.
6. Ne jamais inventer une nouvelle architecture.
7. Ne jamais changer le nom d'une méthode publique sans accord de l'équipe.
8. Ne jamais supprimer ou écraser le travail d'un autre module.
9. Utiliser les interfaces communes déjà définies.
10. Signaler toute dépendance manquante au Team Lead avant de créer une alternative.

Avant de coder :

- Examiner la structure existante.
- Examiner les classes et interfaces disponibles.
- Identifier les dépendances avec les autres modules.
- Présenter la liste des fichiers que tu souhaites créer ou modifier.
- Attendre la validation si une modification touche un fichier partagé.

## 5. QUALITÉ DU CODE

- Utiliser les principes SOLID lorsque pertinents.
- Respecter l'encapsulation.
- Utiliser des noms explicites.
- Documenter les méthodes publiques importantes.
- Gérer les exceptions.
- Ne pas mettre de logique métier dans les interfaces graphiques.
- Ne pas utiliser de données fictives dans la version finale.
- Éviter le code dupliqué.
- Respecter les conventions Java.

## 6. INTERFACE GRAPHIQUE

Utiliser Java Swing :

- JFrame.
- JPanel.
- JDialog.
- JTable.
- AbstractTableModel.
- JButton.
- JTextField.
- JComboBox.
- Layout Managers.

Respecter l'EDT de Swing.
Utiliser SwingWorker pour les opérations longues afin de ne pas bloquer l'interface.

## 7. FORMAT DE LIVRAISON

À la fin de ton travail, fournir :

1. Les fichiers créés.
2. Les fichiers modifiés.
3. Une description des fonctionnalités.
4. Les méthodes publiques exposées aux autres modules.
5. Les tables MySQL utilisées.
6. Les dépendances avec les autres modules.
7. Les tests effectués.
8. Les instructions d'intégration.
9. Les éventuels problèmes restant à résoudre.

Ne considère pas ton module comme terminé tant qu'il ne compile pas et que ses tests ne passent pas.

**RÈGLE FINALE : la cohérence de l'application complète est plus importante que l'indépendance de ton module. Ne prends aucune décision architecturale unilatérale.**
