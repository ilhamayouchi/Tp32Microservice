# Source du projet

Dépôt pédagogique : https://github.com/lachgar/jenkins2.git
Branche main, commit a26275d4dc771a5225408bcd6cc1fad0edbaaaa6.

Les services Java d'origine ont été conservés et adaptés pour ce TP :
- correction des ports, adresses Eureka, et URL inter-services ;
- suppression du conteneur Consul inutilisé (la découverte passe par Eureka) ;
- configuration MySQL avec deux bases et des données de démonstration ;
- Dockerfiles qui réutilisent les JAR Maven construits par Jenkins ;
- analyse SonarQube de car/client avec couverture JaCoCo ;
- configuration de tests indépendante de Docker/MySQL/Eureka.
