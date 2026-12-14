# TP 04 — Mapper l'existant

> Module *Spring Boot · atelier 24h* · Séance 2 · Durée estimée : **1h** · Niveau : intermédiaire

## Objectifs d'apprentissage

À l'issue de ce TP, vous êtes capable de :

- brancher Bestioles sur MariaDB 12.3 démarrée par Docker Compose, schéma et données posés par
  Flyway ;
- écrire les entités `Species`, `Animal`, `Person` et `Role` jusqu'à ce que `ddl-auto: validate`
  accepte de démarrer ;
- provoquer un refus de `validate` sur une colonne mal mappée, et lire le message.

## Contexte

Le refuge n'a pas attendu Spring pour avoir une base : six tables, exportées en décembre 2025.
Flyway pose ce schéma (`V1`) et ses données (`V2`) ; vos entités s'y conforment, pas l'inverse.
Vous partez de votre projet à la fin du TP 03.

## Prérequis

- Le projet du TP 03 : `./mvnw verify` passe, et le projet ne contient aucune
  configuration de base de données.
- Docker démarré : `docker run --rm hello-world` répond. Vous n'avez pas à installer MariaDB, ni à
  libérer le port 3306 : le conteneur publie la base sur un port choisi au hasard.
  Docker absent de votre poste, ou une commande `docker` qui échoue : voir `ANNEXE-DOCKER.md`,
  jointe à l'archive de ce TP (installation, réglages, messages d'erreur courants).
- Le cours de la partie 1 : `ddl-auto`, Flyway, `@Entity`, `@ManyToMany`.
- Les deux migrations fournies dans l'archive de ce TP, sous
  `starter/src/main/resources/db/migration/` : `V1__schema.sql` et `V2__donnees.sql`.
- Port 8081 comme aux TP précédents, si votre 8080 est pris.

## Instructions

Faites le socle d'abord. L'approfondissement est pour qui a fini ; ses étapes suivent celles du
socle.

Vous continuez `NOTES.md`, sous un titre `## TP 04`. Même règle qu'à la séance 1 : **prédiction
écrite avant d'exécuter**, sortie **copiée telle quelle**. Ce TP contient des pièges : c'est en
exécutant que vous les verrez. Committez à la fin du socle, puis à la fin de l'approfondissement.

Les deux fichiers SQL sont **donnés** : vous les copiez sans les modifier.

### Socle

**La base, par Docker Compose et Flyway**

1. Sur start.spring.io, reprenez les réglages du TP 01 et ajoutez *Spring Data JPA*, *Flyway
   Migration*, *MariaDB Driver* et *Docker Compose Support*. Cliquez sur *Explore* et recopiez dans
   votre `pom.xml` les dépendances qui vous manquent. Notez dans `NOTES.md` combien il y en a, leur
   `scope`, et pour chacune la case cochée qui l'a fait venir.
2. *Explore* montre aussi un `compose.yaml`. Ne le reprenez pas : il tire l'image `latest` et des
   noms génériques. Écrivez à la racine du projet celui du cours :

   ```yaml
   services:
     mariadb:
       image: 'mariadb:12.3'
       environment:
         - 'MARIADB_DATABASE=bestioles'
         - 'MARIADB_USER=bestioles'
         - 'MARIADB_PASSWORD=bestioles'
         - 'MARIADB_ROOT_PASSWORD=root'
       ports:
         - '3306'
   ```

3. Complétez `application.yaml` avec les trois réglages du cours : Hibernate vérifie le schéma sans
   jamais le modifier, la session JPA ne reste pas ouverte pendant le rendu, et le SQL émis
   s'affiche dans la console. N'écrivez ni URL, ni utilisateur, ni mot de passe.
4. Copiez `V1__schema.sql` et `V2__donnees.sql` dans `src/main/resources/db/migration/`. Lisez
   `V1`. Notez dans `NOTES.md` les colonnes qui acceptent `NULL`, et les deux tables qui
   n'auront pas d'entité.
