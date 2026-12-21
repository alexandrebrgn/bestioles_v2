# TP 09 — Une API CRUD

> Module *Spring Boot · atelier 24h* · Séance 3 · Durée estimée : **1h40** · Niveau : intermédiaire

## Objectifs d'apprentissage

À l'issue de ce TP, vous êtes capable de :

- exposer les cinq opérations sur les animaux, chacune avec son code de statut : `200`, `201`
  avec `Location`, `204`, `404` ;
- échanger des records avec le client, sans aucune entité dans une signature de contrôleur ;
- rejouer le `PUT` naïf du cours, mesurer ce qu'il écrit en base, puis le corriger de sorte que
  rien ne soit effacé par accident (approfondissement).

## Contexte

La liste « Ce qui fuit encore » de votre TP 08 est le cahier des charges de ce TP et du suivant : vous
écrivez maintenant l'API vous-même, avec des objets d'échange choisis. Le format des erreurs vient au
TP 10 ; ici, chaque opération rend le bon code.

## Prérequis

- Le projet du TP 08 : `./mvnw verify` passe.
- `curl` dans un terminal. Sous PowerShell, `curl.exe`, et les corps JSON dans un fichier envoyé
  par `-d @fichier.json` (ou Git Bash).
- Le rappel HTTP de la séance 3, et le cours de la partie « Une API REST » : verbes et
  codes, `@RestController`, `ResponseEntity`, DTO en records, service transactionnel.

## Instructions

Faites le socle d'abord. L'approfondissement est pour qui a fini ; ses étapes suivent celles du
socle.

Vous ouvrez dans `NOTES.md` une section `## TP 09`. **Prédiction écrite avant d'exécuter**, sortie
**copiée telle quelle**. Ce TP contient des pièges : c'est en exécutant que vous les verrez.
Committez à la fin du socle, puis à la fin de l'approfondissement.

Le socle demande quatre notes. Dans chacune, vous écrivez trois lignes au plus : la prédiction, ce
que la consigne demande de noter, et l'écart en une phrase si la prédiction était fausse ; ce
que vous collez ne compte pas. Un tableau compte pour une note. Des puces suffisent : la
rédaction n'est pas jugée.

Partez d'une base neuve, puis lancez l'application sur 8081 :

