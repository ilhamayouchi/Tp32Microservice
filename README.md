# TP : Pipeline CI/CD avec Jenkins, SonarQube, Docker et GitHub

**Étudiante : Ilham Ayouchi**

## Objectif

Automatiser la compilation, les tests, l'analyse de qualité et le déploiement des microservices Car, Client, Gateway et Eureka.

## Architecture

```mermaid
flowchart LR
    A[GitHub] --> B[Webhook ngrok]
    B --> C[Jenkins]
    C --> D[Build et tests Maven]
    D --> E[Analyse SonarQube car et client]
    E --> F[Docker Compose]
```

```mermaid
flowchart LR
    U[Navigateur] --> G[Gateway : 8888]
    G --> C[Client : 8081]
    G --> V[Car : 8082]
    G -. découverte .-> E[Eureka : 8761]
    C -. enregistrement .-> E
    V -. enregistrement .-> E
    V --> G
    C --> DB[(MySQL clientservicedb)]
    V --> DB2[(MySQL carservicedb)]
```

## Technologies

Spring Boot, Spring Cloud Eureka, Spring Cloud Gateway, Maven, Jenkins, SonarQube, PostgreSQL, MySQL, Docker Compose, GitHub et ngrok.

## Lancement

### 1. Compiler et tester les microservices

```bash
mvn clean verify
```

### 2. Démarrer SonarQube et PostgreSQL

```bash
docker compose -f sonarqube-compose.yml up -d
```

SonarQube : http://localhost:9999

### 3. Démarrer les microservices avec Docker

```bash
cd deploy
docker compose up -d --build
docker compose ps
```

### 4. Vérifier les services

| Service | URL |
|---|---|
| Eureka | http://localhost:8761 |
| Gateway — Clients | http://localhost:8888/SERVICE-CLIENT/api/client |
| Gateway — Voitures | http://localhost:8888/SERVICE-CAR/api/car |
| Client direct | http://localhost:8088/api/client |
| Car direct | http://localhost:8089/api/car |
| phpMyAdmin | http://localhost:8091 |

## Pipeline Jenkins

Configurer JDK sous le nom `jdk21`, Maven sous le nom `maven` et les deux configurations SonarQube `SonarQube-Car` et `SonarQube-Client`.

Le pipeline réalise :

1. Clonage du dépôt GitHub.
2. Compilation et tests des quatre microservices en parallèle.
3. Analyse SonarQube de Car et Client.
4. Déploiement via Docker Compose.
5. Vérification des API.

Voir [GUIDE-TP.md](docs/GUIDE-TP.md) pour les étapes Jenkins, SonarQube, GitHub et ngrok.

## Captures d'écran à ajouter après exécution

Les chemins ci-dessous sont des emplacements pour tes captures réelles. Les images ne sont pas fournies.

### Configuration Jenkins

![Configuration des outils Jenkins](screenshots/jenkins-tools.png)

### Analyse SonarQube — Car

![Analyse SonarQube Car](screenshots/sonarqube-car.png)

### Analyse SonarQube — Client

![Analyse SonarQube Client](screenshots/sonarqube-client.png)

### Pipeline Jenkins

![Pipeline Jenkins](screenshots/jenkins-pipeline.png)

### Conteneurs Docker

![Conteneurs Docker](screenshots/docker-containers.png)

### Eureka Server

![Dashboard Eureka](screenshots/eureka.png)

### Test API Car

![Test API Car](screenshots/api-car.png)

### Webhook GitHub

![Webhook GitHub](screenshots/webhook.png)

## Conclusion

Ce TP permet d'intégrer l'analyse de qualité SonarQube dans un pipeline CI/CD et d'automatiser le déploiement de microservices.

Les résultats réellement vérifiés sont détaillés dans [BILAN-TESTS.md](docs/preuves/BILAN-TESTS.md).
