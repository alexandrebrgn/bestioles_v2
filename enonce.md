# TP 01 — Démarrer Bestioles

> Module *Spring Boot · atelier 24h* · Séance 1 · Durée estimée : **1h** · Niveau : intermédiaire

## Objectifs d'apprentissage

À l'issue de ce TP, vous êtes capable de :

- générer sur start.spring.io un projet Spring Boot 4.1.2, Java 25, avec Spring Web, Actuator et
  DevTools, et dire d'où viennent les versions de ses dépendances ;
- exposer `GET /hello?name=…` dans un contrôleur rangé dans son propre package, sous le package
  racine ;
- lire le rapport `--debug` pour expliquer pourquoi une autoconfiguration a été appliquée ou
  écartée (approfondissement) ;
- construire le jar exécutable avec le wrapper Maven et le lancer avec `java -jar`
  (approfondissement).

## Contexte

Bestioles est le registre d'un refuge animalier : espèces, animaux, adoptants. Le même projet vous
suit jusqu'au dernier TP du module. Ce premier TP le fait naître et démarrer, sans base de données :
MariaDB arrive à la séance 2.

## Prérequis

- Un JDK 25 : `java -version` doit afficher `25`. Maven n'est pas à installer, le projet généré
  apporte son wrapper (`mvnw`, et `mvnw.cmd` sous Windows).
- `curl` dans un terminal. Sous PowerShell, tapez `curl.exe` : `curl` y désigne une autre commande.
- Git, et un IDE Java (IntelliJ IDEA, ou VS Code avec ses extensions Java).
- Le port 8080. S'il est déjà pris sur votre poste, ajoutez `--server.port=8081` au lancement :
  les commandes de cet énoncé utilisent 8081, remplacez par 8080 si le vôtre est libre.

## Instructions

Faites le socle d'abord. L'approfondissement est pour qui a fini ; une étape garde son numéro
d'une section à l'autre.

Vous tenez un fichier `NOTES.md` à la racine du projet. Plusieurs étapes vous demandent d'y écrire
une **prédiction avant d'exécuter**, puis ce que vous avez obtenu, **copié tel quel** depuis le
terminal. Une prédiction fausse n'est pas un problème ; une prédiction absente, ou une sortie
retapée de mémoire, si. Ce TP contient des pièges : c'est en exécutant que vous les verrez.

Les commandes sont écrites pour un terminal Linux, macOS ou Git Bash. Sous PowerShell ou l'invite
de commandes, remplacez `./mvnw` par `.\mvnw.cmd`.

### Socle

**Générer le projet**

1. Sur `https://start.spring.io`, réglez :

   | Champ | Valeur |
      | ----- | ------ |
   | Project | Maven |
   | Language | Java |
   | Spring Boot | 4.1.2 |
   | Group | `org.sebsy` |
   | Artifact | `bestioles` |
   | Package name | `org.sebsy.bestioles` |
   | Packaging | Jar |
   | Configuration | YAML |
   | Java | 25 |

   Ajoutez *Spring Web*, *Spring Boot Actuator* et *Spring Boot DevTools*. Téléchargez,
   décompressez, ouvrez le dossier `bestioles/` dans votre IDE.
