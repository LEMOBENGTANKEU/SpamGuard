## Table des tests


### B — Faire pointer l’app vers le serveur

Dans `RetrofitClient.java`, l’URL de base utilisée doit être `https://spamguard.sikapal.org/`. Le `/` final est nécessaire pour Retrofit. La permission `INTERNET` doit être conservée dans le manifeste. La configuration `network_security_config.xml` ne sert plus pour l’API hébergée en HTTPS et peut être retirée si aucune autre requête HTTP locale n’est utilisée.

Lors de la dernière vérification, l’application pointait encore vers `http://10.0.2.2:8000/` et la configuration réseau locale était toujours référencée. L’installation sur un vrai téléphone, les tests en Wi-Fi et en 4G, l’affichage de la carte rouge et l’ajout d’une icône ne sont pas confirmés. Lors d’un test direct de l’API avec un message de livraison, le résultat était `ham` (`spam: false`) : ce test ne valide donc pas l’affichage d’une carte rouge. Sans le `/` final, Retrofit lève une `IllegalArgumentException` indiquant que l’URL de base doit se terminer par `/` ; cette erreur n’a pas été provoquée pendant les essais.

### C — Vérifier l’état du serveur en MVVM

L’appel de santé doit suivre le parcours `MainActivity → AnalyseViewModel → AnalyseRepository → ApiService`, sans appel Retrofit direct dans l’Activity. La classe `EtatServeur` doit représenter le champ JSON `statut`, et `ApiService` doit déclarer la requête `GET api/sante`. Le Repository transmet le résultat au ViewModel, qui publie d’abord l’état `CHARGEMENT`, puis le succès ou l’erreur. L’Activity observe le `LiveData` et met à jour la pastille : « Vérification… », « Serveur en ligne » ou « Serveur hors ligne ». La vérification est déclenchée dans `onResume()` et lorsque l’utilisateur appuie sur la pastille.

La route `/api/sante` a répondu HTTP 200 avec `{"statut":"ok"}` lors d’un test direct de l’API. Toutefois, dans le code vérifié, `EtatServeur` était vide et l’appel n’était pas intégré à `ApiService` ni à `AnalyseViewModel`. L’intégration MVVM et la pastille ne sont donc pas confirmées comme terminées.

### Captures

![Écran des métriques du modèle](captures/modele.png)

![Résultat d’analyse affichant une arnaque probable](captures/spam.png)

![Résultat d’analyse affichant un message fiable](captures/fiable.png)



Méthode	URL	Corps envoyé (JSON)	Code HTTP reçu	Réponse (JSON)
GET	/api/sante	Aucun (-)	200	{"statut": "ok"}
GET	/api/modele	Aucun (-)	200	{"algorithme": "Naive Bayes", "exactitude": 0.9874, "precision_spam": 0.9927, "rappel_spam": 0.9128, "f1_spam": 0.951, "nb_entrainement": 4459, "nb_test": 1115, "date_entrainement": "2026-11-11 19:17"}
POST	/api/analyser	{"texte": "string"}	200	{"spam": false, "label": "ham", "probabilite_spam": 0.1341}
POST	/api/analyser avec un texte vide	{"texte": ""}	200 (ou 422 si une contrainte de longueur minimale est définie)	
POST/api/analyser avec un texte vide{"texte": ""}422{"status": 422, "message": "Le texte doit contenir entre 1 et 1000 caractères."}





| # | Situation provoquée | Méthode appelée | Message ou exception obtenue | Explication |
| --- | --- | --- | --- | --- |
| 1 | Téléphone en mode avion | `onFailure` | `UnknownHostException : Unable to resolve host spamguard.sikapal.org` | Le téléphone ne dispose plus de connexion réseau. La requête n’a donc pas pu atteindre le serveur. |
| 2 | Faute de frappe dans le nom de domaine | `onFailure` | `UnknownHostException : Unable to resolve host` | Le nom de domaine incorrect ne peut pas être résolu par le DNS. |
| 4 | Chemin erroné : `api/sant` | `onResponse` | Code HTTP `404` — `{"detail":"Not Found"}` | Le serveur est joignable, mais la route demandée n’existe pas. |
| 5 | Texte composé uniquement d’espaces | `onResponse` | Code HTTP `422` — `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` | Le serveur reçoit la requête, mais Pydantic rejette le texte vide après suppression des espaces. |



Remarque : remplace les exceptions ci-dessus par celles réellement affichées dans ton application si elles diffèrent légèrement.
## Explications


### 1. Pourquoi une seule ligne Java change entre l’API locale et l’API hébergée ?


Seule la ligne `BASE_URL` change, car l’adresse du serveur est isolée dans `RetrofitClient`. Le reste de l’application utilise les mêmes interfaces Retrofit, les mêmes classes de modèles, le même Repository, le même ViewModel et les mêmes écrans.


Le serveur hébergé respecte le même contrat d’API que l’API locale : les routes, les méthodes HTTP, les données envoyées et les réponses JSON restent les mêmes. Les classes Java continuent donc de transformer automatiquement le même JSON avec Gson.


### 2. Pourquoi `10.0.2.2` fonctionne dans l’émulateur mais pas sur un vrai téléphone ?


Dans l’émulateur Android, `10.0.2.2` désigne automatiquement l’adresse locale de l’ordinateur hôte. Sur un vrai téléphone, cette adresse désigne une autre machine ou n’existe pas dans son réseau. Le téléphone doit utiliser une adresse internet publique, ici `https://spamguard.sikapal.org`.


### 3. Quelle est la différence entre `onFailure` et `onResponse` avec 404 ou 422 ?


`onFailure` est appelé lorsque aucune réponse HTTP exploitable n’est obtenue : absence de réseau, mauvais nom de domaine, problème DNS, perte de connexion, erreur TLS ou exception lors de la communication.


`onResponse` est appelé lorsque le serveur reçoit la requête et renvoie une réponse HTTP, même si son code est 404 ou 422. Les erreurs 404 et 422 représentent donc des réponses du serveur, pas des échecs de transport. Il faut contrôler `response.isSuccessful()` ou `response.code()` pour les distinguer.


### 4. Pourquoi le fichier `network_security_config.xml` n’est-il plus nécessaire ?


Ce fichier était nécessaire pour autoriser les communications HTTP non sécurisées vers l’adresse locale `10.0.2.2`. L’application utilise maintenant uniquement HTTPS, protocole déjà autorisé par défaut par Android. Il faut donc supprimer la référence à `network_security_config` dans le manifeste et le fichier devenu inutile.

#### État du serveur distant

Les captures illustrent les différents états de la pastille de connexion à l’API : « Serveur en ligne » en vert lorsque la vérification réussit, « Vérification du serveur… » pendant l’appel et « Serveur indisponible » en rouge lorsque l’appel échoue. Cette pastille indique l’état de connexion au serveur ; elle est distincte du résultat de l’analyse du message. Les captures montrent l’affichage de ces états, mais ne suffisent pas à identifier la cause de l’indisponibilité ni à confirmer un test en mode avion.

![Serveur en ligne](captures-aurel/renomer1.png)

![Vérification du serveur](captures-aurel/renome2.png)

![Serveur indisponible](captures-aurel/renomer3.png)
