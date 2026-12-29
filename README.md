# ♻️ ReUseSchool Android

Une application mobile Android dédiée au partage, au don et à l'échange de fournitures scolaires entre utilisateurs.

## Présentation du projet

**ReUseSchool** est une application mobile Android développée dans le cadre d'un projet académique.

Elle permet aux utilisateurs de publier des fournitures scolaires, de consulter les produits disponibles et d'envoyer des demandes de don ou d'échange.

L'application encourage la solidarité, la réutilisation des fournitures scolaires et la réduction du gaspillage.

## Fonctionnalités principales

- **Gestion des comptes :** inscription et connexion des utilisateurs.
- **Consultation des produits :** affichage des fournitures disponibles.
- **Publication :** ajout de nouveaux produits avec description, catégorie, état et image.
- **Gestion des produits :** consultation des détails, modification et suppression.
- **Demandes d'échange et de don :** envoi de demandes aux propriétaires des produits.
- **Demandes reçues :** consultation et gestion des demandes reçues.
- **Demandes envoyées :** consultation des demandes envoyées.
- **Gestion des images :** ajout et affichage des images des produits.

## Technologies utilisées

| Couche | Technologie |
|---|---|
| Application mobile | Android |
| Langage de programmation | Java |
| Interface utilisateur | XML |
| Environnement de développement | Android Studio |
| Backend | PHP |
| Base de données | MySQL |
| Serveur local | WAMP / XAMPP |
| Communication | HTTP GET / POST |
| Format des données | JSON |
| Accès à la base de données | PDO |
| Gestion de versions | Git & GitHub |
| Build system | Gradle |

## Architecture de l'application

Le projet adopte une architecture client-serveur composée de trois couches principales.

```text
┌──────────────────────────────┐
│      Application Android    │
│         Java + XML           │
└──────────────┬───────────────┘
               │
               │ HTTP / JSON
               ▼
┌──────────────────────────────┐
│        Backend PHP           │
│      REST-style API          │
│       HttpHandler            │
└──────────────┬───────────────┘
               │
               │ PDO
               ▼
┌──────────────────────────────┐
│        Base MySQL            │
│         reuse_school         │
└──────────────────────────────┘
```

- **Application Android :** gère l'interface utilisateur et les interactions.
- **Backend PHP :** traite les requêtes et assure la communication avec MySQL.
- **MySQL :** stocke les utilisateurs, les produits et les demandes.

## Structure du projet

