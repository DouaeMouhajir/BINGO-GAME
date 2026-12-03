# 🎲 BINGO Temps Réel

![page2](images/page2.png)

## Description

**BINGO Temps Réel** est une application web interactive de BINGO en temps réel développée dans le cadre d'un projet académique en **Génie Logiciel et Intelligence Artificielle** à l'**ENSA Fès**, réalisée par **Chaymae Faouzi** et **Douae Mouhajir**.

L'application combine :

- Un mode **Solo contre la Machine** (Normal ou Rapide - 2s) et un mode **Multijoueur** synchronisé en direct via des salles à code (6 caractères).
- Une communication temps réel client-serveur (WebSocket / STOMP) et une API REST.
- Un mécanisme de **contrôle anti-triche côté serveur** avec gestion des pénalités en cas de faux BINGO.
- Un **Tableau de Bord Administrateur** permettant le suivi en direct des joueurs, de leur temps de connexion et l'exportation des statistiques au format **CSV**.

---

# Fonctionnalités

## 👤 Accès & Profil Joueur

- Connexion rapide au salon via **Nom / Pseudo** et **Email**.
- Création ou récupération automatique du profil joueur et de sa session.
- Affichage en direct du joueur actif et de son ratio de réussites / parties jouées.
- Bouton **Changer de joueur** pour basculer rapidement d'un profil à un autre.

  ![pagelogin](images/pagelogin.png)


## 🏠 Salon & Gestion des Salles

- Tableau **Leçon du jour** rappelant les règles du jeu (case centrale *Free Space*, tirage automatique, contrôle anti-triche, alignement de 5 cases et pénalité de 5 secondes en cas de faux BINGO).
- Création d'une salle privée avec choix du mode de jeu (*Solo contre Machine* ou *Multijoueur*).
- Jonction d'une partie existante grâce à un **code de salle à 6 caractères** (ex. `A8K29P`).
- Bouton **Copier** pour partager instantanément le code de la salle.
- Contrôles rapides en partie : bouton **Son On / Off** et bouton **Réinitialiser**.

   ![page1](images/page1.png)


## 🎯 Déroulement de la Partie & Multijoueur

- Tirage automatique des boules (toutes les 2s ou 4s selon le mode) avec affichage du dernier numéro tiré.
- Grille **5×5** interactive avec case centrale *Free Space* déjà cochée.
- Vérification anti-triche empêchant de cocher un numéro qui n'est pas encore sorti.
- Boulier indiquant la progression des tirages (sur 75 boules) et l'historique complet des numéros sortis.
- Synchronisation en temps réel entre plusieurs joueurs connectés à la même salle.

## 🏆 Palmarès & Classement

- Tableau **Palmarès & Réussites des joueurs** mis à jour en temps réel.
- Affichage du rang, du nombre de parties jouées et du nombre de victoires (`BINGO`).

## 🛡️ Tableau de Bord Administrateur

- Accès réservé (**Dashboard Admin**) protégé par identifiant et mot de passe, avec bouton **Retour au Jeu**.
- **Indicateurs clés (KPIs)** :
  - Joueurs actifs en ligne maintenant
  - Total des inscrits et temps cumulé de connexion
  - Nombre total de parties jouées (répartition Solo / Multijoueur)
  - Moyenne de boules tirées avant un BINGO
- **Suivi détaillé des joueurs** : statut (*En ligne* / *Hors ligne*), nom, e-mail, durée de la session actuelle, temps total connecté, ratio victoires/parties et dernière activité.
- Boutons **Actualiser** et **Exporter CSV** pour télécharger les statistiques.

  ![dashboard1](images/dashboard1.png)


---

# Architecture

```text
Joueur / Admin (Navigateur - Angular)
              │
              ▼
   Interface Web (HTML / CSS / TS)
              │
              ▼
  Serveur Spring Boot (REST + WebSocket/STOMP)
              │
       ┌──────┴──────┐
       │             │
       ▼             ▼
Logique de Jeu    Persistance
(Salles, Tirage,  MySQL (bingo_db)
 Anti-triche)     (players, game_histories)
       │             │
       └──────┬──────┘
              ▼
Mise à Jour Temps Réel & Export CSV
```

---

# Technologies Utilisées

## Backend

- Java
- Spring Boot
- Spring WebSocket (STOMP)
- Spring Data JPA

## Frontend

- Angular
- TypeScript
- HTML5 / CSS3

## Base de Données

- MySQL (`bingo_db`)

---

# Modèle de Données (`bingo_db`)

À partir des relations définies entre les entités de l'application, le modèle logique des données est le suivant :

- **PLAYERS** : `id`, `name`, `email`, `session_token`, `games_played`, `wins`, `losses`, `total_connected_seconds`, `session_start_at`, `last_seen_at`, `created_at`
- **GAME_HISTORIES** : `id`, `game_code`, `mode`, `player_count`, `total_numbers_drawn`, `winner_name`, `winner_email`, `started_at`, `ended_at`, `#player_id`

---

# Structure du Projet

```text
bingo-temps-reel/
│
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   │           └── application.properties
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   ├── assets/
│   │   └── index.html
│   └── package.json
│
└── README.md
```

---

# Installation

## 1. Cloner le projet

```bash
git clone https://github.com/your-repository/bingo-temps-reel.git

cd bingo-temps-reel
```

## 2. Configurer la base de données MySQL

Créez la base de données `bingo_db` :

```sql
CREATE DATABASE bingo_db;
```

Renseignez ensuite vos identifiants MySQL dans le fichier `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bingo_db
spring.datasource.username=root
spring.datasource.password=votre_mot_de_passe
```

## 3. Lancer le Backend (Spring Boot)

```bash
cd backend

mvn spring-boot:run
```

## 4. Lancer le Frontend (Angular)

```bash
cd frontend

npm install
ng serve
```

Ouvrez ensuite votre navigateur à l'adresse :

```text
http://localhost:4200
```

---

# Résultats

Le système permet :

✅ La création et la jonction instantanée de salles privées via un code à 6 caractères

✅ Le tirage automatique et la synchronisation fluide en temps réel entre joueurs

✅ La protection anti-triche côté serveur et la gestion des victoires / pénalités

✅ Le suivi en direct du palmarès et de l'historique des parties

✅ La supervision complète via le Dashboard Admin et l'exportation des données en CSV

---

# Perspectives

Améliorations futures :

- Authentification administrateur sécurisée par token JWT et gestion des rôles
- Ajout d'un chat en direct dans les salles multijoueur
- Nouvelles variantes de grilles et modes de tournoi
- Déploiement en ligne sur le cloud (Docker / Cloud Hosting)

---

# Auteurs

Projet réalisé dans le cadre du cursus :

**Génie Logiciel et Intelligence Artificielle**

Réalisé par : **Chaymae Faouzi** et **Douae Mouhajir**
Encadré par : **Prof.khamlichi**

**ENSA Fès**
