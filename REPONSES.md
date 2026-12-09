## Réponses aux questions de cours

### 1. Modèle répondant toujours « ham »

Sur les 5 574 SMS du dataset SMS Spam Collection, 4 827 sont des messages normaux (`ham`) et 747 sont des messages indésirables (`spam`). Un modèle qui prédirait toujours `ham` aurait donc une exactitude d'environ :

`4827 / 5574 × 100 ≈ 86,6 %`

Cette exactitude élevée ne signifie pas que le modèle est performant, car il ne détecterait aucun SMS d'arnaque. Tous les 747 messages `spam` seraient des faux négatifs. L'exactitude seule est trompeuse lorsque les classes sont déséquilibrées : elle mesure seulement le pourcentage total de bonnes réponses. Dans SpamGuard, il faut surtout examiner la précision, le rappel et le F1-score de la classe `spam`.

Dans notre application, le modèle retenu est le Naive Bayes. Sur le jeu de test, il obtient une exactitude de 98,74 %, une précision spam de 99,27 %, un rappel spam de 91,28 % et un F1-score spam de 95,10 %.

### 2. Faux positif ou faux négatif ?

Un faux positif correspond à un message normal identifié par erreur comme une arnaque. Un faux négatif correspond à une véritable arnaque considérée comme fiable.

Dans le contexte de SpamGuard, le faux négatif est généralement le plus dangereux : l'utilisateur peut cliquer sur un lien frauduleux, rappeler un numéro payant, communiquer son code PIN ou transmettre des informations personnelles. Il est donc important de surveiller en priorité le rappel de la classe `spam`, car il mesure la proportion d'arnaques réellement détectées.

La précision reste également importante : si elle est trop faible, de nombreux messages légitimes sont bloqués ou signalés par erreur. Le F1-score est donc utile pour obtenir un équilibre entre précision et rappel.

### 3. Fermeture de l'application et historique

Lorsque l'application est fermée complètement puis rouvertes, l'historique disparaît. Dans l'implémentation actuelle, l'historique est conservé dans une liste `LiveData` de `AnalyseRepository`, qui est un singleton en mémoire. Ces données restent disponibles pendant l'exécution de l'application, notamment lorsqu'on navigue entre `MainActivity` et `HistoriqueActivity`, mais elles sont supprimées lorsque le processus Android se termine.

Pour conserver l'historique après la fermeture de l'application, il faudrait utiliser une persistance locale. Comme dans le TP « Carnet de Personnes », les solutions possibles sont `SharedPreferences` pour une petite quantité de données simples, ou une base SQLite avec Room pour conserver plusieurs objets `Analyse`, leur texte, leur verdict, leur confiance et leur horodatage. Cette base serait alors chargée au démarrage de l'application.

## Test d'un SMS d'arnaque en français

J'ai testé l'application avec un SMS d'arnaque en français : « Bonjour, votre colis est retenu. Payez les frais de livraison sur le lien suivant : http://... ». J'ai relevé le verdict, la confiance du modèle et son comportement après l'analyse.

Comme le modèle SpamGuard a été entraîné principalement sur les SMS du dataset SMS Spam Collection, écrit en anglais, ses prédictions sur les SMS français peuvent être moins fiables. Ce test permet donc de vérifier la limite du modèle : un SMS frauduleux en français peut être reconnu comme une arnaque, ou à l'inverse être considéré comme fiable. Le résultat obtenu ne doit pas être interprété comme une garantie absolue de sécurité.
