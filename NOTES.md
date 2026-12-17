## TP 01

**Générer le projet**

1. J'ai pris la version 25 temurin depuis Project Structure de IntelliJ, et comme c'est le PC d'entreprise qui est en java 21, j'ai choisi d'appliquer la version 25 seulement à mon termianl que je vais utiliser pour ce projet :

```bash
    export JAVA_HOME=$HOME/.jdks/temurin-25.0.5.1
    export PATH="$JAVA_HOME/bin:$PATH"
    java -version
```
2. *Dans `pom.xml`, notez dans `NOTES.md` **chaque** dépendance déclarée (son `artifactId`, et son
   `scope` s'il y en a un), puis combien portent une balise `<version>`. D'où viennent les versions
   des autres ? Une phrase.*

- `spring-boot-starter-actuator` :
    - Dépendance ajoutée à la main à la page de génération
    - Pas de scope
- `spring-boot-starter-webmvc` :
    - Dépendance ajoutée à la main à la page de génération
    - Pas de scope
- `spring-boot-devtools` :
    - Dépendance ajoutée à la main à la page de génération
    - Scope runtime : utilisé quand le projet est lancé
- `spring-boot-starter-actuator-test` :
    - Tests pour actuator ajouté automatiquement
    - Scope test : utilisé quand on lance les tests
- `spring-boot-starter-webmvc-test` :
    - Tests pour webmvc ajouté automatiquement
    - Scope test : utilisé quand on lance les tests

3. Premier commit, du projet tel que généré :

   ```bash
   git init -b main
   git remote add origin git@github.com:alexandrebrgn/bestioles_alexandre.git
   git add .
   git commit -m "Projet généré sur start.spring.io"
   git push --set-upstream origin main
   ```

4. **Prédiction** : *le projet généré contient déjà un test. Que vérifie-t-il ? Notez-le, puis
   lancez :*

   ```bash
   ./mvnw verify
   ```

   Le premier lancement télécharge Maven et les dépendances : quelques minutes. Collez la ligne
   `Tests run:` du résumé et la ligne `BUILD …`.

**Prédiction** : De ce que je vois il n'a l'air de rien tester, bien qu'il porte le bean `@Test`, le test `contextLoads` ne comporte rien.

`./mvnw verify` :
```bash
[INFO] Scanning for projects...
Downloading from nexus: https://nexus-aws.lumiplan.com/repository/maven-public/org/springframework/boot/spring-boot-starter-parent/4.2.0/spring-boot-starter-parent-4.2.0.pom
[WARNING] GET request to https://nexus-aws.lumiplan.com/repository/maven-public/org/springframework/boot/spring-boot-starter-parent/4.2.0/spring-boot-starter-parent-4.2.0.pom failed (attempt 1 of 4) due to java.net.SocketException: Connection reset. Retrying immediately...
[WARNING] GET request to https://nexus-aws.lumiplan.com/repository/maven-public/org/springframework/boot/spring-boot-starter-parent/4.2.0/spring-boot-starter-parent-4.2.0.pom failed (attempt 2 of 4) due to java.net.SocketException: Connection reset. Retrying immediately...
[WARNING] GET request to https://nexus-aws.lumiplan.com/repository/maven-public/org/springframework/boot/spring-boot-starter-parent/4.2.0/spring-boot-starter-parent-4.2.0.pom failed (attempt 3 of 4) due to java.net.SocketException: Connection reset. Retrying immediately...
[ERROR] [ERROR] Some problems were encountered while processing the POMs:
[FATAL] Non-resolvable parent POM for org.sebsy:bestioles:0.0.1-SNAPSHOT: The following artifacts could not be resolved: org.springframework.boot:spring-boot-starter-parent:pom:4.2.0 (absent): Could not transfer artifact org.springframework.boot:spring-boot-starter-parent:pom:4.2.0 from/to nexus (https://nexus-aws.lumiplan.com/repository/maven-public/): Connection reset and 'parent.relativePath' points at no local POM @ line 5, column 10
 @ 
[ERROR] The build could not read 1 project -> [Help 1]
[ERROR]   
[ERROR]   The project org.sebsy:bestioles:0.0.1-SNAPSHOT (/home/homes/alexandre.b/Documents/supdevinci/java/bestioles/pom.xml) has 1 error
[ERROR]     Non-resolvable parent POM for org.sebsy:bestioles:0.0.1-SNAPSHOT: The following artifacts could not be resolved: org.springframework.boot:spring-boot-starter-parent:pom:4.2.0 (absent): Could not transfer artifact org.springframework.boot:spring-boot-starter-parent:pom:4.2.0 from/to nexus (https://nexus-aws.lumiplan.com/repository/maven-public/): Connection reset and 'parent.relativePath' points at no local POM @ line 5, column 10 -> [Help 2]
[ERROR] 
[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
[ERROR] Re-run Maven using the -X switch to enable full debug logging.
[ERROR] 
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/ProjectBuildingException
[ERROR] [Help 2] http://cwiki.apache.org/confluence/display/MAVEN/UnresolvableModelException
```

Après recherches, c'est car le PC fait passer tous les projets spring (tous nos back sont en java spring) par un nexus de l'entreprise pour lequel il me faudrait le VPN mais je ne l'ai jamais encore configuré, donc je vais contourner le problème

Du coup le test passe bien comme prévu car rien n'est testé

```bash
...
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
...
[INFO] BUILD SUCCESS
...
```
**Lancer, puis appeler**

5. Lancez l'application :

   ```bash
    ./mvnw spring-boot:run
   ```

   *Collez la ligne `Started BestiolesApplication in …` du démarrage réussi.*

   ```bash
    Started BestiolesApplication in 1.049 seconds (process running for 1.246)
    ```

6. Dans un second terminal, appelez la sonde de santé et collez la réponse :

   ```bash
   curl localhost:8081/actuator/health
   ```

    ```bash
    {"groups":["liveness","readiness"],"status":"UP"}
    ```

**Le premier endpoint**

8. *Redémarrez. Pour chacun des trois appels, écrivez d'abord la réponse attendue, puis exécutez et
   collez la réponse obtenue :*

   ```bash
   curl "localhost:8081/hello?name=Lea"
   curl localhost:8081/hello
   curl "localhost:8081/hello?name="
   ```

   Prédictions :
    - Bonjour Lea !
    - Bonjour monde !
    - Bonjour monde !

9. L'application a redémarré en une fraction de seconde sans que le processus Java s'arrête : seul le contexte Spring a été rechargé, alors que la JVM tournait déjà depuis environ 22 minutes.

<details>
<summary>Rien ne se passe après la recompilation</summary>

*DevTools surveille le dossier `target/classes`. Un IDE qui compile ailleurs, ou qui ne compile qu'à
la demande, ne déclenche rien. Vérifiez que votre IDE construit le projet avec Maven, ou utilisez
`./mvnw compile`.*

</details>

10. **Prédiction** : *laissez `HelloController` où il est, et déplacez cette fois
    `BestiolesApplication` dans un package `org.sebsy.bestioles.app`. Écrivez ce que va répondre
    `curl -i localhost:8081/hello` (code HTTP compris), redémarrez, appelez, collez la ligne de
    statut et le corps. Expliquez l'écart en une phrase, puis remettez la classe à sa place et
    vérifiez que `./mvnw verify` repasse.*

    Un code 404 NOT FOUND va être provoqué.

### Approfondissement

11.

    1. Bloc qui explique pourquoi `DispatcherServletAutoConfiguration` a été appliquée (section `Positive matches`) :

       ```
          DispatcherServletAutoConfiguration matched:
             - @ConditionalOnClass found required class 'org.springframework.web.servlet.DispatcherServlet' (OnClassCondition)
             - found 'session' scope (OnWebApplicationCondition)
       ```

    2. `JacksonAutoConfiguration` a été déclenchée par la présence de la classe
       `tools.jackson.databind.json.JsonMapper` :

       ```
          JacksonAutoConfiguration matched:
             - @ConditionalOnClass found required class 'tools.jackson.databind.json.JsonMapper' (OnClassCondition)
       ```

    3. **Prédiction** : dans les `Negative matches`, car il n'y a pas de base de données.

       **Résultat** : elle n'est nulle part dans le rapport. En Spring Boot 4, elle est dans le module `spring-boot-jdbc`, qui n'est pas dans le projet.

12. **Prédiction** : non, DevTools n'est pas dans le jar.

    - Taille du jar : 22 Mo
    - Nombre de jars dans `BOOT-INF/lib/` : 42
    - DevTools n'est pas dans la liste : prédiction correcte.

    
13. Lignes du manifeste :

    ```
    Main-Class: org.springframework.boot.loader.launch.JarLauncher
    Start-Class: org.sebsy.bestioles.BestiolesApplication
    ```

    - `JarLauncher` : lancée en premier par `java -jar`, elle charge les jars de `BOOT-INF/lib/` puis appelle la `Start-Class`.
    - `BestiolesApplication` : notre classe, son `main` démarre Spring.

    Dossier `META-INF/` supprimé ensuite.

14. Lancement du jar :

    ```
    2026-12-14T02:39:15.349+01:00  INFO 29093 --- [bestioles] [           main] o.sebsy.bestioles.BestiolesApplication   : Started BestiolesApplication in 6.665 seconds (process running for 7.836)
    ```

    `curl "localhost:8081/hello?name=Alexandre"` → `Bonjour, Alexandre !`

    Thread : `main` avec le jar, `restartedMain` à l'étape 5. DevTools n'est actif qu'avec `./mvnw spring-boot:run`, pas dans le jar.

___

## TP 02

1. `Notifier` et `EmailNotifier` créés dans `org.sebsy.bestioles.notif`.

2. `AdoptionService` créé dans `org.sebsy.bestioles.service`.

3. **Prédiction** : l'application ne démarre pas, car aucun bean `Clock` n'existe.

    ```
    ***************************
    APPLICATION FAILED TO START
    ***************************

    Description:

    Parameter 1 of constructor in org.sebsy.bestioles.service.AdoptionService required a bean of type 'java.time.Clock' that could not be found.


    Action:

    Consider defining a bean of type 'java.time.Clock' in your configuration.
    ```

    Le paramètre 1 est `clock` (le 2e paramètre du constructeur, on compte à partir de 0).

4. `HorlogeConfig` créé dans `org.sebsy.bestioles.config`. L'application démarre :

    ```
    2026-12-14T02:46:03.605+01:00  INFO 30394 --- [bestioles] [  restartedMain] o.sebsy.bestioles.BestiolesApplication   : Started BestiolesApplication in 5.316 seconds (process running for 6.175)
    ```

6. `/actuator/beans` :

    ```json
    "adoptionService": {
      "dependencies": ["emailNotifier", "clock"],
      "type": "org.sebsy.bestioles.service.AdoptionService"
    },
    "clock": {
      "dependencies": ["horlogeConfig"],
      "type": "java.time.Clock$SystemClock"
    }
    ```

    `clock` dépend de `horlogeConfig` car c'est sa méthode `@Bean` qui crée l'horloge.

**Deux `Notifier`, un seul constructeur**

7. Spring cherche un bean par type : deux beans sont des `Notifier`, il ne sait pas lequel prendre. Il ne choisit pas au hasard pour éviter un comportement imprévisible.

Mon bloc ajoute la remarque sur le flag `-parameters` (le nom du paramètre `notifier` ne correspond à aucun bean).

11. **Prédiction** : `emailNotifier` et `clock`.

    Liste réelle :

    ```json
    ["emailNotifier", "clock"]
    ```

### Approfondissement

5. **Prédiction** : `01/01/2027`, car 23h30 UTC = 00h30 à Paris.

    ```
    [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
    ```

8. **Prédiction** : non, pas de jar.

    ```
    [ERROR] BestiolesApplicationTests.contextLoads » IllegalState Failed to load ApplicationContext
    ```

    `package` lance les tests avant de créer le jar : le test `contextLoads` démarre Spring, qui échoue à cause du conflit.

9. `javap` montre `MethodParameters` avec `notifier` et `clock` : les noms sont déjà compilés. La piste `-parameters` n'explique pas l'erreur.

12. **Prédiction** : `rappelService` → `smsNotifier`, `alerteService` → `emailNotifier`, `smsNotifier`.

    ```json
    "rappelService": ["smsNotifier"]
    "alerteService": ["emailNotifier", "smsNotifier"]
    ```

14. **Prédiction** : l'application ne démarre pas, cycle entre `chenil` et `soigneur`.

    ```
    ***************************
    APPLICATION FAILED TO START
    ***************************

    Description:

    The dependencies of some of the beans in the application context form a cycle:

    ┌─────┐
    |  chenil defined in file [/home/homes/alexandre.b/Documents/supdevinci/java/bestioles_v2/target/classes/org/sebsy/bestioles/cycle/Chenil.class]
    ↑     ↓
    |  soigneur defined in file [/home/homes/alexandre.b/Documents/supdevinci/java/bestioles_v2/target/classes/org/sebsy/bestioles/cycle/Soigneur.class]
    └─────┘


    Action:

    Relying upon circular references is discouraged and they are prohibited by default. Update your application to remove the dependency cycle between beans. As a last resort, it may be possible to break the cycle automatically by setting spring.main.allow-circular-references to true.
    ```

15. **Prédiction** : l'application démarre.

    ```
    Action:

    Despite circular references being allowed, the dependency cycle between beans could not be broken. Update your application to remove the dependency cycle.
    ```

    Avec l'injection par constructeur, il faut `soigneur` pour créer `chenil` et `chenil` pour créer `soigneur` : aucun des deux ne peut être créé en premier.

16. Troisième bean `Registre` qui contient la liste des pensionnaires.

    ```json
    "chenil": ["registre", "soigneur"]
    "soigneur": ["registre"]
    "registre": []
    ```

18. **Prédiction** : l'application ne démarre pas, aucun bean ne s'appelle `SmsNotifier`.

    ```
    ***************************
    APPLICATION FAILED TO START
    ***************************

    Description:

    Parameter 0 of constructor in org.sebsy.bestioles.service.RappelService required a bean of type 'org.sebsy.bestioles.notif.Notifier' that could not be found.

    The injection point has the following annotations:
    	- @org.springframework.beans.factory.annotation.Qualifier("SmsNotifier")

    The following candidates were found but could not be injected:
    	- User-defined bean
    	- User-defined bean


    Action:

    Consider revisiting the entries above or defining a bean of type 'org.sebsy.bestioles.notif.Notifier' in your configuration.
    ```

___

## TP 03

**Une configuration typée et validée**

1. 2 dépendances ajoutées :
    - `spring-boot-starter-validation` : pas de scope
    - `spring-boot-starter-validation-test` : scope test

4. Ligne affichée au démarrage :

    ```
    >>> Refuge des Bestioles : 30 places
    ```

5. **Prédiction** : l'application ne démarre pas, car la capacité doit être au moins 1.

    ```
    ***************************
    APPLICATION FAILED TO START
    ***************************

    Description:

    Binding to target org.sebsy.bestioles.config.RefugeProperties failed:

        Property: bestioles.refuge.capaciteMax
        Value: "0"
        Origin: class path resource [application.yaml] - 14:19
        Reason: must be greater than or equal to 1


    Action:

    Update your application's configuration
    ```

    `14:19` : ligne 14 de `application.yaml` (`capacite-max: 0`), colonne 19 = début de la valeur `0`.

**Un profil `dev`**

7. `/actuator/beans` montre toute la structure interne de l'application : il ne doit pas être visible en production.

**Une clé, plusieurs sources : qui gagne ?**

12.

| # | Lancement | Prédiction | Obtenu |
| - | --------- | ---------- | ------ |
| 1 | `java -jar target/bestioles-0.0.1-SNAPSHOT.jar` | `>>> Refuge des Bestioles : 30 places` | `>>> Refuge des Bestioles : 30 places` |
| 2 | idem, `--spring.profiles.active=dev` | `>>> Refuge (dev) : 5 places` | `>>> Refuge (dev) : 5 places` |
| 3 | idem 2, avec la variable `BESTIOLES_REFUGE_CAPACITEMAX=12` | `>>> Refuge (dev) : 12 places` | `>>> Refuge (dev) : 12 places` |
| 4 | idem 2, `--bestioles.refuge.capacite-max=7` en plus | `>>> Refuge (dev) : 7 places` | `>>> Refuge (dev) : 7 places` |
| 5 | idem 2, avec la variable à 12 **et** l'argument à 7 | `>>> Refuge (dev) : 7 places` | `>>> Refuge (dev) : 7 places` |

13. De la plus forte à la plus faible : argument de ligne de commande > variable d'environnement > `application-dev.yaml` > `application.yaml`.

### Approfondissement

6. **Prédiction** : l'application ne démarre pas, `trente` n'est pas un nombre.

    ```
    ***************************
    APPLICATION FAILED TO START
    ***************************

    Description:

    Failed to bind properties under 'bestioles.refuge.capacite-max' to int:

        Property: bestioles.refuge.capacite-max
        Value: "trente"
        Origin: class path resource [application.yaml] - 8:19
        Reason: failed to convert java.lang.String to @jakarta.validation.constraints.Min @jakarta.validation.constraints.Max int (caused by java.lang.NumberFormatException: For input string: "trente")

    Action:

    Update your application's configuration
    ```

    Différence : ici `capacite-max` (nom de la clé dans le fichier), à l'étape 5 `capaciteMax` (nom du champ du record). L'erreur arrive à la conversion, avant la validation.

15. **Prédiction** : `>>> Refuge (dev) : 5 places`.

    ```
    >>> Refuge (dev) : 5 places
    ```

    Une variable d'environnement peut aussi activer un profil.

8. **Prédiction** : `adoptionService` → `emailNotifier`, `clock` ; `rappelService` → `smsNotifier` ; `alerteService` → les trois `Notifier`.

    ```json
    "adoptionService": ["emailNotifier", "clock"]
    "rappelService": ["smsNotifier"]
    "alerteService": ["consoleNotifier", "emailNotifier", "smsNotifier"]
    ```

9. `EmailNotifier` en `@Profile("!dev")`, `ConsoleNotifier` en `@Primary`.

    En `dev` :

    ```json
    "adoptionService": ["consoleNotifier", "clock"]
    "rappelService": ["smsNotifier"]
    "alerteService": ["consoleNotifier", "smsNotifier"]
    ```

    Profil par défaut :

    ```json
    "adoptionService": ["emailNotifier", "clock"]
    "rappelService": ["smsNotifier"]
    "alerteService": ["emailNotifier", "smsNotifier"]
    ```

10. `emailNotifier` dépend de :

    ```json
    ["bestioles.refuge-org.sebsy.bestioles.config.RefugeProperties"]
    ```

11. **Prédiction** : l'application ne démarre pas, la variable n'existe pas.

    Sans la variable :

    ```
    ***************************
    APPLICATION FAILED TO START
    ***************************

    Description:

    Binding to target org.sebsy.bestioles.config.RefugeProperties failed:

        Property: bestioles.refuge.emailContact
        Value: "${BESTIOLES_CONTACT_EMAIL}"
        Origin: class path resource [application-prod.yaml] from bestioles-0.0.1-SNAPSHOT.jar - 3:20
        Reason: must be a well-formed email address


    Action:

    Update your application's configuration
    ```

    Avec `BESTIOLES_CONTACT_EMAIL=accueil@refuge-bestioles.fr` :

    ```
    >>> Refuge des Bestioles : 30 places
    ```

    `/actuator/beans` répond `404`.

___

## TP 04

**La base, par Docker Compose et Flyway**

1. 7 dépendances ajoutées :

    | Dépendance | Scope | Case cochée |
    | ---------- | ----- | ----------- |
    | `spring-boot-starter-data-jpa` | aucun | Spring Data JPA |
    | `spring-boot-starter-flyway` | aucun | Flyway Migration |
    | `flyway-mysql` | aucun | Flyway Migration (avec MariaDB) |
    | `spring-boot-docker-compose` | runtime | Docker Compose Support |
    | `mariadb-java-client` | runtime | MariaDB Driver |
    | `spring-boot-starter-data-jpa-test` | test | Spring Data JPA |
    | `spring-boot-starter-flyway-test` | test | Flyway Migration |

4. Colonnes qui acceptent `NULL` : `animal.color` et `person.age`.

    Tables sans entité : `person_animals` et `person_role` (tables de jointure).

5. **Prédiction** : oui, `validate` ne vérifie que les tables des entités, et il n'y en a aucune.

    ```
    2026-12-14T03:56:03.509+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Network bestioles_v2_default  Creating
    2026-12-14T03:56:03.539+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Network bestioles_v2_default  Created
    2026-12-14T03:56:03.540+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Container bestioles_v2-mariadb-1  Creating
    2026-12-14T03:56:03.594+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Container bestioles_v2-mariadb-1  Created
    2026-12-14T03:56:03.608+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Container bestioles_v2-mariadb-1  Starting
    2026-12-14T03:56:03.729+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Container bestioles_v2-mariadb-1  Started
    2026-12-14T03:56:03.730+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Container bestioles_v2-mariadb-1  Waiting
    2026-12-14T03:56:04.232+01:00  INFO 44675 --- [bestioles] [utReader-stderr] o.s.boot.docker.compose.core.DockerCli   :  Container bestioles_v2-mariadb-1  Healthy
    2026-12-14T03:56:11.542+01:00  INFO 44675 --- [bestioles] [  restartedMain] org.flywaydb.core.FlywayExecutor         : Database: jdbc:mariadb://127.0.0.1:32768/bestioles?user=bestioles&password=******** (MariaDB 12.3)
    2026-12-14T03:56:11.575+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.c.i.s.JdbcTableSchemaHistory         : Schema history table `bestioles`.`flyway_schema_history` does not exist yet
    2026-12-14T03:56:11.577+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbValidate     : Successfully validated 2 migrations (execution time 00:00.008s)
    2026-12-14T03:56:11.586+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.c.i.s.JdbcTableSchemaHistory         : Creating Schema History table `bestioles`.`flyway_schema_history` ...
    2026-12-14T03:56:11.634+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Current version of schema `bestioles`: << Empty Schema >>
    2026-12-14T03:56:11.662+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Migrating schema `bestioles` to version "1 - schema"
    2026-12-14T03:56:11.746+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Migrating schema `bestioles` to version "2 - donnees"
    2026-12-14T03:56:11.762+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Successfully applied 2 migrations to schema `bestioles`, now at version v2 (execution time 00:00.066s)
    2026-12-14T03:56:13.066+01:00  INFO 44675 --- [bestioles] [  restartedMain] o.sebsy.bestioles.BestiolesApplication   : Started BestiolesApplication in 10.491 seconds (process running for 10.731)
    ```
   
**Des entités qui épousent les tables**


7. Premier `./mvnw verify` : échec.

    ```
    [ERROR] Tests run: 2, Failures: 0, Errors: 1, Skipped: 0
    [ERROR] BUILD FAILURE
    ```

    Cause : Docker Compose ne se lance pas pendant les tests (`spring.docker.compose.skip.in-tests` vaut `true` par défaut), donc pas de base. Corrigé avec `@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")`.

    ```
    [INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
    [INFO] BUILD SUCCESS
    ```

8. **Prédiction** : l'application ne démarre pas, la colonne `couleur` n'existe pas en base car elle s'appelle color.

    ```
    Caused by: org.hibernate.tool.schema.spi.SchemaManagementException: Schema validation: missing column [couleur] in table [animal]
    ```

### Approfondissement

9. Premier lancement : port `32775` (`docker compose port mariadb 3306` → `0.0.0.0:32775`).
    Second lancement : port `32776` (`0.0.0.0:32776`).

    Le port change à chaque démarrage : il ne faut pas l'écrire dans `application.yaml`, Spring Boot le trouve tout seul avec Docker Compose.

10. ```
    version	description	checksum	installed_on	success
    1	schema	798508587	2026-12-14 02:56:11	1
    2	donnees	1985602614	2026-12-14 02:56:11	1
    ```

    Premier démarrage à 03:56:11 sur ma machine, `installed_on` dit 02:56:11 : le conteneur est en UTC, ma machine en heure de Paris (UTC+1).

11. SQL émis par Hibernate :

    ```
    Hibernate: alter table if exists animal add column couleur varchar(50)
    ```

    ```
    Field	Type	Null	Key	Default	Extra
    id	int(11)	NO	PRI	NULL	auto_increment
    name	varchar(50)	NO		NULL	
    sex	varchar(1)	NO		NULL	
    color	varchar(50)	YES		NULL	
    species_id	int(11)	NO	MUL	NULL	
    couleur	varchar(50)	YES		NULL	
    id	name	color	couleur
    1	Rex	Fauve	NULL
    2	Mia	Noir	NULL
    3	Caramel	Roux	NULL
    ```

    En production, l'application lirait la nouvelle colonne `couleur`, vide : toutes les couleurs sembleraient perdues. La base garde l'ancienne colonne `color` avec les vraies données, que plus personne ne lit.

12. `age` passé en `String` dans `Person` :

    ```
    Schema validation: wrong column type encountered in column [age] in table [person]; found [int (Types#INTEGER)], but expecting [varchar(255) (Types#VARCHAR)]
    ```

    `validate` a comparé le type de la colonne en base (`int`) avec le type attendu par le champ Java (`varchar`).

___

## TP 05


| # | Méthode et arguments | Résultat affiché | SQL relevé dans le journal |
| - | -------------------- | ---------------- | -------------------------- |
| 1 | `findFirstByCommonName(Chat)` | `Optional[Species{id=1, commonName='Chat'}]` | `select s1_0.id,s1_0.common_name,s1_0.latin_name from species s1_0 where s1_0.common_name=? limit ?` |
| 2 | `findByLatinNameContainingIgnoreCase(LUPUS)` | `[Species{id=2, commonName='Chien'}]` | `select s1_0.id,s1_0.common_name,s1_0.latin_name from species s1_0 where upper(s1_0.latin_name) like upper(?) escape '\\'` |
| 3 | `findByLastnameOrFirstname(Martin, Karim)` | `[Person{id=2, firstname='Lea', lastname='Martin'}, Person{id=3, firstname='Karim', lastname='Benali'}]` | `select p1_0.id,p1_0.active,p1_0.age,p1_0.firstname,p1_0.lastname,p1_0.login,p1_0.mdp from person p1_0 where p1_0.lastname=? or p1_0.firstname=?` |
| 4 | `findByAgeGreaterThanEqual(30)` | `[Person{id=1, firstname='Henri', lastname='Lamarque'}, Person{id=3, firstname='Karim', lastname='Benali'}]` | `select p1_0.id,p1_0.active,p1_0.age,p1_0.firstname,p1_0.lastname,p1_0.login,p1_0.mdp from person p1_0 where p1_0.age>=?` |
| 5 | `findByActiveTrue()` | `[Person{id=1, firstname='Henri', lastname='Lamarque'}, Person{id=2, firstname='Lea', lastname='Martin'}, Person{id=3, firstname='Karim', lastname='Benali'}, Person{id=4, firstname='Sofia', lastname='Rossi'}]` | `select p1_0.id,p1_0.active,p1_0.age,p1_0.firstname,p1_0.lastname,p1_0.login,p1_0.mdp from person p1_0 where p1_0.active=true` |
| 6 | `findBySpecies(Chat)` | `[Animal{id=2, name='Mia'}, Animal{id=4, name='Nala'}, Animal{id=7, name='Tigrou'}]` | `select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 where a1_0.species_id=?` |
| 7 | `findBySpeciesCommonName(Lapin)` | `[Animal{id=3, name='Caramel'}, Animal{id=6, name='Pomme'}]` | `select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where s1_0.common_name=?` |
| 8 | `findByColorIn([Roux, Gris])` | `[Animal{id=3, name='Caramel'}, Animal{id=6, name='Pomme'}]` | `select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 where a1_0.color in (?,?)` |
| 9 | `countBySex(F)` | `3` | `select count(a1_0.id) from animal a1_0 where a1_0.sex=?` |
| 10 | `toutesTrieesParNom()` | `[Species{id=1, commonName='Chat'}, Species{id=2, commonName='Chien'}, Species{id=3, commonName='Lapin'}]` | `select s1_0.id,s1_0.common_name,s1_0.latin_name from species s1_0 order by s1_0.common_name` |
| 11 | `nomCommunComme(C%)` | `[Species{id=1, commonName='Chat'}, Species{id=2, commonName='Chien'}]` | `select s1_0.id,s1_0.common_name,s1_0.latin_name from species s1_0 where s1_0.common_name like replace(?,'\\','\\\\')` |
| 12 | `ageEntre(25, 40)` | `[Person{id=4, firstname='Sofia', lastname='Rossi'}, Person{id=3, firstname='Karim', lastname='Benali'}]` | `select p1_0.id,p1_0.active,p1_0.age,p1_0.firstname,p1_0.lastname,p1_0.login,p1_0.mdp from person p1_0 where p1_0.age between ? and ? order by p1_0.age` |
| 13 | `nomCommencePar(Ca)` | `[Animal{id=3, name='Caramel'}]` | `select * from animal where name like concat(?, '%')` |
| 14 | `findBySexAndSpeciesCommonNameAndColorIsNotNull(M, Chien)` | `[Animal{id=1, name='Rex'}]` | `select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where a1_0.sex=? and s1_0.common_name=? and a1_0.color is not null` |
| 15 | `malesColoresDEspece(M, Chien)` | `[Animal{id=1, name='Rex'}]` | `select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where a1_0.sex=? and s1_0.common_name=? and a1_0.color is not null` |
| 16 | `proprietairesDe(Mia)` | `[Person{id=2, firstname='Lea', lastname='Martin'}, Person{id=3, firstname='Karim', lastname='Benali'}]` | `select p1_0.id,p1_0.active,p1_0.age,p1_0.firstname,p1_0.lastname,p1_0.login,p1_0.mdp from person p1_0 where exists(select 1 from person_animals a1_0 where p1_0.id=a1_0.person_id and a1_0.animals_id=?)` |
| 17 | `sansProprietaire()` | `[Animal{id=3, name='Caramel'}]` | `select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 where not exists(select p1_0.id from person p1_0 where exists(select 1 from person_animals a2_0 where p1_0.id=a2_0.person_id and a2_0.animals_id=a1_0.id))` |
| 18 | `aUnProprietaire(Caramel)` | `false` | `select count(p1_0.id)>0 from person p1_0 where exists(select 1 from person_animals a1_0 where p1_0.id=a1_0.person_id and a1_0.animals_id=?)` |
| 19 | `aUnProprietaire(Mia)` | `true` | `select count(p1_0.id)>0 from person p1_0 where exists(select 1 from person_animals a1_0 where p1_0.id=a1_0.person_id and a1_0.animals_id=?)` |

4. **Prédiction** : I n'y aura pas de jointure mais plutot une simple recherche par id

    ```
    Hibernate: select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 where a1_0.species_id=?
    ```

    C'était ça

    Les `%` ne sont pas dans le SQL : Spring Data les ajoute à la valeur liée au `?` (`%LUPUS%`) au moment de l'exécution.

7. **Prédiction** : avec `p.nom`, l'application ne démarre pas. Avec `nom` dans la requête native, elle démarre et l'erreur arrive à l'appel.

    JPQL (au démarrage) :

    ```
    Caused by: org.hibernate.query.sqm.PathElementException: Could not resolve attribute 'nom' of 'org.sebsy.bestioles.model.Person'
    ```

    Native (à l'exécution, l'application avait démarré) :

    ```
    Caused by: java.sql.SQLSyntaxErrorException: (conn=5) Unknown column 'nom' in 'WHERE'
    ```

    Hibernate vérifie le JPQL au démarrage car il connaît les entités. Le SQL natif est envoyé tel quel à MariaDB : seule la base connaît ses colonnes, donc la faute ne se voit qu'à l'exécution.

### Aprofondissement


9. **Prédiction** : il cherchera lastName

    ```
    Caused by: org.springframework.data.core.PropertyReferenceException: No property 'lastName' found for type 'Person'; Did you mean 'lastname'
    ```


10.

    ```
    select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where a1_0.sex=? and s1_0.common_name=? and a1_0.color is not null
    ```

    `@Query` (ligne 15) :

    ```
    select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where a1_0.sex=? and s1_0.common_name=? and a1_0.color is not null
    ```

    Le SQL est identique, seul le code Java diffère. Je garde la `@Query` : le nom de méthode dérivée est trop long à lire.

12. **Prédiction** : 1 animal sans propriétaire, Caramel.

    Résultat : `[Animal{id=3, name='Caramel'}]`, `aUnProprietaire(Caramel) = false`, `aUnProprietaire(Mia) = true`.

13. `member of` (étape 11) devient `where exists(select 1 from person_animals ... and a1_0.animals_id=?)`.

    Animaux sans propriétaire :

    ```
    select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 where not exists(select p1_0.id from person p1_0 where exists(select 1 from person_animals a2_0 where p1_0.id=a2_0.person_id and a2_0.animals_id=a1_0.id))
    ```

    2 sous-requêtes imbriquées : la première lit `person`, la seconde (dedans) lit `person_animals`. `person` apparaît car l'association est portée par `Person.animals` : la requête JPQL part de `Person`.

___

## TP 06 


| # | Appel | Requêtes prédites | Requêtes relevées | Résultat |
| - | ----- | ----------------- | ----------------- | -------- |
| 1 | `findByAgeLessThan(40, page 0, 2, tri prénom)` | 2 | 2 | `[Person{id=3, firstname='Karim', lastname='Benali'}, Person{id=2, firstname='Lea', lastname='Martin'}] pages=2 total=3` |
| 2 | `findByAgeLessThan(60, page 0, 10)` | 2 | 1 | `[Person{id=1, firstname='Henri', lastname='Lamarque'}, Person{id=2, firstname='Lea', lastname='Martin'}, Person{id=3, firstname='Karim', lastname='Benali'}, Person{id=4, firstname='Sofia', lastname='Rossi'}] pages=1 total=4` |
| 3 | `findAll(page 1, 2, tri nom)` | 2 | 2 | `[Animal{id=4, name='Nala'}, Animal{id=5, name='Oscar'}] pages=4 total=7` |
| 4 | `findBySpeciesCommonName(Chat, page 0, 2)` | 1 | 1 | `[Animal{id=2, name='Mia'}, Animal{id=4, name='Nala'}] hasNext=true` |

Étape 2 : une seule requête, pas de `count` : la page contient moins de 10 éléments, Spring en déduit le total sans compter.

3. **Prédiction** : Nala et Oscar (ordre : Caramel, Mia, Nala, Oscar…), avec un `limit ?,?` (décalage, taille).

5. Valeur liée au `limit` :
    - 1 : `2`
    - 2 : `10`
    - 4 : `3`

    Étape 4 : un `Slice` demande un élemen de plus que la taille de page (2 + 1 = 3) pour savoir s'il y a une page suivante.


### Approfondissement

7. Avec `NomComplet` (prénom, nom) :

    ```
    Hibernate: select p1_0.firstname,p1_0.lastname from person p1_0 where p1_0.active=true
    ```

    Seules les colonnes `firstname` et `lastname` sont lues.

    **Prédiction** avec `getComplet()` : toutes les colonnes, car l'expression `@Value` a besoin de l'entité entière.

    ```
    Hibernate: select p1_0.id,p1_0.active,p1_0.age,p1_0.firstname,p1_0.lastname,p1_0.login,p1_0.mdp from person p1_0 where p1_0.active=true
    ```

8. ```
    Hibernate: select s1_0.common_name,count(a1_0.id) from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id group by s1_0.common_name order by count(a1_0.id) desc
    ParEspece[espece=Chat, nombre=3]
    ParEspece[espece=Lapin, nombre=2]
    ParEspece[espece=Chien, nombre=2]
    ```

    `count(a)` est devenu `count(a1_0.id)` : compter des animaux revient à compter leurs identifiants.

9. Rien n'est sûr pour chien et lapin (2 chacun) : la BDD peut les renvoyer dans n'importe quel ordre. J'ajoute un deuxième tri, `order by count(a) desc, a.species.commonName` :

    ```
    ParEspece[espece=Chat, nombre=3]
    ParEspece[espece=Chien, nombre=2]
    ParEspece[espece=Lapin, nombre=2]
    ```

10. **Prédiction** : le SQL ne lie pas les colonnes de species, donc l'espèce n'est pas chargée : exception en lisant son nom.

    ```
    >>> étape 10 · findBySpeciesCommonName(Lapin)
    Hibernate: select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where s1_0.common_name=?
    org.hibernate.LazyInitializationException : Could not initialize proxy [org.sebsy.bestioles.model.Species#3] - no session
    ```

11. 1 requête :

    ```
    Hibernate: select a1_0.id,a1_0.color,a1_0.name,a1_0.sex,a1_0.species_id,s1_0.id,s1_0.common_name,s1_0.latin_name from animal a1_0 join species s1_0 on s1_0.id=a1_0.species_id where a1_0.sex=?
    Rex : Chien
    Caramel : Lapin
    Oscar : Chien
    Tigrou : Chat
    ```

    La différence : les colonnes de `species` (`s1_0.id, s1_0.common_name, s1_0.latin_name`) sont dans le `select`, donc l'espèce est chargée.

12. - Admin des personnes : `Page`, car il faut le total ("page 3 sur 12 "), que seule la `Page` donne avec son `count`.
    - Fil mobile : `Slice`, il suffit de savoir s'il y a une suite, 1 seule requête (un élément de plus) sans `count`.
    - Liste des espèces : `List`, il y en a peu et on les veut toutes.

___

## TP 07

1. ```
    animaux	personnes	adoptions
    7	4	7
    version	description	checksum	success
    1	schema	798508587	1
    2	donnees	1985602614	1
    ```

2. Lignes Flyway :

    ```
    2026-12-17T15:36:33.231+01:00  INFO 188317 --- [bestioles] [  restartedMain] org.flywaydb.core.FlywayExecutor         : Database: jdbc:mariadb://127.0.0.1:32781/bestioles?user=bestioles&password=******** (MariaDB 12.3)
    2026-12-17T15:36:33.265+01:00  INFO 188317 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbValidate     : Successfully validated 3 migrations (execution time 00:00.010s)
    2026-12-17T15:36:33.270+01:00  INFO 188317 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Current version of schema `bestioles`: 2
    2026-12-17T15:36:33.275+01:00  INFO 188317 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Migrating schema `bestioles` to version "3 - vaccination"
    2026-12-17T15:36:33.311+01:00  INFO 188317 --- [bestioles] [  restartedMain] o.f.core.internal.command.DbMigrate      : Successfully applied 1 migration to schema `bestioles`, now at version v3 (execution time 00:00.018s)
    ```

    ```
    animaux	personnes	adoptions
    7	4	7
    version	description	checksum	success
    1	schema	798508587	1
    2	donnees	1985602614	1
    3	vaccination	-178203648	1
    ```

    - Changement : une ligne `3 vaccination` en plus dans `flyway_schema_history`, aucune donnée perdue (7, 4, 7).

3. ```
    Validate failed: Migrations have failed validation
    Migration checksum mismatch for migration version 1
    -> Applied to database : 798508587
    -> Resolved locally    : 1812724636
    Either revert the changes to the migration, or run repair to update the schema history.
    ```

    - **Prédiction** : Flyway refuse de démarrer, le checksum de `V1` ne correspond plus à celui enregistré.

___

## TP 08

2. `curl localhost:8081/` :

    ```json
    {
      "_links" : {
        "roles" : {
          "href" : "http://localhost:8081/roles{?page,size,sort*}",
          "templated" : true
        },
        "animals" : {
          "href" : "http://localhost:8081/animals{?page,size,sort*}",
          "templated" : true
        },
        "species" : {
          "href" : "http://localhost:8081/species{?page,size,sort*}",
          "templated" : true
        },
        "persons" : {
          "href" : "http://localhost:8081/persons{?page,size,sort*}",
          "templated" : true
        },
        "profile" : {
          "href" : "http://localhost:8081/profile"
        }
      }
    }
    ```

    `curl localhost:8081/persons/3` :

    ```json
    {
      "_links" : {
        "self" : {
          "href" : "http://localhost:8081/persons/3"
        },
        "person" : {
          "href" : "http://localhost:8081/persons/3"
        },
        "animals" : {
          "href" : "http://localhost:8081/persons/3/animals"
        }
      },
      "firstname" : "Karim",
      "lastname" : "Benali",
      "age" : 35,
      "login" : "kbenali",
      "active" : true
    }
    ```

    - **Prédiction** : `/species`, `/animals`, `/persons`, `/roles` (un par repository).
    - Champs en trop : `login` et `active`. `mdp` ne sort pas, car `Person` n'a pas de getter pour ce champ.

5. - `/api/animaux` → `500`, `"message":"Ambiguous search mapping detected; Both ... findBySpeciesCommonName(java.lang.String,org.springframework.data.domain.Pageable) and ... findBySpeciesCommonName(java.lang.String) are mapped to /findBySpeciesCommonName"` : deux méthodes de même nom (TP 06), corrigé avec `@RestResource(path = "findBySpeciesCommonNameParTranche")` sur la version `Slice`.
    - `/api/animaux/search/compterParEspece` → `500`, `"message":"Couldn't find PersistentEntity for type class org.sebsy.bestioles.repository.ParEspece"` et `/api/persons/search/findByActiveTrue` → `500`, `"message":"Couldn't find PersistentEntity for type class jdk.proxy4.$Proxy191"` : Spring Data REST ne sait rendre que des entités, retirées de l'API avec `@RestResource(exported = false)`.
    - Aucune recherche ne modifie les données : rien retiré pour cette raison.

6. `@JsonIgnore` (`com.fasterxml.jackson.annotation`) sur `password`.

    ```json
    {
      "_links" : {
        "self" : {
          "href" : "http://localhost:8081/api/persons/3"
        },
        "person" : {
          "href" : "http://localhost:8081/api/persons/3"
        },
        "animals" : {
          "href" : "http://localhost:8081/api/persons/3/animals"
        }
      },
      "firstname" : "Karim",
      "lastname" : "Benali",
      "age" : 35,
      "login" : "kbenali",
      "active" : true
    }
    ```

    - Changement : les liens passent sous `/api`. Le mot de passe n'apparaissait déjà pas.

### Ce qui fuit encore

| Ce qui fuit ou manque | Requête | Statut et extrait |
| --------------------- | ------- | ----------------- |
| Le `login` est visible | `curl localhost:8081/api/persons/3` | `200` `"login" : "kbenali",` |
| L'écriture est ouverte à tous | `curl -X POST -H "Content-Type: application/json" -d '{"commonName":"Furet","latinName":"Mustela furo"}' localhost:8081/api/species` | `201` `"commonName" : "Furet",` |
| Un inconnu change le login et désactive un compte | `curl -X PATCH -H "Content-Type: application/json" -d '{"login":"pirate","active":false}' localhost:8081/api/persons/2` | `200` `"login" : "pirate",` `"active" : false` |
| Un inconnu supprime une personne | `curl -X DELETE localhost:8081/api/persons/4` | `200`, puis `GET /api/persons/4` → `404` |
| Une mauvaise saisie sort en 500 au lieu de 400 | `curl localhost:8081/api/persons/abc` | `500` `"message" : "Unexpected failure during request processing!"` |
| L'API décrit tous ses champs, `login` compris | `curl localhost:8081/api/profile/persons` | `200` `"name" : "firstname" "name" : "lastname" "name" : "age" "name" : "login" "name" : "active"` |

### Approfondissement

9. **Prédiction** : `size` plafonné à 50.

    ```json
      "page" : {
        "number" : 0,
        "size" : 50,
        "totalElements" : 4,
        "totalPages" : 1
      }
    ```

10. `@RepositoryRestResource(exported = false)` sur `RoleRepository` : `/api/roles` → `404`.

11. ```
    "findByAgeLessThan" : {
      "href" : "http://localhost:8081/api/persons/search/findByAgeLessThan{?age,page,size,sort*}",
    "majeurs" : {
      "href" : "http://localhost:8081/api/persons/search/majeurs{?age}",
    "proprietairesDe" : {
      "href" : "http://localhost:8081/api/persons/search/proprietairesDe{?animal}",
    "findByLastnameOrFirstname" : {
      "href" : "http://localhost:8081/api/persons/search/findByLastnameOrFirstname{?lastname,firstname}",
    "ageEntre" : {
      "href" : "http://localhost:8081/api/persons/search/ageEntre{?min,max}",
    ```

    `majeurs?age=25` : Henri, Karim, Sofia.

12. ```
    HTTP/1.1 405 
    Allow: HEAD,GET,OPTIONS,PUT,PATCH
    Content-Length: 0
    Date: Thu, 17 Dec 2026 14:55:02 GMT
    ```

    - `Allow` liste les méthodes encore permises sur une personne : `DELETE` n'y est plus.
    - **Prédiction** : `404` sur `/api/persons/99`. Obtenu : `DELETE` → `405`, `GET` → `404`.
    - Spring Data REST vérifie d'abord la méthode HTTP, avant de chercher la personne.

13. **Prédiction** : l'animal complet, la projection est ignorée tant qu'elle n'est pas déclarée.

    Avant (`?projection=resume` ignoré) :

    ```json
      "name" : "Rex",
      "sex" : "M",
      "color" : "Fauve",
      "id" : 1,
      "vaccine" : null
    ```

    Après `addProjection(AnimalResume.class)` :

    ```json
      "espece" : "Chien",
      "name" : "Rex"
    ```

14. Avant, chaque animal de `/api/animaux` a `name`, `sex`, `color`, `id`, `vaccine`. Après, seulement `espece` et `name`.

15. ```
    HTTP/1.1 201 
    Location: http://localhost:8081/api/animaux/8
    ```

    ```json
      "name" : "Biscotte",
      "sex" : "F",
      "color" : null,
      "id" : 8,
      "vaccine" : null
    ```

16. `PATCH` : `200`, `"name" : "Oscar"`, `"color" : "Noir et blanc"`.

    - **Prédiction** : le `PUT` met les autres champs à `null`, refus car `name` est obligatoire.
    - `PUT` : `409` `"message" : "Could not commit changes!"`.
    - Relu : Oscar a toujours `"color" : "Noir et blanc"`, le `PUT` refusé n'a rien changé.

17. Avant : Mia, Nala. `POST` `text/uri-list` → `204`. Après : Mia, Caramel, Nala.

18. ```
    HTTP/1.1 500 
    Content-Type: application/json
    Connection: close

    {
      "message" : "Unexpected failure during request processing!"
    }
    ```

    ```
    2026-12-17T15:55:55.056+01:00  WARN 201629 --- [bestioles] [nio-8081-exec-3] .m.m.a.ExceptionHandlerExceptionResolver : Resolved [java.lang.IllegalArgumentException: Un animal a un nom]
    ```

    - `500` : rien n'associe `IllegalArgumentException` à un statut, Spring Data REST la traite comme une erreur interne.
    - **Prédiction** : `PATCH` accepté, car `@HandleBeforeCreate` ne concerne que la création.
    - Obtenu : `200`, et l'animal 1 a maintenant `"name" : ""`.
