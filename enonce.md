# TP 03 — Configuration typée

> Module *Spring Boot · atelier 24h* · Séance 1 · Durée estimée : **1h** · Niveau : intermédiaire

## Objectifs d'apprentissage

À l'issue de ce TP, vous êtes capable de :

- regrouper des clés de configuration dans un record `@ConfigurationProperties` validé, et lire
  l'erreur qui refuse le démarrage sur une valeur fausse ;
- écrire un profil `dev` ; en approfondissement, un profil `prod` et un bean réservé au profil
  `dev` ;
- prévoir quelle source l'emporte quand une clé est définie à la fois dans un fichier, dans un
  profil, dans une variable d'environnement et sur la ligne de commande, puis le vérifier.

## Contexte

Le refuge a un nom, une capacité et une adresse de contact, qui changent d'un environnement à
l'autre ; le jar, lui, reste le même. Vous partez de votre projet à la fin du TP 02. La séance 2
branchera ce projet sur MariaDB : il ne doit contenir aucune configuration de base de données.

## Prérequis

- Le projet du TP 02 : `./mvnw verify` passe, `/actuator/beans` est exposé.
- Le cours de la partie 4 : `application.yaml`, `@ConfigurationProperties`, profils, ordre de
  priorité des sources.
- Port 8081 comme aux TP précédents. Sous `spring-boot:run`, le profil se passe par
  `-Dspring-boot.run.profiles=dev`.

## Instructions

Faites le socle d'abord. L'approfondissement est pour qui a fini ; une étape garde son numéro
d'une section à l'autre.

Vous continuez `NOTES.md`, sous un titre `## TP 03`. Même règle : **prédiction écrite avant
d'exécuter**, sortie **copiée telle quelle**. Ce TP contient des pièges : c'est en exécutant que vous
les verrez. Committez à la fin du socle, puis à la fin de l'approfondissement.

### Socle

**Une configuration typée et validée**

1. Ajoutez au projet la validation, comme le ferait Initializr : sur start.spring.io, reprenez les
   réglages du TP 01, ajoutez la dépendance *Validation*, cliquez sur *Explore* et recopiez dans
   votre `pom.xml` les dépendances qui vous manquent. Notez dans `NOTES.md` combien il y en a, et
   leur `scope`.
2. Ajoutez à `application.yaml` les clés du refuge, sous le préfixe `bestioles.refuge` :

   ```yaml
   bestioles:
     refuge:
       nom: Refuge des Bestioles
       capacite-max: 30
       email-contact: contact@refuge-bestioles.fr
   ```

3. Dans `org.sebsy.bestioles.config`, écrivez le record `RefugeProperties` lié à ce préfixe. Ses
   contraintes : un nom non vide, une capacité entre 1 et 50, une adresse de contact non vide et
   bien formée. Les records `@ConfigurationProperties` sont détectés par un scan que vous activez
   sur la classe `BestiolesApplication`.
4. Dans le même package, écrivez `AffichageRefuge`, un bean `ApplicationRunner` qui reçoit
   `RefugeProperties` et affiche au démarrage, avec `System.out.println`, une ligne de la forme :

   ```text
   >>> Refuge des Bestioles : 30 places
   ```

   Démarrez et collez la ligne obtenue.
5. **Prédiction** : passez `capacite-max` à `0`. Écrivez ce qui va se passer, démarrez, collez le
   bloc `APPLICATION FAILED TO START` complet. Le bloc donne une position sous la forme
   `ligne:colonne` : dites à quoi elle correspond dans **votre** fichier. Remettez `30`.

<details>
<summary>La langue du message</summary>

La ligne `Reason:` d'une contrainte de validation suit la langue de la JVM. Ne la traduisez pas :
collez ce que votre poste affiche.

</details>

**Un profil `dev`**

7. Créez `src/main/resources/application-dev.yaml`. En `dev`, le refuge s'appelle `Refuge (dev)` et
   compte 5 places, et le journal du package `org.sebsy` passe au niveau `DEBUG`. Déplacez dans ce
   fichier le bloc `management` ajouté au TP 02 : `/actuator/beans` ne doit plus être exposé hors
   de `dev`. Écrivez dans `NOTES.md` en une phrase pourquoi.

**Une clé, plusieurs sources : qui gagne ?**

12. Construisez le jar (`./mvnw package`). Recopiez ce tableau dans `NOTES.md` et remplissez la colonne
    « Prédiction » **avant** de lancer quoi que ce soit, puis exécutez les lignes une à une et
    remplissez la colonne « Obtenu » avec la ligne `>>>` affichée.

    | # | Lancement | Prédiction | Obtenu |
        | - | --------- | ---------- | ------ |
    | 1 | `java -jar target/bestioles-0.0.1-SNAPSHOT.jar` | | |
    | 2 | idem, `--spring.profiles.active=dev` | | |
    | 3 | idem 2, avec la variable `BESTIOLES_REFUGE_CAPACITEMAX=12` | | |
    | 4 | idem 2, `--bestioles.refuge.capacite-max=7` en plus | | |
    | 5 | idem 2, avec la variable à 12 **et** l'argument à 7 | | |

    Ajoutez `--server.port=8081` à chaque lancement si votre 8080 est pris. Sous bash, une variable
    se pose en préfixe de la commande : `BESTIOLES_REFUGE_CAPACITEMAX=12 java -jar …`. Sous
    PowerShell, elle se définit pour la session par `$env:BESTIOLES_REFUGE_CAPACITEMAX="12"` et se
    retire par `Remove-Item Env:BESTIOLES_REFUGE_CAPACITEMAX` : retirez-la avant de passer à la
    ligne suivante.
