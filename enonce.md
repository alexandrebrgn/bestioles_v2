# TP 02 — Injection & conflits

> Module *Spring Boot · atelier 24h* · Séance 1 · Durée estimée : **1h** · Niveau : intermédiaire

## Objectifs d'apprentissage

À l'issue de ce TP, vous êtes capable de :

- injecter les dépendances d'un service par son constructeur, en champs `final`, sans `@Autowired` ;
- déclarer par `@Bean` un bean d'une classe qui n'est pas à vous, ici une `Clock` ;
- provoquer un conflit entre deux implémentations d'une même interface, lire l'erreur, puis le
  lever.

En approfondissement : tester un service sans démarrer Spring, lever le conflit de deux autres
façons, puis provoquer une dépendance circulaire et la supprimer en changeant la conception.

## Contexte

Le refuge prévient les adoptants par e-mail et rappelle les vaccins par SMS. Aucun serveur de
messagerie ici : un `Notifier` écrit une ligne de journal. Vous partez de votre projet `bestioles`
à la fin du TP 01 ; les classes créées ici resservent au TP 03, puis à la séance 2.

## Prérequis

- Le projet du TP 01 : `./mvnw verify` passe, `/hello` et `/actuator/health` répondent.
- Le cours de la partie 3 : beans, stéréotypes, `@Bean`, injection par constructeur, conflits.
- Le port : comme au TP 01, les commandes utilisent 8081. Sous `spring-boot:run`, il se passe par
  `-Dspring-boot.run.arguments=--server.port=8081`.

## Instructions

Faites le socle d'abord. L'approfondissement est pour qui a fini ; une étape garde son numéro
d'une section à l'autre.

Vous continuez le `NOTES.md` du TP 01, sous un titre `## TP 02`. Même règle : **prédiction écrite
avant d'exécuter**, sortie **copiée telle quelle**. Ce TP contient des pièges : c'est en exécutant
que vous les verrez. Committez à la fin du socle, puis à la fin de l'approfondissement.

### Socle

**Un service injecté par son constructeur**

1. Dans un package `org.sebsy.bestioles.notif`, créez l'interface `Notifier` et son unique méthode
   `void send(String to, String message)`. À côté, `EmailNotifier` est un bean qui l'implémente :
   il journalise `[e-mail] <destinataire> <- <message>` avec un `org.slf4j.Logger`.
2. Dans `org.sebsy.bestioles.service`, créez `AdoptionService`. Il reçoit un `Notifier` et une
   `java.time.Clock` par son unique constructeur, rangés dans des champs `final`. Sa méthode `LocalDate adopter(String animal, String email)` envoie à `email` le message
   `Adoption de <animal> confirmée le <jj/mm/aaaa>` et renvoie la date. La date du jour se calcule
   avec `LocalDate.now(clock)`, jamais `LocalDate.now()`.
3. **Prédiction** : vous n'avez encore déclaré aucune `Clock`. Que se passe-t-il au démarrage ?
   Écrivez-le, lancez `./mvnw spring-boot:run`, puis collez le bloc `APPLICATION FAILED TO START`
   complet. Relevez le numéro du paramètre cité et dites à quoi il correspond dans votre
   constructeur.
4. Dans `org.sebsy.bestioles.config`, une classe `HorlogeConfig` déclare un bean `Clock` réglé sur
   le fuseau `Europe/Paris`. Relancez : l'application démarre.
6. Exposez l'endpoint Actuator qui décrit le contexte, en ajoutant à `application.yaml` :

   ```yaml
   management:
     endpoints:
       web:
         exposure:
           include: health,beans
   ```

   Redémarrez et ouvrez `http://localhost:8081/actuator/beans` dans un navigateur (Firefox met le
   JSON en forme), ou passez la réponse de `curl` à `jq`. Collez les champs `dependencies` et `type`
   des beans `adoptionService` et `clock`. Expliquez la dépendance de `clock`.

