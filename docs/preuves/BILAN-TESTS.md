# Bilan des vérifications réellement exécutées

**Date : 22 décembre 2026 UTC.** Environnement Linux, JDK 21, Maven 3.9.6.
Code source de lachgar/jenkins2 (commit a26275d4dc771a5225408bcd6cc1fad0edbaaaa6), adapté pour ce TP.

## Build Maven : SUCCESS

Commande exécutée : mvn -B clean verify, avec une configuration réseau locale pour télécharger les dépendances.

| Service | Compilation | Tests |
|---|---|---|
| car | SUCCESS | 2 réussis |
| client | SUCCESS | 2 réussis |
| gateway | SUCCESS | 1 réussi |
| server_eureka | SUCCESS | 1 réussi |
| Total | BUILD SUCCESS | 6 réussis, 0 échec, 0 erreur |

Les 4 JAR sont générés par Maven, non inclus dans le ZIP car régénérables par mvn clean verify.

## Couverture de lignes JaCoCo réellement obtenue

| Service | Lignes couvertes | Total | Couverture |
|---|---:|---:|---:|
| car | 51 | 67 | 76,1 % |
| client | 16 | 25 | 64,0 % |

Les rapports XML JaCoCo sont joints. Ces chiffres proviennent des tests locaux, pas d'un tableau de bord SonarQube.

## Test d'intégration réel hors Docker

Les quatre JAR Spring Boot ont été exécutés ensemble sur la machine de préparation ; les deux services métier utilisaient H2 en mémoire en remplacement de MySQL pour cette vérification.

- Eureka : enregistrement GATEWAY, SERVICE-CAR, SERVICE-CLIENT confirmé par l'API du registre.
- GET http://127.0.0.1:8888/SERVICE-CLIENT/api/client : HTTP 200 et 3 clients.
- GET http://127.0.0.1:8888/SERVICE-CAR/api/car : HTTP 200 et 3 voitures enrichies avec leur client via le Gateway.

Le fichier test-api-local.txt contient les réponses reçues, vérifiées automatiquement. Les tests n'ont pas utilisé Docker, MySQL réel, Jenkins ou SonarQube.

## Ce qui reste à effectuer sous Windows

Démarrer SonarQube/PostgreSQL et les containers MySQL/Eureka/Gateway/Client/Car avec Docker Compose. Configurer Jenkins et les credentials, effectuer les deux analyses SonarQube, puis tester le webhook GitHub/ngrok. Aucun Quality Gate ou résultat de pipeline Jenkins réussi n'est affirmé.

La tentative de capture navigateur des services locaux a échoué (le binaire Chromium n'est pas installé dans l'environnement d'exécution). Les preuves textuelles réelles sont fournies, et le README comporte des chemins d'images à compléter. Aucune capture fictive n'est jointe.
