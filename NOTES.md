## TP 1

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