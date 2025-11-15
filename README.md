# Distributed Database Sync System (DSMS)

Système de base de données distribuée avec synchronisation automatique utilisant Spring Boot 3.2.0 et Java 21. Ce projet démontre les principes de cohérence éventuelle dans un environnement distribué avec trois bases de données régionales (Dakar, Thiès, Saint-Louis).


## Table des Matières

- [Vue d'Ensemble](#vue-densemble)
- [Architecture](#architecture)
- [Technologies Utilisées](#technologies-utilisées)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Configuration](#configuration)
- [Utilisation](#utilisation)
- [Déploiement](#déploiement)
- [Tests](#tests)
- [Exemples](#exemples)
- [Dépannage](#dépannage)
- [Structure du Projet](#structure-du-projet)
- [Contribution](#contribution)

## Vue d'Ensemble

Le système DSMS implémente une architecture de base de données distribuée simulée sur une seule machine avec trois bases de données MySQL régionales. Il assure la synchronisation automatique des données entre les régions en utilisant une stratégie de résolution de conflits "Last-Write-Wins" basée sur les timestamps.

### Fonctionnalités Principales

-  **Multi-DataSource**: Configuration de trois bases de données MySQL indépendantes
-  **Synchronisation Automatique**: Synchronisation périodique configurable entre les régions
-  **Résolution de Conflits**: Stratégie Last-Write-Wins basée sur les timestamps
-  **Interface Web**: Interface Thymeleaf pour visualiser et gérer les ventes
-  **Résilience**: Gestion gracieuse des pannes de base de données
-  **Monitoring**: Logging détaillé des activités de synchronisation
-  **Migrations**: Gestion automatique du schéma avec Flyway

## Architecture

### Architecture Globale

```
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                  │
├─────────────────────────────────────────────────────────────┤
│                    Web Layer (Thymeleaf)                   │
│                      VenteController                        │
├─────────────────────────────────────────────────────────────┤
│              Service Layer                                  │
│  ┌─────────────────────┐  ┌─────────────────────────────┐   │
│  │  MultiVenteService  │  │      SyncService            │   │
│  │  - CRUD Operations  │  │  - Auto Sync (@Scheduled)   │   │
│  │  - Region Routing   │  │  - Conflict Resolution      │   │
│  └─────────────────────┘  └─────────────────────────────┘   │
├─────────────────────────────────────────────────────────────┤
│              Repository Layer                               │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │
│  │VenteRepoDkr │ │VenteRepoThis│ │   VenteRepoStl      │   │
│  └─────────────┘ └─────────────┘ └─────────────────────┘   │
├─────────────────────────────────────────────────────────────┤
│              Data Source Layer                              │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │
│  │   Dakar DS  │ │  Thiès DS   │ │  Saint-Louis DS     │   │
│  │  @Primary   │ │             │ │                     │   │
│  └─────────────┘ └─────────────┘ └─────────────────────┘   │
├─────────────────────────────────────────────────────────────┤
│                    Database Layer                           │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────────────┐   │
│  │ventes_dakar │ │ventes_thies │ │  ventes_stlouis     │   │
│  │  (MySQL)    │ │  (MySQL)    │ │    (MySQL)          │   │
│  └─────────────┘ └─────────────┘ └─────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Flux de Synchronisation

```
1. SyncService (@Scheduled) déclenche la synchronisation
2. Pour chaque paire de régions (A → B):
   a. Récupérer toutes les ventes de A
   b. Pour chaque vente de A:
      - Vérifier si elle existe dans B
      - Si non: copier vers B
      - Si oui: comparer updatedAt
        * Si A.updatedAt > B.updatedAt: mettre à jour B
        * Sinon: ignorer (B est plus récent)
3. Logger les résultats (synced, conflicts, errors)
```

### Choix Techniques

#### 1. Multi-DataSource avec Spring Boot
- **Pourquoi**: Permet de gérer plusieurs bases de données indépendantes dans une seule application
- **Comment**: Configuration de DataSource, EntityManagerFactory et TransactionManager séparés pour chaque région
- **Avantage**: Isolation complète des transactions par région

#### 2. Stratégie Last-Write-Wins
- **Pourquoi**: Simple à implémenter et prévisible
- **Comment**: Comparaison des timestamps `updatedAt`
- **Limitation**: Peut perdre des modifications si les horloges ne sont pas synchronisées
- **Alternative**: Vector clocks ou CRDTs pour des scénarios plus complexes

#### 3. Synchronisation Périodique
- **Pourquoi**: Équilibre entre cohérence et performance
- **Comment**: `@Scheduled` avec intervalle configurable (défaut: 30 secondes)
- **Avantage**: Réduit la charge réseau et CPU

#### 4. Flyway pour les Migrations
- **Pourquoi**: Gestion versionnée et reproductible du schéma
- **Comment**: Migrations séparées par base de données
- **Avantage**: Déploiement automatisé et traçabilité

## Technologies Utilisées

| Technologie | Version | Usage |
|-------------|---------|-------|
| Java | 21 | Langage de programmation |
| Spring Boot | 3.2.0 | Framework principal |
| Spring Data JPA | 3.2.0 | Accès aux données |
| MySQL | 8.0+ | Base de données |
| Thymeleaf | 3.1.2 | Moteur de templates |
| Flyway | 9.22.3 | Migrations de base de données |
| Maven | 3.6+ | Gestionnaire de dépendances |
| Logback | 1.4.11 | Logging |

## Prérequis

### Logiciels Requis

- **Java Development Kit (JDK) 21**
  - Télécharger: https://adoptium.net/
  - Vérifier: `java -version`

- **Apache Maven 3.6+**
  - Télécharger: https://maven.apache.org/download.cgi
  - Vérifier: `mvn -version`

- **MySQL Server 8.0+**
  - Télécharger: https://dev.mysql.com/downloads/mysql/
  - Vérifier: `mysql --version`

### Configuration MySQL

- **Port**: 3600 (configurable)
- **Utilisateur root**: root
- **Mot de passe root**: cyberoot
- **Bases de données**: ventes_dakar, ventes_thies, ventes_stlouis

## Installation

### 1. Cloner le Projet

```bash
git clone https://github.com/CybeRooT-01/DSMS.git
cd dsms
```

### 2. Configurer MySQL

#### Option A: Configuration Automatique (Recommandé)

```bash
# Créer les bases de données et l'utilisateur
mysql -h localhost -P 3306 -u root -pcyberoot < src/main/resources/sql/setup_all_databases.sql
```

#### Option B: Configuration Manuelle

```sql
-- Se connecter à MySQL
mysql -h localhost -P 3600 -u root -pcyberoot

-- Créer les bases de données
CREATE DATABASE IF NOT EXISTS ventes_dakar CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS ventes_thies CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS ventes_stlouis CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Créer l'utilisateur
CREATE USER IF NOT EXISTS 'dsms_user'@'localhost' IDENTIFIED BY 'password';

-- Accorder les privilèges
GRANT ALL PRIVILEGES ON ventes_dakar.* TO 'dsms_user'@'localhost';
GRANT ALL PRIVILEGES ON ventes_thies.* TO 'dsms_user'@'localhost';
GRANT ALL PRIVILEGES ON ventes_stlouis.* TO 'dsms_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Compiler le Projet

```bash
mvn clean install
```

### 4. Démarrer l'Application

```bash
# Mode développement
mvn spring-boot:run

# Ou avec profil spécifique
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 5. Vérifier l'Installation

- Ouvrir un navigateur: http://localhost:8080
- Vous devriez voir l'interface de gestion des ventes
- Les tables sont créées automatiquement par Flyway

## Configuration

### Fichiers de Configuration

```
src/main/resources/
├── application.yml              # Configuration principale
├── application-dev.yml          # Profil développement
├── application-prod.yml         # Profil production
├── application-test.yml         # Profil test
└── logback-spring.xml          # Configuration logging
```

### Configuration Principale (application.yml)

```yaml
spring:
  datasource:
    dakar:
      url: jdbc:mysql://localhost:3600/ventes_dakar
      username: dsms_user
      password: password
    thies:
      url: jdbc:mysql://localhost:3600/ventes_thies
      username: dsms_user
      password: password
    stlouis:
      url: jdbc:mysql://localhost:3600/ventes_stlouis
      username: dsms_user
      password: password

sync:
  interval: 30000  # 30 secondes
  enabled: true

server:
  port: 8080
```

### Variables d'Environnement

Pour la production, utilisez des variables d'environnement:

```bash
export DB_PASSWORD=secure_password
export SYNC_INTERVAL=60000
export SYNC_ENABLED=true
export SERVER_PORT=8080
```

### Profils d'Environnement

#### Développement (`dev`)
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
- Logging DEBUG
- Synchronisation rapide (10 secondes)
- Cache Thymeleaf désactivé

#### Production (`prod`)
```bash
java -jar target/distributed-database-sync.jar --spring.profiles.active=prod
```
- Logging INFO/WARN
- Synchronisation standard (30 secondes)
- Optimisations de performance

#### Test (`test`)
```bash
mvn test
```
- Bases H2 en mémoire
- Synchronisation désactivée

Voir [CONFIGURATION_GUIDE.md](CONFIGURATION_GUIDE.md) pour plus de détails.

## Utilisation

### Interface Web

#### Page Principale (http://localhost:8080)

1. **Visualiser les Ventes**
   - Liste consolidée de toutes les ventes de toutes les régions
   - Affichage: Date, Montant, Produit, Région, Dernière Mise à Jour

2. **Ajouter une Vente**
   - Remplir le formulaire:
     * Date de vente
     * Montant (ex: 150.50)
     * Produit (ex: "Ordinateur Portable")
     * Région (sélectionner: DAKAR, THIES, ou STLOUIS)
   - Cliquer sur "Ajouter Vente"
   - La vente est enregistrée dans la base de données régionale sélectionnée

3. **Synchronisation Manuelle**
   - Cliquer sur le bouton "Synchroniser Maintenant"
   - La synchronisation s'exécute immédiatement
   - Un message de confirmation s'affiche

### API REST (Optionnel)

#### Récupérer toutes les ventes (JSON)
```bash
curl http://localhost:8080/api/ventes
```

Réponse:
```json
[
  {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "dateVente": "2025-10-26",
    "montant": 150.50,
    "produit": "Ordinateur Portable",
    "region": "DAKAR",
    "updatedAt": "2025-10-26T10:30:00"
  }
]
```

### Logs

#### Consulter les Logs en Temps Réel

```bash
# Logs généraux
tail -f logs/dsms-application.log

# Logs de synchronisation
tail -f logs/dsms-sync.log

# Logs d'erreurs
tail -f logs/dsms-error.log
```

#### Exemple de Log de Synchronisation

```
2025-10-26 10:30:15 INFO  SyncService - Starting automatic synchronization
2025-10-26 10:30:15 DEBUG SyncService - Syncing from DAKAR to THIES
2025-10-26 10:30:15 DEBUG SyncService - Found 5 records in DAKAR
2025-10-26 10:30:15 DEBUG SyncService - Synced 2 new records to THIES
2025-10-26 10:30:15 DEBUG SyncService - Resolved 1 conflict (Last-Write-Wins)
2025-10-26 10:30:16 INFO  SyncService - Synchronization completed: 6 synced, 1 conflicts, 0 errors
```

## Déploiement

### Déploiement Local (Production)

#### 1. Compiler le JAR

```bash
mvn clean package -DskipTests
```

Le JAR est créé dans `target/distributed-database-sync-0.0.1-SNAPSHOT.jar`

#### 2. Configurer les Variables d'Environnement

```bash
export DAKAR_DB_PASSWORD=secure_password
export THIES_DB_PASSWORD=secure_password
export STLOUIS_DB_PASSWORD=secure_password
export SYNC_INTERVAL=30000
export LOG_FILE_PATH=/var/log/dsms
```

#### 3. Démarrer l'Application

```bash
java -jar target/distributed-database-sync-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

#### 4. Créer un Service Systemd (Linux)

Créer `/etc/systemd/system/dsms.service`:

```ini
[Unit]
Description=Distributed Database Sync System
After=mysql.service

[Service]
Type=simple
User=dsms
WorkingDirectory=/opt/dsms
ExecStart=/usr/bin/java -jar /opt/dsms/distributed-database-sync.jar --spring.profiles.active=prod
Restart=on-failure
RestartSec=10

Environment="DAKAR_DB_PASSWORD=secure_password"
Environment="THIES_DB_PASSWORD=secure_password"
Environment="STLOUIS_DB_PASSWORD=secure_password"
Environment="LOG_FILE_PATH=/var/log/dsms"

[Install]
WantedBy=multi-user.target
```

Activer et démarrer:
```bash
sudo systemctl daemon-reload
sudo systemctl enable dsms
sudo systemctl start dsms
sudo systemctl status dsms
```

### Déploiement Docker (Optionnel)

#### Dockerfile

```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/distributed-database-sync-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.profiles.active=prod"]
```

#### docker-compose.yml

```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - DAKAR_DB_URL=jdbc:mysql://mysql:3306/ventes_dakar
      - THIES_DB_URL=jdbc:mysql://mysql:3306/ventes_thies
      - STLOUIS_DB_URL=jdbc:mysql://mysql:3306/ventes_stlouis
      - DAKAR_DB_PASSWORD=secure_password
      - THIES_DB_PASSWORD=secure_password
      - STLOUIS_DB_PASSWORD=secure_password
    depends_on:
      - mysql

  mysql:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=rootpassword
    ports:
      - "3306:3306"
    volumes:
      - mysql-data:/var/lib/mysql

volumes:
  mysql-data:
```

Démarrer:
```bash
docker-compose up -d
```

### Surveillance et Monitoring

#### Health Check

```bash
curl http://localhost:8080/actuator/health
```

#### Métriques (si Spring Boot Actuator est activé)

```bash
curl http://localhost:8080/actuator/metrics
```

## Tests

### Structure des Tests

```
src/test/java/com/example/dsms/
├── service/
│   ├── MultiVenteServiceTest.java
│   └── SyncServiceTest.java
├── repository/
│   └── VenteRepositoryTest.java
└── controller/
    └── VenteControllerTest.java
```

### Exécuter les Tests

#### Tous les Tests
```bash
mvn test
```

#### Tests Spécifiques
```bash
# Tests unitaires seulement
mvn test -Dtest=*Test

# Tests d'intégration seulement
mvn test -Dtest=*IT

# Une classe spécifique
mvn test -Dtest=SyncServiceTest
```

### Couverture de Code

```bash
mvn clean test jacoco:report
```

Rapport disponible dans: `target/site/jacoco/index.html`

### Tests Manuels

#### Scénario 1: Synchronisation Normale

1. Ajouter une vente dans DAKAR
2. Attendre 30 secondes (ou déclencher sync manuelle)
3. Vérifier que la vente apparaît dans THIES et STLOUIS

```sql
-- Vérifier dans chaque base
mysql -h localhost -P 3600 -u root -pcyberoot ventes_dakar -e "SELECT * FROM ventes;"
mysql -h localhost -P 3600 -u root -pcyberoot ventes_thies -e "SELECT * FROM ventes;"
mysql -h localhost -P 3600 -u root -pcyberoot ventes_stlouis -e "SELECT * FROM ventes;"
```

#### Scénario 2: Résolution de Conflits

1. Ajouter une vente avec ID spécifique dans DAKAR
2. Modifier la même vente dans THIES (même ID, montant différent)
3. Déclencher la synchronisation
4. Vérifier que la version la plus récente (updatedAt) est conservée

#### Scénario 3: Résilience

1. Arrêter MySQL temporairement
2. Essayer d'ajouter une vente (devrait échouer gracieusement)
3. Redémarrer MySQL
4. Vérifier que l'application se reconnecte automatiquement

## Exemples

### Exemple 1: Ajouter des Ventes de Test

```bash
# Via l'interface web ou via SQL direct
mysql -h localhost -P 3600 -u root -pcyberoot ventes_dakar << EOF
INSERT INTO ventes (id, date_vente, montant, produit, region, updated_at) VALUES
(UUID(), '2025-10-26', 150.50, 'Ordinateur Portable', 'DAKAR', NOW()),
(UUID(), '2025-10-26', 75.00, 'Souris Sans Fil', 'DAKAR', NOW()),
(UUID(), '2025-10-25', 1200.00, 'Smartphone', 'DAKAR', NOW());
EOF
```

### Exemple 2: Simuler un Conflit

```sql
-- Insérer la même vente dans deux régions avec des timestamps différents
-- Dans DAKAR
INSERT INTO ventes (id, date_vente, montant, produit, region, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440000', '2025-10-26', 100.00, 'Produit A', 'DAKAR', '2025-10-26 10:00:00');

-- Dans THIES (même ID, montant différent, timestamp plus récent)
INSERT INTO ventes (id, date_vente, montant, produit, region, updated_at) VALUES
('550e8400-e29b-41d4-a716-446655440000', '2025-10-26', 150.00, 'Produit A', 'THIES', '2025-10-26 11:00:00');

-- Après synchronisation, DAKAR aura montant=150.00 (THIES gagne car plus récent)
```

### Exemple 3: Monitoring de la Synchronisation

```bash
# Script pour surveiller les logs de synchronisation
watch -n 5 'tail -20 logs/dsms-sync.log'

# Ou avec grep pour filtrer
tail -f logs/dsms-sync.log | grep "Synchronization completed"
```

### Exemple 4: Requêtes SQL Utiles

```sql
-- Compter les ventes par région
SELECT region, COUNT(*) as total, SUM(montant) as total_montant
FROM ventes
GROUP BY region;

-- Trouver les ventes récentes (dernières 24h)
SELECT * FROM ventes
WHERE updated_at >= DATE_SUB(NOW(), INTERVAL 24 HOUR)
ORDER BY updated_at DESC;

-- Identifier les doublons potentiels (même produit, date, montant)
SELECT produit, date_vente, montant, COUNT(*) as occurrences
FROM ventes
GROUP BY produit, date_vente, montant
HAVING COUNT(*) > 1;
```

## Dépannage

### Problème: Application ne démarre pas

**Erreur**: `Communications link failure`

**Solutions**:
1. Vérifier que MySQL est démarré
2. Vérifier le port (3600)
3. Vérifier les credentials

```bash
# Tester la connexion MySQL
mysql -h localhost -P 3600 -u root -pcyberoot -e "SELECT 1;"
```

### Problème: Bases de données inexistantes

**Erreur**: `Unknown database 'ventes_dakar'`

**Solution**:
```bash
mysql -h localhost -P 3600 -u root -pcyberoot < src/main/resources/sql/setup_all_databases.sql
```

### Problème: Synchronisation ne fonctionne pas

**Vérifications**:
1. Vérifier que `sync.enabled=true` dans application.yml
2. Consulter les logs: `tail -f logs/dsms-sync.log`
3. Vérifier les timestamps: `SELECT id, updated_at FROM ventes ORDER BY updated_at DESC LIMIT 5;`

### Problème: Erreur de migration Flyway

**Erreur**: `Migration checksum mismatch`

**Solution**:
```sql
-- Réinitialiser l'historique Flyway
DELETE FROM flyway_schema_history_dakar WHERE version = 'X';
```

Ou désactiver Flyway temporairement:
```yaml
spring:
  flyway:
    enabled: false
```

### Problème: Port 8080 déjà utilisé

**Solution**: Changer le port
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Logs de Débogage

Activer le logging DEBUG:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--logging.level.com.example.dsms=DEBUG
```

## Structure du Projet

```
distributed-database-sync/
├── src/
│   ├── main/
│   │   ├── java/com/example/dsms/
│   │   │   ├── config/
│   │   │   │   ├── DakarDataSourceConfig.java
│   │   │   │   ├── ThiesDataSourceConfig.java
│   │   │   │   ├── StlDataSourceConfig.java
│   │   │   │   └── FlywayConfig.java
│   │   │   ├── entity/
│   │   │   │   └── Vente.java
│   │   │   ├── repository/
│   │   │   │   ├── VenteRepository.java
│   │   │   │   ├── VenteRepositoryDakar.java
│   │   │   │   ├── VenteRepositoryThies.java
│   │   │   │   └── VenteRepositoryStl.java
│   │   │   ├── service/
│   │   │   │   ├── MultiVenteService.java
│   │   │   │   ├── SyncService.java
│   │   │   │   └── DatabaseHealthChecker.java
│   │   │   ├── controller/
│   │   │   │   ├── VenteController.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── model/
│   │   │   │   ├── SyncResult.java
│   │   │   │   └── ConflictResolution.java
│   │   │   └── DistributedDatabaseSyncApplication.java
│   │   └── resources/
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   └── fragments/
│   │       │       ├── header.html
│   │       │       └── footer.html
│   │       ├── static/
│   │       │   └── css/
│   │       │       └── style.css
│   │       ├── db/migration/
│   │       │   ├── dakar/
│   │       │   │   └── V1__Create_ventes_table.sql
│   │       │   ├── thies/
│   │       │   │   └── V1__Create_ventes_table.sql
│   │       │   └── stlouis/
│   │       │       └── V1__Create_ventes_table.sql
│   │       ├── sql/
│   │       │   ├── setup_all_databases.sql
│   │       │   ├── setup_dakar.sql
│   │       │   ├── setup_thies.sql
│   │       │   └── setup_stlouis.sql
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       ├── application-test.yml
│   │       └── logback-spring.xml
│   └── test/
│       └── java/com/example/dsms/
│           ├── service/
│           ├── repository/
│           └── controller/
├── logs/
│   ├── dsms-application.log
│   ├── dsms-sync.log
│   └── dsms-error.log
├── pom.xml
├── README.md
├── DATABASE_SETUP.md
├── CONFIGURATION_GUIDE.md
└── DATABASE_SETUP_GUIDE.md
```

## Contribution

### Guidelines

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/AmazingFeature`)
3. Commit les changements (`git commit -m 'Add some AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

### Standards de Code

- Suivre les conventions Java standard
- Ajouter des tests pour les nouvelles fonctionnalités
- Documenter les méthodes publiques avec Javadoc
- Maintenir la couverture de code > 80%

## Ressources Additionnelles

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Flyway Documentation](https://flywaydb.org/documentation/)
- [Thymeleaf Documentation](https://www.thymeleaf.org/documentation.html)
- [MySQL Documentation](https://dev.mysql.com/doc/)

## Support

Pour toute question ou problème:
1. Consulter la section [Dépannage](#dépannage)
2. Vérifier les logs dans `logs/`
3. Consulter les guides: [DATABASE_SETUP.md](DATABASE_SETUP.md) et [CONFIGURATION_GUIDE.md](CONFIGURATION_GUIDE.md)