13. Écrivez dans `NOTES.md` l'ordre de priorité que vos cinq résultats démontrent, de la source la
    plus forte à la plus faible.
14. Lancez `./mvnw verify` et committez. Vérifiez avec `git grep -n datasource` que le projet ne
    contient aucune configuration de base de données.

### Approfondissement

**Une configuration typée, suite**

6. **Prédiction** : passez `capacite-max` à `trente`. Écrivez ce qui va se passer, démarrez, collez le bloc. Comparez la ligne `Property:` de ce
   bloc avec celle du bloc précédent et notez la différence. Remettez `30`.
15. **Prédiction** : relancez le jar sans argument de profil, avec la variable
    `SPRING_PROFILES_ACTIVE=dev`. Collez la ligne `>>>`, et dites ce que ce sixième lancement
    ajoute à votre ordre de priorité.

**Des beans et des secrets par profil**

Les étapes 8 et 9 s'appuient sur `RappelService` et `AlerteService` (TP 02, étape 12, en
approfondissement) : faites-la d'abord si elle vous manque.

8. Dans `org.sebsy.bestioles.notif`, ajoutez `ConsoleNotifier`, un `Notifier` actif dans le seul
   profil `dev`, qui écrit `<destinataire> ← <message>` sur la console. **Prédiction** : en `dev`,
   quels beans figureront dans les `dependencies` d'`adoptionService`, de `rappelService` et
   d'`alerteService` ? Démarrez en `dev`, relevez-les sur `/actuator/beans` et collez-les.

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev -Dspring-boot.run.arguments=--server.port=8081
   ```

9. La règle du refuge : en `dev`, **aucun e-mail ne part**, ni pour une adoption, ni pour une
   alerte. Hors `dev`, rien ne change par rapport au TP 02. Obtenez ce résultat sans modifier les
   trois services. Collez les `dependencies` des trois services en `dev`, puis dans le profil par
   défaut. Pour ce second relevé, `beans` n'est plus exposé : ajoutez au lancement l'argument
   `--management.endpoints.web.exposure.include=beans`.
10. `EmailNotifier` signe désormais ses messages avec l'adresse de contact du refuge : sa ligne de
    journal devient `[e-mail de <adresse de contact>] <destinataire> <- <message>`. Relevez sur
    `/actuator/beans` le nom du bean dont `emailNotifier` dépend maintenant.
11. Créez `application-prod.yaml`. En production, l'adresse de contact n'est pas écrite dans le
    dépôt : elle est lue dans la variable d'environnement `BESTIOLES_CONTACT_EMAIL`, par une
    référence `${…}`. Construisez le jar (`./mvnw package`). **Prédiction** : que se passe-t-il au
    lancement en `prod` si la variable n'est pas définie ? Vérifiez, collez la sortie :

    ```bash
    java -jar target/bestioles-0.0.1-SNAPSHOT.jar --server.port=8081 --spring.profiles.active=prod
    ```

    Relancez avec la variable définie et collez la ligne `>>>`. Vérifiez que `/actuator/beans`
    répond 404 dans ce profil.

    La variable se définit comme à l'étape 12, par exemple avec la valeur
    `accueil@refuge-bestioles.fr`.

L'approfondissement est fini quand, en `dev`, ni `adoptionService` ni `alerteService` ne dépendent
d'`emailNotifier`, et que le profil `prod` refuse de démarrer sans `BESTIOLES_CONTACT_EMAIL`.

## Livrables

Le dépôt Git du projet `bestioles/`, qui contient en plus du TP 02 :

- `config/RefugeProperties.java`, `config/AffichageRefuge.java`, et `notif/ConsoleNotifier.java`
  si vous avez fait l'approfondissement ;
- `application.yaml`, `application-dev.yaml`, et `application-prod.yaml` en approfondissement ;
- `NOTES.md`, section `## TP 03` :
    - socle : les dépendances ajoutées (étape 1), la ligne `>>>` (étape 4), le bloc d'échec et sa
      position (étape 5), la phrase sur l'exposition de `beans` (étape 7), le tableau complet et
      l'ordre de priorité (étapes 12 et 13) ;
    - approfondissement : le bloc de l'étape 6 et la différence relevée, le sixième lancement
      (étape 15), les relevés de `/actuator/beans` (étapes 8, 9 et 10), la prédiction et la sortie
      du lancement `prod` (étape 11).

**Terminé quand :** `./mvnw verify` se termine sur `BUILD SUCCESS` ; le démarrage échoue sur une
capacité de 0 et le bloc d'erreur nomme la clé, la valeur et sa position ; les cinq lignes du
tableau portent votre prédiction et la valeur obtenue, et l'ordre de priorité en découle.

## Pour aller plus loin

- Ajoutez le processeur d'annotations de configuration comme le génère Initializr (cochez
  *Spring Configuration Processor* puis *Explore* : il ne s'ajoute pas comme une dépendance
  ordinaire). Compilez, ouvrez `target/classes/META-INF/spring-configuration-metadata.json` et
  relevez la valeur par défaut annoncée pour `bestioles.refuge.capacite-max`.
- **Prédiction** : supprimez la ligne `capacite-max` de `application.yaml` et démarrez. La valeur
  par défaut du point précédent explique-t-elle ce que vous obtenez ?