```bash
docker compose down -v
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

### Socle

**Le service**

1. Dans `org.sebsy.bestioles.service`, écrivez :
    - le record `AnimalDto(Integer id, String name, Sex sex, String color, String espece)` et son
      `of(Animal)`, qui prend le nom commun de l'espèce ;
    - le record `EspeceDto(Integer id, String commonName, String latinName)` et son `of(Species)` ;
    - le record `AnimalForm(name, sex, color, especeId)` du cours, avec ses contraintes : il n'a
      pas d'`id` ;
    - l'exception `AnimalNotFoundException(Integer id)`, de message « Aucun animal d'identifiant
      *id* », annotée pour l'instant `@ResponseStatus(HttpStatus.NOT_FOUND)` ;
    - `AnimalService`, en lecture seule par défaut : `lister(Pageable)`, `trouver(id)`,
      `List<EspeceDto> especes()` (triée par nom commun), `creer(form)`, `modifier(id, form)`,
      `supprimer(id)`. Les trois dernières écrivent.
2. `modifier` ne fait **pas** de `save` : il charge l'animal, lui applique le formulaire par une
   méthode `modifier(name, sex, color, species)` que vous ajoutez à l'entité, et l'espèce est
   obtenue par `getReferenceById`.

**Le contrôleur, et le sort de Data REST**

3. Dans `org.sebsy.bestioles.web`, écrivez `AnimalController` sous `/api/animaux` : `GET` la
   liste (tous les animaux, triés par nom), `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`. Le
   `POST` répond `201` avec l'en-tête `Location` de l'animal créé ; le `DELETE` répond `204` sans
   corps. Le `POST` et le `PUT` valident le formulaire reçu (`@Valid`). Ajoutez
   `EspeceController` : `GET /api/especes` rend `especes()`. Aucune entité dans les signatures.
4. Spring Data REST exporte toujours `/api/animaux`. **Prédiction**, avant de lancer : l'application
   démarre-t-elle ? Qui répond, et quoi, à chacune de ces requêtes ?

   ```bash
   curl localhost:8081/api/animaux/1
   curl "localhost:8081/api/animaux?page=0&size=2"
   curl localhost:8081/api/animaux/search
   curl localhost:8081/api
   curl -i -X PATCH localhost:8081/api/persons/3 -H 'Content-Type: application/json' -d '{"login":"pirate"}'
   ```

   Lancez, collez le statut et le début de chaque réponse. Notez laquelle de ces requêtes a
   modifié une donnée, et qui lui a répondu.
5. Relancez avec `--spring.data.rest.detection-strategy=annotated` en plus du port. Collez ce que
   répondent `/api`, `/api/persons/2` et `/api/profile`. Notez lequel de vos repositories reste
   exporté.
6. Retirez Spring Data REST du projet : ses deux dépendances, puis tout ce qui ne compile plus
   (un `./mvnw clean compile` le liste). La règle « un animal a un nom » (votre `AnimalEvents`, si
   vous l'avez écrit au TP 08) ne doit pas disparaître : notez la classe et l'annotation qui la
   portent désormais. Relancez, et collez ce que répondent `/api` et `/api/profile` : comparez à
   l'étape 5.

<details>
<summary>Ce qui ne compile plus</summary>

Les annotations `@RepositoryRestResource` et `@RestResource` posées sur les repositories au TP 08,
et tout le package `rest`. Les méthodes des repositories, elles, restent : elles servent encore en
Java. Pensez aussi au bloc `spring.data.rest` de `application.yaml`.

</details>

**Les codes**

7. Le `PATCH` de l'étape 4 a changé Karim : arrêtez l'application, repartez d'une base neuve
   (`docker compose down -v`) et relancez. **Prédiction** : copiez ce tableau dans `NOTES.md` et
   remplissez la colonne « prévu », puis exécutez les requêtes et remplissez « obtenu ».

   ```markdown
   | Requête                        | Prévu | Obtenu | Après correction |
   | ------------------------------ | ----- | ------ | ---------------- |
   | GET /api/animaux/1             |       |        |                  |
   | POST /api/animaux (Filou)      |       |        |                  |
   | DELETE /api/animaux/<Filou>    |       |        |                  |
   | GET /api/animaux/99            |       |        |                  |
   | DELETE /api/animaux/99         |       |        |                  |
   | DELETE /api/animaux/1          |       |        |                  |
   ```

   ```bash
   curl -i localhost:8081/api/animaux/1
   curl -i -X POST localhost:8081/api/animaux -H 'Content-Type: application/json' \
     -d '{"name":"Filou","sex":"M","color":"Gris","especeId":2}'
   curl -i -X DELETE localhost:8081/api/animaux/<id de Filou>
   curl -i localhost:8081/api/animaux/99
   curl -i -X DELETE localhost:8081/api/animaux/99
   curl -i -X DELETE localhost:8081/api/animaux/1
   ```

   Pour le `POST`, collez aussi l'en-tête `Location` et le corps. Toute réponse qui contredit le
   tableau du cours se corrige : rejouez-la et remplissez « après correction ». Sauf une, qui
   attend le TP 10 : pour elle, collez la ligne du journal qui en donne la cause.

### Approfondissement

**Le PUT naïf, rejoué**

8. Écrivez `NaifController` sous `/api/naif/personnes`, exactement comme les deux questions du
   cours : `GET /{id}` rend l'entité `Person` trouvée par le repository, `PUT /{id}` fait
   `persons.save(person)` sur le corps reçu.
9. **Prédiction**, puis collez le statut et le champ `message` de :

   ```bash
   curl -i localhost:8081/api/naif/personnes/2
   ```
10. **Prédiction** : quelles colonnes l'`UPDATE` va-t-il écrire ? Puis collez le statut, le
    `message` et la ligne `update person …` du journal pour :

    ```bash
    curl -i -X PUT localhost:8081/api/naif/personnes/2 -H 'Content-Type: application/json' \
      -d '{"id":2,"firstname":"Lea","lastname":"Martin","age":24}'
    ```

    Rejouez en ajoutant `"login":"lmartin"` au corps, et collez le nouveau `message`. Écrivez ce
    que `save` aurait fait du compte de Léa, de son état `active` et de ses adoptions si la base
    n'avait rien refusé. Appuyez-vous sur les requêtes SQL que Hibernate exécute **avant**
    l'`update`.
11. Corrigez : `PersonDto` (identité et noms des animaux, ni `login` ni `mdp` ni `active`),
    `PersonForm` (prénom, nom, âge), `PersonService.modifier` sur le modèle d'`AnimalService`,
    `PersonController` sous `/api/personnes` avec `GET /{id}` et `PUT /{id}`, au pluriel français
    comme `/api/animaux` : l'URL est désormais choisie par le contrôleur, plus dérivée de l'entité.
    Rejouez le `PUT` du cours sur `/api/personnes/2` avec `"age":25`, collez la réponse et la ligne
    `update person …` du journal, puis prouvez par la base que le login, le mot de passe et les
    adoptions de Léa sont intacts :

    ```bash
    docker compose exec -T mariadb mariadb -ubestioles -pbestioles bestioles \
      -e "select id, login, mdp, active, age from person where id = 2; select * from person_animals where person_id = 2"
    ```

    Comparez la ligne `update` à celle de l'étape 10 : notez ce qui diffère, la requête ou ses
    valeurs.
12. Supprimez `NaifController`. Lancez `./mvnw verify`, arrêtez l'application et committez.

## Livrables

Le dépôt Git du projet `bestioles/`, qui contient en plus du TP 08 :

- socle : Spring Data REST retiré (dépendances, annotations, package `rest`, réglages) ;
  `service/AnimalDto`, `EspeceDto`, `AnimalForm`, `AnimalService`, `AnimalNotFoundException` ;
  `Animal.modifier(…)` ; `web/AnimalController.java`, `web/EspeceController.java` ; dans `NOTES.md`, section `## TP 09`, la
  prédiction et les cinq réponses de l'étape 4 avec la requête qui a écrit ; les trois réponses de
  l'étape 5 et le repository exporté ; la place de la règle et les deux réponses de l'étape 6 ; le
  tableau de l'étape 7 et la ligne du journal ;
- approfondissement : `service/PersonDto`, `PersonForm`, `PersonService`,
  `PersonNotFoundException` ; `Person.modifier(…)` ; `web/PersonController.java`, plus de
  `NaifController` ; dans `NOTES.md`, les réponses et l'analyse des étapes 9 et 10, la réponse, les
  lignes SQL et la comparaison de l'étape 11.

**Terminé quand :** `/api/animaux/1` rend un `AnimalDto` en `200` ; un `POST` valide rend `201`
avec `Location` ; un `DELETE` d'un animal sans propriétaire rend `204` ; `GET` et `DELETE` sur
l'animal 99 rendent `404` ; `/api/especes` rend les trois espèces ; `/api` et `/api/profile`
rendent `404` ; aucun contrôleur ne prend ni
ne rend une entité ; `./mvnw verify` se termine sur `BUILD SUCCESS`.

## Pour aller plus loin

- Annotez `Person` avec `@DynamicUpdate` (Hibernate), rejouez le `PUT` de l'étape 11 et comparez
  la ligne `update`. Dites ce que vous y gagnez et ce que vous y perdez.