5. **Prédiction** : vous n'avez encore écrit aucune entité, et `validate` est actif. L'application
   démarre-t-elle ? Écrivez votre réponse, puis lancez :

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
   ```

   Collez les lignes de `DockerCli`, toutes les lignes Flyway, et la ligne `Started`.

**Des entités qui épousent les tables**

6. Dans `org.sebsy.bestioles.model`, écrivez les entités du schéma, **une à la fois**, en démarrant
   l'application après chacune : `Species`, puis `Animal` (avec une énumération `Sex`), puis
   `Person`, puis `Role`. Les règles du module :
   - identifiants `Integer`, générés par la base ;
   - un constructeur sans argument `protected`, et ce dont vous avez besoin en plus ;
   - `@Column` seulement quand le nom de la colonne ou une contrainte diffère de ce que les noms
     par défaut donneraient ;
   - les associations `ManyToOne` en chargement paresseux ;
   - aucune entité pour les tables de jointure, et pas encore de rôles sur `Person` (séance 4) ;
   - un `toString()` qui affiche l'identifiant et le nom, sans association ni mot de passe.

   Chaque fois que `validate` refuse de démarrer, collez dans `NOTES.md` la ligne
   `Schema validation: …`, puis corrigez **l'entité**, jamais le SQL.
7. Une fois les quatre entités acceptées, lancez `./mvnw verify`. Collez la ligne `Tests run:` du
   bilan et le verdict. Si le build échoue, trouvez pourquoi et corrigez sans supprimer de test ;
   notez la cause en une phrase.

<details>
<summary>Si le build échoue</summary>

Lisez la première ligne `Caused by:` de la trace. Puis cherchez ce qui diffère entre un lancement
de l'application par `spring-boot:run` et un lancement des tests par `verify`.

</details>

**Faire refuser `validate`**

8. **Prédiction** : dans `Animal`, mappez le champ `color` sur une colonne `couleur`. Écrivez ce
   qui va se passer au démarrage, démarrez, collez la ligne `Schema validation: …`. Remettez
   ensuite `color`.

### Approfondissement

**Où est la base ?**

9. La ligne `FlywayExecutor` donne l'adresse de la base. Relevez le port, puis comparez-le avec ce
   que répond `docker compose port mariadb 3306` pendant que l'application tourne. Arrêtez
   l'application, relancez-la, et relevez le port une seconde fois. Notez ce que vous en concluez
   sur le fait d'écrire ce port dans `application.yaml`.
10. Pendant que l'application tourne, interrogez la table de Flyway :

    ```bash
    docker compose exec mariadb mariadb -ubestioles -pbestioles bestioles \
      -e "select version, description, checksum, installed_on, success from flyway_schema_history"
    ```

    Collez le résultat. Comparez `installed_on` avec l'heure de votre machine au moment du premier
    démarrage, et expliquez l'écart s'il y en a un.

**Ce que `validate` compare, et ce que `update` fait**

11. Le cours a dit ce que fait `update` d'une colonne renommée dans l'entité. Vérifiez-le : remettez
    la même erreur de nom, mais lancez cette fois avec
    `-Dspring-boot.run.arguments="--server.port=8081 --spring.jpa.hibernate.ddl-auto=update"`.
    Démarrez, puis collez le SQL de modification qu'a émis Hibernate et le résultat de :

    ```bash
    docker compose exec mariadb mariadb -ubestioles -pbestioles bestioles \
      -e "show columns from animal; select id, name, color, couleur from animal limit 3"
    ```

    Expliquez en deux phrases ce que ce mode aurait fait en production, en vous appuyant sur ces
    lignes : ce que l'application lit désormais, et ce que la base garde.
12. Provoquez un second refus de `validate`, d'une autre nature que le nom de colonne, sur
    l'entité de votre choix. Collez la ligne obtenue et dites ce que `validate` a comparé.
13. Remettez les entités dans leur état correct. La base garde la colonne ajoutée à l'étape 11 :
    supprimez-la en repartant d'une base vide, puis vérifiez que Flyway rejoue les deux
    migrations.

    ```bash
    docker compose down -v
    ```

    Relancez l'application, puis `./mvnw verify`, et committez.

L'approfondissement est fini quand `NOTES.md` contient au moins deux lignes `Schema validation: …`
différentes, copiées de votre terminal, et que Flyway a rejoué les deux migrations sur une base
vide.

## Livrables

Le dépôt Git du projet `bestioles/`, qui contient en plus du TP 03 :

- `compose.yaml`, et les dépendances de l'étape 1 dans `pom.xml` ;
- `src/main/resources/db/migration/V1__schema.sql` et `V2__donnees.sql`, identiques aux fichiers
  fournis ;
- `model/Species.java`, `Animal.java`, `Sex.java`, `Person.java`, `Role.java` ;
- `application.yaml` complété ;
- `NOTES.md`, section `## TP 04` :
  - socle : les dépendances et leur `scope` (étape 1), les colonnes nullables et les tables sans
    entité (étape 4), la prédiction et les lignes du premier démarrage (étape 5), chaque refus
    rencontré en écrivant les entités (étape 6), la cause de l'échec de `verify` s'il y en a eu un
    (étape 7), la prédiction et la sortie de l'étape 8 ;
  - approfondissement : les deux ports et votre conclusion (étape 9), le contenu de
    `flyway_schema_history` et l'explication de `installed_on` (étape 10), les sorties et
    l'explication de l'étape 11, la sortie de l'étape 12 et ce que `validate` a comparé.

**Terminé quand :** l'application démarre avec `ddl-auto: validate` et les quatre entités, et un
second démarrage affiche ``Schema `bestioles` is up to date. No migration necessary.`` ;
`./mvnw verify` se termine sur `BUILD SUCCESS` ; `NOTES.md` contient la ligne
`Schema validation: …` de l'étape 8, copiée de votre terminal.

## Pour aller plus loin

- **Prédiction** : remplacez `@ManyToMany` par `@OneToMany` sur `Person.animals`, sans rien
  changer d'autre. `validate` refuse-t-il ? Vérifiez. Puis cherchez dans `V2__donnees.sql` la
  donnée que ce mapping décrirait mal, et expliquez pourquoi `validate` ne l'a pas vu. Remettez
  `@ManyToMany`.
