# Guide du TP — Jenkins + SonarQube + Docker

## 1. Projet et prérequis Windows

Ouvrir le dossier principal dans IntelliJ en tant que projet Maven. Les quatre POM enfants sont indépendants et le POM racine permet de les compiler ensemble.

Vérifier dans PowerShell :

```powershell
java -version
javac -version
mvn -version
git --version
docker version
docker compose version
```

Choisir un JDK 21 pour Jenkins LTS récent. Le code du professeur est compilé pour Java 17 (Spring Boot 3.2.0 / Spring Cloud 2023.0.0). Ces versions anciennes sont conservées pour la fidélité au TP et destinées à un exercice local, pas à la production. Les dépendances et images doivent être revues avant un déploiement réel.

Démarrer Docker Desktop. Prévoir suffisamment de mémoire pour 4 JVM, MySQL, SonarQube/Elasticsearch et PostgreSQL (si Docker Desktop manque de mémoire, arrêter les TPs inutilisés et augmenter raisonnablement ses ressources).

Construire les JAR et exécuter les tests :

```powershell
mvn clean verify
```

Les tests de Car et Client utilisent H2 en mémoire et un profil test, sans base MySQL externe. Les rapports JaCoCo sont produits dans car/target/site/jacoco/jacoco.xml et client/target/site/jacoco/jacoco.xml.

## 2. Installation Jenkins

Télécharger Jenkins LTS sur https://www.jenkins.io/download/ et l'installer avec un JDK 21. Si port 8080 occupé, choisir 8090 et adapter les URLs Jenkins/ngrok.

Ouvrir http://localhost:8080, déverrouiller avec le mot de passe initial indiqué à l'écran, installer les plugins recommandés et créer un compte administrateur propre.

Installer/vérifier les plugins : Pipeline, Git, GitHub, JUnit, Timestamper, SonarQube Scanner for Jenkins. Pipeline: Stage View est utile pour l'affichage.

Privilégier un compte Windows dédié, non administrateur si possible, avec les permissions nécessaires pour accéder à Docker Desktop et à l'espace de travail. Si le service Jenkins ne voit pas Docker Desktop, vérifier le compte qui exécute le service. Alternative pour le TP : arrêter le service et lancer le WAR officiel depuis une session locale qui a accès à Docker :

```powershell
java -jar jenkins.war --httpPort=8080
```

Ne jamais désactiver l'authentification de Jenkins ou accorder un accès anonyme à l'administration.

Dans Manage Jenkins → Tools :

| Outil | Nom exact dans le pipeline | Installation |
|---|---|---|
| JDK | jdk21 | Indiquer le répertoire du JDK 21 local |
| Maven | maven | 3.9.6 ou version 3.9.x compatible |
| SonarQube Scanner | sonar-scanner (facultatif pour ce script) | Install automatically |

Le pipeline utilise SonarScanner for Maven (goal Maven), pas l'exécutable autonome sonar-scanner. Le plugin Jenkins est nécessaire pour withSonarQubeEnv ; l'installation autonome dans Tools est uniquement pédagogique ici.

## 3. Démarrer SonarQube

Depuis la racine :

```powershell
docker compose -f sonarqube-compose.yml up -d
docker compose -f sonarqube-compose.yml ps
docker compose -f sonarqube-compose.yml logs -f sonarqube
```

Attendre la fin du démarrage. Accéder à http://localhost:9999. Pour une première installation, le compte initial est généralement admin/admin ; choisir un nouveau mot de passe dès la connexion. Le port est limité à 127.0.0.1.

Ce Compose crée SonarQube Community Build et PostgreSQL 16, et conserve leurs données dans des volumes. Les variables JDBC sont SONAR_JDBC_URL/USERNAME/PASSWORD. Le mot de passe PostgreSQL par défaut sonar_pass est une valeur de démonstration locale. Il peut être remplacé via SONAR_DB_PASSWORD avant la première création des volumes.

Si SonarQube ne démarre pas, consulter les logs ; Elasticsearch peut nécessiter davantage de mémoire ou des paramètres système adaptés sur l'hôte Docker/WSL2. Appliquer les instructions de préinstallation de la documentation officielle pour ton environnement, plutôt que désactiver la vérification.

### Créer deux projets

Dans SonarQube → Projects → Create project / Local project :