**Deux `Notifier`, un seul constructeur**

7. Ajoutez `SmsNotifier`, second bean qui implémente `Notifier` et écrit
   `[SMS] <destinataire> <- <message>`. Vous reproduisez la page du cours « Deux `Notifier`, un
   seul constructeur » : démarrez, puis collez le bloc d'erreur complet, sections `Description` et
   `Action`. Expliquez en deux phrases pourquoi Spring ne choisit pas, et relevez ce que
   votre bloc ajoute à celui de la page.
10. Levez le conflit sans toucher à `AdoptionService` : l'e-mail devient le canal par défaut de
    tout service qui ne précise rien. Redémarrez, et collez la ligne `Started …`.
11. **Prédiction** : écrivez la liste des beans que `/actuator/beans` va afficher dans les
    `dependencies` d'`adoptionService`. Redémarrez, puis collez la liste réelle.
13. Lancez `./mvnw verify` (`BUILD SUCCESS`) et committez.

### Approfondissement

**Tester sans Spring**

5. Écrivez `src/test/java/org/sebsy/bestioles/service/AdoptionServiceTest.java`, un test JUnit
   **sans Spring** : il construit le service avec `new`, lui passe un `Notifier` qui enregistre les
   messages reçus dans une liste, et une horloge figée par
   `Clock.fixed(Instant.parse("2026-12-31T23:30:00Z"), ZoneId.of("Europe/Paris"))`. **Prédiction**
   d'abord : quelle date figure dans le message ? Le test vérifie ensuite la date renvoyée et le
   message exact. Lancez `./mvnw test` et collez la ligne `Tests run:` du résumé : deux tests.

<details>
<summary>Un Notifier qui enregistre, sans écrire de classe</summary>

`Notifier` n'a qu'une méthode abstraite : une lambda suffit pour l'implémenter. Elle peut ajouter
`to` et `message` à une `List<String>` déclarée dans le test.

</details>

**Le conflit, de plus près**

8. Rétablissez provisoirement le conflit de l'étape 7, en annulant ce qui le lève à l'étape 10. **Prédiction** : `./mvnw package` produit-il encore un jar ? Lancez-le, puis
   collez la ligne qui nomme ce qui a échoué. Expliquez pourquoi un projet qui compile ne se
   package plus. Remettez ensuite votre solution.
9. Le message d'erreur évoque une piste de compilation. Vérifiez-la sur votre propre classe compilée
   avant de la suivre :

   ```bash
   javap -v -cp target/classes org.sebsy.bestioles.service.AdoptionService
   ```

   Cherchez la section `MethodParameters` dans la sortie, et concluez dans `NOTES.md` : cette piste
   explique-t-elle votre erreur ?

**Les autres façons de lever le conflit**

12. Deux nouveaux services lèvent le conflit chacun à sa façon, avec les mécanismes vus en cours.
    Aucun ne dépend d'une classe concrète : tous reçoivent des `Notifier`.

    | Service | Méthode | Canal attendu |
        | ------- | ------- | ------------- |
    | `RappelService` | `rappelerVaccin(String telephone, String animal)` | le SMS, quel que soit le canal par défaut |
    | `AlerteService` | `alerter(String destinataire, String message)` | tous les canaux à la fois |

    `rappelerVaccin` envoie `Rappel : vaccin de <animal> à prévoir`. `alerter` envoie le message tel
    quel sur chaque canal. **Prédiction** : écrivez les `dependencies` que `/actuator/beans` va
    afficher pour chacun des deux, redémarrez, puis collez les deux listes réelles.

**Une dépendance circulaire**