```text
ReUseSchoolAndroid/
│
├── app/
│   └── src/main/
│       ├── java/com/example/reuseschoolandroid/
│       │   ├── AfficheActivity.java
│       │   ├── AjoutActivity.java
│       │   ├── DetailActivity.java
│       │   ├── ModifierActivity.java
│       │   ├── DemandesRecuesActivity.java
│       │   ├── HttpHandler.java
│       │   ├── Product.java
│       │   └── CustomAdapterProduct.java
│       │
│       ├── res/
│       │   ├── layout/
│       │   ├── drawable/
│       │   └── values/
│       │
│       └── AndroidManifest.xml
│
├── backend/
│   ├── uploads/
│   ├── add_product.php
│   ├── add_request.php
│   ├── db.example.php
│   ├── delete_product.php
│   ├── get_product.php
│   ├── get_products.php
│   ├── get_requests.php
│   ├── login.php
│   ├── register.php
│   ├── update_product.php
│   └── update_request.php
│
├── database/
│   └── reuse_school.sql
│
├── gradle/
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Prérequis

Avant de lancer le projet, installer :

- Android Studio.
- JDK compatible avec le projet.
- WAMP ou XAMPP.
- PHP 8 ou version compatible.
- MySQL.
- Un téléphone Android ou un émulateur.
- Git.

## Installation et configuration

### 1. Cloner le dépôt GitHub

```bash
git clone https://github.com/eya940/ReUseSchoolAndroid.git
```

Ouvrir le projet dans Android Studio et attendre la synchronisation Gradle.

### 2. Configuration de la base de données

1. Démarrer MySQL depuis WAMP ou XAMPP.
2. Ouvrir phpMyAdmin :

```text
http://localhost/phpmyadmin
```

3. Créer une nouvelle base de données nommée :

```text
reuse_school
```

4. Sélectionner la base de données.
5. Aller dans l'onglet **Importer**.
6. Sélectionner le fichier :

```text
database/reuse_school.sql
```

7. Cliquer sur **Importer**.

Cette opération crée les trois tables principales :

- `users`
- `products`
- `requests`

**Remarque :** le fichier SQL fourni contient la structure des tables sans données personnelles. Un compte de test peut être créé depuis l'application après le démarrage du backend.

### 3. Configuration du backend PHP

1. Démarrer Apache et MySQL dans WAMP ou XAMPP.
2. Créer un dossier nommé `reuse_school` dans le répertoire du serveur web.

Pour WAMP :

```text
C:\wamp64\www\reuse_school\
```

Pour XAMPP :

```text
C:\xampp\htdocs\reuse_school\
```

3. Copier le contenu du dossier `backend/` dans ce dossier.

4. Configurer la connexion MySQL.

Dans le dossier backend, un fichier modèle `db.example.php` est fourni.

Créer une copie de ce fichier et la nommer :

```text
db.php
```

Modifier les paramètres selon la configuration MySQL locale :

```php
$host = "localhost";
$dbname = "reuse_school";
$username = "root";
$password = "";
```

Pour une installation WAMP classique, le nom d'utilisateur est souvent `root` et le mot de passe peut être vide. Adapter ces informations selon la configuration du serveur.

**Important :** ne jamais publier le fichier `db.php` contenant les identifiants réels sur GitHub.

5. Vérifier le backend avec le navigateur :

```text
http://localhost/reuse_school/get_products.php
```

Une réponse JSON est attendue, par exemple :

```json
{
    "success": true,
    "products": []
}
```

Le contenu dépend des données présentes dans la base de données.

### 4. Configuration de l'adresse IP

L'application Android communique avec le serveur PHP à travers le réseau local.

Pour trouver l'adresse IP de l'ordinateur qui héberge WAMP ou XAMPP :

1. Ouvrir PowerShell ou CMD.
2. Exécuter :

```powershell
ipconfig
```

3. Identifier l'adresse IPv4 de l'interface réseau active.

Exemple :

```text
Adresse IPv4 : 192.168.1.15
```

4. Ouvrir le projet dans Android Studio.
5. Rechercher les anciennes adresses IP dans les fichiers Java avec :

```text
Ctrl + Shift + R
```

6. Remplacer l'ancienne adresse IP par celle de l'ordinateur.

Exemple :

Ancienne URL :

```java
"http://192.168.1.10/reuse_school/get_products.php"
```

Nouvelle URL :

```java
"http://192.168.1.15/reuse_school/get_products.php"
```

Répéter cette modification pour les autres URL du backend utilisées dans l'application.

**Important :**

- Le téléphone Android et l'ordinateur doivent être connectés au même réseau Wi-Fi.
- Apache et MySQL doivent être démarrés.
- Le pare-feu Windows doit autoriser les connexions entrantes vers Apache.
- L'adresse IP peut changer selon le réseau utilisé.

### 5. Tester la connexion depuis le téléphone

Avant de lancer l'application :

1. Connecter le téléphone et l'ordinateur au même Wi-Fi.
2. Ouvrir Chrome sur le téléphone.
3. Tester l'URL suivante en remplaçant l'adresse IP :

```text
http://192.168.1.15/reuse_school/get_products.php
```

4. Vérifier que la réponse JSON s'affiche correctement.

Si les données apparaissent, la communication entre le téléphone et le serveur est fonctionnelle.

### 6. Lancer l'application Android

1. Ouvrir le projet dans Android Studio.
2. Attendre la synchronisation Gradle.
3. Connecter un téléphone Android avec USB Debugging activé, ou lancer un émulateur.
4. Vérifier les URL du backend dans les fichiers Java.
5. Cliquer sur **Run** pour démarrer l'application.

Pour générer un APK :

```bash
gradlew.bat assembleDebug
```

L'APK généré sera disponible dans :

```text
app/build/outputs/apk/debug/app-debug.apk
```

## API Backend

Le backend PHP expose plusieurs endpoints pour gérer les fonctionnalités de l'application.

| Fonctionnalité | Endpoint |
|---|---|
| Afficher les produits | `get_products.php` |
| Consulter un produit | `get_product.php` |
| Ajouter un produit | `add_product.php` |
| Modifier un produit | `update_product.php` |
| Supprimer un produit | `delete_product.php` |
| Envoyer une demande | `add_request.php` |
| Consulter les demandes | `get_requests.php` |
| Connexion | `login.php` |
| Inscription | `register.php` |
| Modifier une demande | `update_request.php` |

Les communications utilisent les méthodes HTTP et les réponses JSON selon les endpoints.

## Dépannage

### Erreur de connexion au serveur

- Vérifier que WAMP ou XAMPP est démarré.
- Vérifier que Apache et MySQL sont actifs.
- Vérifier l'adresse IP dans les fichiers Java.
- Vérifier que le téléphone et l'ordinateur sont connectés au même Wi-Fi.
- Vérifier les autorisations du pare-feu Windows.
- Tester l'URL PHP depuis le navigateur du téléphone.

### Erreur de connexion à MySQL

- Vérifier le nom de la base de données.
- Vérifier le nom d'utilisateur et le mot de passe dans `db.php`.
- Vérifier que MySQL est démarré.

### Aucun produit affiché

- Vérifier que la table `products` contient des données.
- Vérifier que les utilisateurs associés existent dans la table `users`.
- Tester `get_products.php` dans le navigateur.

## Sécurité et confidentialité

- Ne jamais publier des mots de passe ou des identifiants de connexion sur GitHub.
- Ne pas publier de données personnelles réelles dans les fichiers SQL.
- Utiliser des données de test pour les démonstrations.
- Protéger les informations personnelles des utilisateurs.
- La configuration WAMP/XAMPP décrite dans ce guide est destinée au développement et aux démonstrations sur un réseau local.

## Type de projet

Projet académique – Application mobile Android native.

## Développeuse

**Eya Charfi**

Licence en Technologie de l'Informatique – Spécialité Développement des Systèmes d'Information (DSI).

GitHub : [eya940](https://github.com/eya940)

---

⭐ N'hésitez pas à explorer le projet et à découvrir ses fonctionnalités !