- Project key = car, nom = car.
- Project key = client, nom = client.

Générer un token pour l'analyse de chaque projet dans le parcours de configuration ou dans My Account → Security. Ne pas enregistrer les tokens dans le dépôt ou dans un screenshot.

### Jenkins Credentials et SonarQube

Manage Jenkins → Credentials → System → Global credentials → Add Credentials.

Ajouter deux credentials Secret text :

- ID : sonar-car-token ; Secret : token associé à car.
- ID : sonar-client-token ; Secret : token associé à client.

Manage Jenkins → System → SonarQube servers :

| Name | Server URL | Server authentication token |
|---|---|---|
| SonarQube-Car | http://localhost:9999 | sonar-car-token |
| SonarQube-Client | http://localhost:9999 | sonar-client-token |

Sauvegarder. Les noms sont sensibles à la correspondance avec le Jenkinsfile.

Le goal SonarScanner for Maven est épinglé à 5.1.0.4751. Il récupère les rapports JaCoCo déjà produits par mvn verify. L'analyse n'implique pas forcément un Quality Gate vert : lire les indicateurs après traitement. Le paramètre ENFORCE_QUALITY_GATE est false par défaut (comme le rapport pédagogique, l'analyse ne bloque pas pour un Gate rouge). Pour bloquer réellement le déploiement, utiliser Build with Parameters et cocher ENFORCE_QUALITY_GATE ; le scanner attendra la décision du Gate. Il n'est pas nécessaire de configurer un webhook SonarQube pour ce mode de polling.

## 4. Dépôt GitHub et Job Jenkins

Créer un dépôt GitHub **vide** personnel, par exemple TP-CICD-SonarQube (le nom est un exemple, aucun dépôt n'a été créé automatiquement).

Dans la racine de l'archive décompressée :

```powershell
git init -b main
git add .
git commit -m "TP CI CD Jenkins SonarQube microservices"
git remote add origin https://github.com/ilhamayouchi/TP-CICD-SonarQube.git
git push -u origin main
```

Adapter l'URL au dépôt effectivement créé. Ne jamais force-push sur un dépôt contenant déjà du travail. Ne pas publier de tokens ou de fichiers .env réels.

Créer le job Jenkins : New Item → Pipeline → cicd-microservices.

- GitHub project : URL du dépôt personnel.
- Build Triggers : GitHub hook trigger for GITScm polling (le Jenkinsfile déclare githubPush).
- Pipeline Definition : Pipeline script from SCM.
- SCM : Git ; Repository URL : URL de ton dépôt ; Credentials si dépôt privé.
- Branch Specifier : */main.
- Script Path : Jenkinsfile.
- Save, puis Build Now (première exécution manuelle nécessaire pour initialiser le trigger et associer le SCM).

Le pipeline utilise bat pour un agent Windows. Il applique :
- checkout scm ;
- quatre builds parallèles, sans ignorer les tests ;
- analyse car et client utilisant withSonarQubeEnv ;
- Docker Compose ;
- test HTTP réel avec attente de l'enregistrement des services Eureka.

Pour suivre exactement le mode Pipeline script du sujet, choisir cette définition et coller docs/Jenkinsfile-inline.txt après adaptation de l'URL. Ne pas combiner les deux définitions.

## 5. Vérification du déploiement Docker

Les Dockerfiles copient les JAR produits par Maven. Ils ne recompilent pas inutilement dans l'image.

Pour un test manuel hors Jenkins, depuis la racine :

```powershell
mvn clean verify
cd deploy
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Les ports internes de Client et Car restent 8081 et 8082. Le Compose mappe correctement 8088:8081 et 8089:8082. Ces ports sont différents des ports HTTP internes du sujet afin de limiter les conflits avec d'autres TPs.

| Service | Port hôte | Port conteneur |
|---|---|---|
| Eureka | 8761 | 8761 |
| Gateway | 8888 | 8888 |
| Client | 8088 | 8081 |
| Car | 8089 | 8082 |
| phpMyAdmin | 8091 | 80 |
| MySQL | non publié | 3306 |

MySQL contient les bases carservicedb et clientservicedb. L'utilisateur de démonstration tp_app (mot de passe tp-app-local par défaut) peut se connecter aux deux. Le script deploy/mysql-init/01-create-car.sql s'exécute à la première création du volume. Les trois clients et trois voitures sont initialisés seulement si les tables sont vides.

Si tu changes les ports/mots de passe, copie deploy/.env.example en deploy/.env et adapte les valeurs. Le script de vérification Jenkins utilise les ports par défaut, ou GATEWAY_PORT/EUREKA_PORT définis dans l'environnement PowerShell/Jenkins. Les identifiants de démonstration sont locaux ; choisir des valeurs fortes pour un environnement réel. Les ports publiés restent liés à 127.0.0.1.

Ne pas supprimer un volume de base de données existant pour corriger un problème sans en sauvegarder les données.

Vérifier :

```powershell
curl.exe http://localhost:8761/
curl.exe http://localhost:8888/SERVICE-CLIENT/api/client
curl.exe http://localhost:8888/SERVICE-CAR/api/car
curl.exe http://localhost:8088/actuator/health
curl.exe http://localhost:8089/actuator/health
```

Attendre l'enregistrement Eureka (quelques dizaines de secondes). Les réponses attendues des deux listes sont des tableaux JSON, les voitures incluent leur client via Gateway. La propriété JSON matricue est conservée telle que dans le modèle pédagogique d'origine.

Depuis la racine, le script reproduit cette vérification :

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\smoke-test.ps1
```

Pour consulter les tables, ouvrir http://localhost:8091 (phpMyAdmin) et se connecter avec l'utilisateur tp_app et son mot de passe choisi.

## 6. Webhook GitHub et ngrok

Installer ngrok depuis https://ngrok.com/download/windows. Dans un terminal local, copier la commande personnelle depuis ton compte ngrok :

```powershell
ngrok config add-authtoken "TON_AUTHTOKEN"
ngrok http 8080
```

Le token est secret. Si Jenkins utilise 8090, adapter cette commande au port. Garder ngrok ouvert pendant l'exercice. Le tunnel rend Jenkins joignable publiquement : conserver l'authentification, les plugins et Jenkins à jour, et limiter ses permissions.

Créer un secret de webhook aléatoire : dans Jenkins Credentials, créer un Secret text, puis Manage Jenkins → System → GitHub → Advanced → Shared secrets → Add shared secret (selon la version du plugin). Choisir ce secret. Dans GitHub → dépôt personnel → Settings → Webhooks → Add webhook :

- Payload URL : https://TON-DOMAINE-NGROK/github-webhook/
- Content type : application/json
- Secret : même secret de webhook
- SSL verification : activée
- Events : Just the push event
- Active : coché

Le secret du webhook est différent de l'authtoken ngrok et des tokens SonarQube. Ne jamais le placer dans le dépôt.

Test du déclenchement :

```powershell
git add README.md
git commit -m "test: declenchement webhook"
git push
```

Modifier le README avant le commit pour créer un véritable changement. Vérifier Recent Deliveries côté GitHub (statut HTTP 2xx) puis le nouveau numéro de build et la cause GitHub côté Jenkins. Vérifier également l'analyse récente sur car/client et les API accessibles.

Ce job est configuré pour les pushes sur main. Le déclenchement et l'analyse de pull requests nécessitent une configuration Multibranch/PR spécifique et éventuellement une édition SonarQube compatible. Ne jamais déployer automatiquement le code non approuvé d'une PR externe sur un agent ayant accès à Docker ou aux secrets.

## 7. Après le TP

- Arrêter ngrok avec Ctrl+C et désactiver le webhook temporaire.
- Depuis deploy : `docker compose down`.
- Depuis la racine : `docker compose -f sonarqube-compose.yml down`.

Ces commandes n'effacent pas les volumes persistants.

## Références

- Dépôt de base : https://github.com/lachgar/jenkins2
- Jenkins Windows : https://www.jenkins.io/doc/book/installing/windows/
- Java requis par Jenkins : https://www.jenkins.io/doc/book/platform-information/support-policy-java/
- Jenkinsfile : https://www.jenkins.io/doc/book/pipeline/jenkinsfile/
- Plugin GitHub : https://plugins.jenkins.io/github/
- SonarQube Docker : https://docs.sonarsource.com/sonarqube-community-build/server-installation/from-docker-image/set-up-and-start-container
- SonarQube JDBC : https://docs.sonarsource.com/sonarqube-community-build/server-installation/system-properties/system-properties