14. Dans un package `org.sebsy.bestioles.cycle`, créez deux beans qui se reçoivent l'un l'autre par
    leur constructeur :

    - `Chenil` : `List<String> pensionnaires()` renvoie une liste fixe de trois noms d'animaux ;
      `String admettre(String animal)` délègue à `Soigneur.soigner(animal)` ;
    - `Soigneur` : `String soigner(String animal)` renvoie `<animal> soigné` ;
      `List<String> tourneeDeSoins()` renvoie `<nom> soigné` pour chaque pensionnaire du
      `Chenil`.

    **Prédiction**, puis démarrage. Collez le bloc d'erreur complet.
15. **Prédiction** : le message cite une propriété en « dernier recours ». Écrivez ce que donnera
    un lancement qui l'active, puis vérifiez :

    ```bash
    ./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8081 --spring.main.allow-circular-references=true"
    ```

    Collez la section `Action` obtenue et expliquez-la avec ce que vous savez de l'ordre de création
    des beans.
16. Supprimez le cycle **par la conception** : ce dont les deux classes ont besoin en commun part
    dans un troisième bean du même package. Ni `@Lazy`, ni setter, ni propriété. Redémarrez, puis
    collez les `dependencies` de vos trois beans relevées sur `/actuator/beans`. Committez.
17. Le package `cycle` est un exercice, pas du code de Bestioles. Retirez-le dans un commit à part :

    ```bash
    git rm -r src/main/java/org/sebsy/bestioles/cycle
    git commit -m "Retrait de l'exercice du cycle"
    ```

**Le nom d'un bean, à la lettre**

18. **Prédiction** : dans `RappelService` (étape 12), écrivez le nom du bean choisi avec une majuscule
    initiale. Écrivez ce qui va se passer, démarrez, collez le bloc obtenu, puis remettez le nom
    exact.

L'approfondissement est fini quand `./mvnw verify` passe avec deux tests, que `/actuator/beans`
montre `smsNotifier` seul pour `rappelService` et les deux `Notifier` pour `alerteService`, et que
`git log --oneline` montre la résolution du cycle puis son retrait, dans deux commits distincts.

## Livrables

Le dépôt Git du projet `bestioles/`, qui contient en plus du TP 01 :

- socle : `notif/Notifier.java`, `notif/EmailNotifier.java`, `notif/SmsNotifier.java` ;
  `service/AdoptionService.java` ; `config/HorlogeConfig.java` ;
- approfondissement : `src/test/java/.../service/AdoptionServiceTest.java` ;
  `service/RappelService.java`, `service/AlerteService.java` ;
- `NOTES.md`, section `## TP 02`, chaque fois avec la prédiction au-dessus de la sortie :
    - socle : le bloc d'erreur sans `Clock` et le paramètre identifié (étape 3), le relevé de
      `/actuator/beans` (étape 6), le bloc du conflit et son explication (étape 7), la ligne
      `Started` (étape 10), la prédiction et la liste de l'étape 11 ;
    - approfondissement : la prédiction de date et le résumé des tests (étape 5), la conclusion sur
      la piste de compilation (étape 9), la ligne d'échec du package et son explication (étape 8),
      les deux listes de l'étape 12, les deux blocs du cycle, l'explication de l'étape 15, le relevé
      de l'étape 16 et le bloc de l'étape 18.

**Terminé quand :** `./mvnw verify` se termine sur `BUILD SUCCESS` ; l'application démarre avec
deux `Notifier` dans le contexte ; `/actuator/beans` montre `emailNotifier` et `clock` dans les
`dependencies` d'`adoptionService`.

## Pour aller plus loin

- Ajoutez à `AdoptionService` une méthode annotée `@PostConstruct` qui journalise le fuseau de
  l'horloge reçue. **Prédiction** : la ligne apparaît-elle avant ou après
  `Tomcat started on port …` ? Vérifiez, puis retirez la méthode.
- Un bean `@Scope("prototype")` injecté dans deux services singletons : **prédiction**, combien
  d'instances du prototype existent après le démarrage ? Vérifiez sur Bestioles, relevez sur
  `/actuator/beans` le `scope` de chacun, et comptez les appels à son constructeur.