2. Dans `pom.xml`, notez dans `NOTES.md` **chaque** dépendance déclarée (son `artifactId`, et son
   `scope` s'il y en a un), puis combien portent une balise `<version>`. D'où viennent les versions
   des autres ? Une phrase.
3. Premier commit, du projet tel que généré :

   ```bash
   git init -b main
   git add .
   git commit -m "Projet généré sur start.spring.io"
   ```

4. **Prédiction** : le projet généré contient déjà un test. Que vérifie-t-il ? Notez-le, puis
   lancez :

   ```bash
   ./mvnw verify
   ```

   Le premier lancement télécharge Maven et les dépendances : quelques minutes. Collez la ligne
   `Tests run:` du résumé et la ligne `BUILD …`.

**Lancer, puis appeler**

5. Lancez l'application :

   ```bash
   ./mvnw spring-boot:run
   ```

   S'il échoue, collez le bloc `APPLICATION FAILED TO START` complet, puis relancez sur un autre
   port :

   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
   ```

   Collez la ligne `Started BestiolesApplication in …` du démarrage réussi.
6. Dans un second terminal, appelez la sonde de santé et collez la réponse :

   ```bash
   curl localhost:8081/actuator/health
   ```

**Le premier endpoint**

7. Créez `HelloController` dans le package `org.sebsy.bestioles.web`. Il répond à `GET /hello` par
   le texte `Bonjour, <nom> !`, où `<nom>` vient du paramètre de requête `name`, facultatif, qui
   vaut `monde` quand il est absent. La classe n'a pas besoin d'être `public`.
8. Redémarrez. Pour chacun des trois appels, écrivez d'abord la réponse attendue, puis exécutez et
   collez la réponse obtenue :

   ```bash
   curl "localhost:8081/hello?name=Lea"
   curl localhost:8081/hello
   curl "localhost:8081/hello?name="
   ```

9. Application lancée, remplacez `Bonjour` par `Salut`, puis recompilez sans l'arrêter :
   *Build > Build Project* dans IntelliJ, ou `./mvnw compile` dans un autre terminal. Rappelez
   `/hello`. Collez la nouvelle ligne `Started BestiolesApplication in … (process running for …)`
   du premier terminal, et expliquez pourquoi les deux durées diffèrent autant. Remettez
   `Bonjour`.

<details>
<summary>Rien ne se passe après la recompilation</summary>

DevTools surveille le dossier `target/classes`. Un IDE qui compile ailleurs, ou qui ne compile qu'à
la demande, ne déclenche rien. Vérifiez que votre IDE construit le projet avec Maven, ou utilisez
`./mvnw compile`.

</details>

10. **Prédiction** : laissez `HelloController` où il est, et déplacez cette fois
    `BestiolesApplication` dans un package `org.sebsy.bestioles.app`. Écrivez ce que va répondre
    `curl -i localhost:8081/hello` (code HTTP compris), redémarrez, appelez, collez la ligne de
    statut et le corps. Expliquez l'écart en une phrase, puis remettez la classe à sa place et
    vérifiez que `./mvnw verify` repasse.

Vous vous arrêtez ici ? Passez à l'étape 15 pour commiter.

### Approfondissement

**Lire le rapport `--debug`**

11. Arrêtez l'application. Construisez le jar, puis lancez-le avec `--debug` en envoyant la sortie
    dans un fichier, et ouvrez ce fichier dans l'IDE :

    ```bash
    ./mvnw package
    java -jar target/bestioles-0.0.1-SNAPSHOT.jar --debug --server.port=8081 > debug.txt
    ```

    Rien ne s'affiche : la sortie part dans le fichier. Attendez que `/hello` réponde dans un autre
    terminal, puis arrêtez l'application (`Ctrl+C`). Ajoutez `debug.txt` au
    `.gitignore`. Dans `NOTES.md` :

    1. Collez le bloc complet qui explique pourquoi `DispatcherServletAutoConfiguration` a été
       appliquée.
    2. Retrouvez `JacksonAutoConfiguration`. Recopiez le nom complet de la classe dont la présence
       a déclenché cette configuration.
    3. **Prédiction**, avant de chercher : dans quelle section du rapport se trouve
       `DataSourceAutoConfiguration`, et pour quelle raison ? Cherchez-la, notez ce que vous
       trouvez et corrigez votre explication si besoin.

**Un jar qui contient son serveur**

12. **Prédiction** : `spring-boot-devtools` est-il embarqué dans le jar ? Notez votre réponse.
    Puis relevez dans `NOTES.md` la taille du jar et le nombre de jars rangés sous
    `BOOT-INF/lib/` :

    ```bash
    jar tf target/bestioles-0.0.1-SNAPSHOT.jar | grep "BOOT-INF/lib/.*jar"
    ```

    Sous PowerShell : `jar tf target\bestioles-0.0.1-SNAPSHOT.jar | Select-String "BOOT-INF/lib/.*jar"`.
    Vérifiez votre prédiction sur DevTools dans cette liste.
13. Extrayez le manifeste et recopiez ses lignes `Main-Class` et `Start-Class`. Expliquez dans
    `NOTES.md` ce que fait chacune des deux classes au lancement.

    ```bash
    jar xf target/bestioles-0.0.1-SNAPSHOT.jar META-INF/MANIFEST.MF
    ```

    Supprimez ensuite le dossier `META-INF/` que la commande a créé à la racine du projet.
14. Lancez le jar, sans `--debug`, et appelez `/hello?name=` suivi de votre prénom :

    ```bash
    java -jar target/bestioles-0.0.1-SNAPSHOT.jar --server.port=8081
    ```

    Collez la ligne `Started …` et la réponse. Comparez le nom du thread qui démarre l'application
    (la colonne entre crochets, juste avant le nom du logger) avec celui de l'étape 5, et dites ce
    que cette différence révèle sur DevTools.
15. Commitez le contrôleur, le `.gitignore` et `NOTES.md`.

L'approfondissement est fini quand le jar lancé par `java -jar` répond à `/hello?name=…`, et que
`debug.txt` n'est pas suivi par Git.

## Livrables

Le dépôt Git du projet `bestioles/`, qui contient :

- `src/main/java/org/sebsy/bestioles/web/HelloController.java` ;
- `NOTES.md` :
    - socle : les dépendances du pom et la réponse sur leurs versions (étape 2), la prédiction et le
      résumé des tests (étape 4), le démarrage et la réponse de santé (étapes 5 et 6), les trois
      couples prédiction / réponse (étape 8), la ligne de redémarrage et son explication (étape 9),
      la prédiction et la réponse avec la classe principale déplacée (étape 10) ;
    - approfondissement : les trois relevés du rapport (étape 11), les relevés du jar et du manifeste
      (étapes 12 et 13), la comparaison des threads (étape 14).

**Terminé quand :** `./mvnw verify` se termine sur `BUILD SUCCESS` ; l'application lancée par
`./mvnw spring-boot:run` répond à `/hello?name=…` et `/actuator/health` répond `"status":"UP"` ;
`git log --oneline` affiche au moins deux commits et `git status` un arbre propre, sans `target/`
suivi.

## Pour aller plus loin

- Sur une branche à part, retirez `spring-boot-starter-webmvc` du pom. **Prédiction** sur
  `./mvnw package`, puis exécution. Supprimez ensuite ce qui empêche la construction, puis
  reproduisez la page du cours « J'enlève le starter webmvc du pom » : relancez le jar avec
  `--server.port=8081` et relevez son code de sortie (`echo $?`, ou `$LASTEXITCODE` sous
  PowerShell). Expliquez ce qui retenait le processus jusque-là, et pourquoi l'argument
  `--server.port` ne provoque aucune erreur. Revenez sur `main` sans fusionner.
- Lancez deux instances du même jar, sur deux ports différents, et appelez chacune.