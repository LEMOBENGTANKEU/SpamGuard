# SpamGuard

SpamGuard est un projet de détection de SMS indésirables combinant un modèle de
machine learning, une API HTTP et une application Android.

> **État de ce dépôt :** la révision actuelle ne contient que ce README et le
> fichier `LICENSE`. Le code du modèle, du backend et de l’application Android,
> ainsi que leurs dépendances et scripts, ne sont pas encore présents ici.
> L’architecture et le contrat décrits ci-dessous correspondent au projet tel
> qu’il est défini dans ses documents de cours ; les étapes d’exécution ne
> pourront être rendues directement reproductibles qu’une fois le code ajouté.

## Architecture

Le modèle est entraîné hors ligne en Python. L’API le charge au démarrage pour
analyser les messages envoyés par le client Android.

```mermaid
flowchart LR
    subgraph entrainement["Entraînement hors ligne"]
        donnees["SMS Spam Collection<br/>UCI"]
        preparation["Préparation et évaluation<br/>pandas · scikit-learn"]
        pipeline["Pipeline TF-IDF<br/>et classifieur"]
        artefacts["Modèle et métriques<br/>sérialisés avec joblib"]
        donnees --> preparation --> pipeline --> artefacts
    end

    subgraph service["Service de prédiction"]
        api["API REST<br/>FastAPI · Uvicorn"]
        chargement["Chargement du modèle<br/>et des métriques au démarrage"]
        api --> chargement
        chargement --> prediction["Analyse du texte"]
    end

    subgraph mobile["Application Android"]
        ui["Interface utilisateur"]
        mvvm["Architecture MVVM<br/>Java"]
        client["Client HTTP<br/>Retrofit · Gson"]
        ui --> mvvm --> client
    end

    artefacts -. "artefacts du modèle" .-> chargement
    client -->|"POST /api/analyser"| api
    prediction -->|"résultat JSON"| client
```

## Fonctionnalités et contrat API

L’API expose les routes suivantes :

| Méthode | Route | Description |
| --- | --- | --- |
| `GET` | `/api/sante` | Vérifie que le service répond. |
| `GET` | `/api/modele` | Renvoie les métriques du modèle chargé. |
| `POST` | `/api/analyser` | Analyse un SMS et renvoie son classement. |

Exemple de vérification :

```bash
curl http://localhost:8000/api/sante
```

Réponse :

```json
{"statut":"ok"}
```

Exemple d’analyse :

```bash
curl -X POST http://localhost:8000/api/analyser \
  -H "Content-Type: application/json" \
  -d "{\"texte\":\"Congratulations! You have won a free prize.\"}"
```

Le corps doit contenir un champ `texte` de 1 à 1 000 caractères :

```json
{"texte":"Congratulations! You have won a free prize."}
```

La réponse contient `spam` (booléen), `label` et `probabilite_spam` :

```json
{
  "spam": true,
  "label": "spam",
  "probabilite_spam": 0.98
}
```

Les valeurs ci-dessus illustrent le format attendu et ne sont pas des résultats
mesurés du modèle. Une entrée invalide, notamment un texte vide ou dépassant la
limite, doit produire une réponse HTTP `422`.

## Prérequis et exécution

### Backend et modèle

La procédure cible nécessite Python, les dépendances du projet (`pandas`,
`scikit-learn`, `joblib`, `fastapi` et `uvicorn`) et les artefacts du modèle.
Le serveur doit être accessible sur `0.0.0.0:8000`.

Ce dépôt ne contient ni manifeste de dépendances, ni module d’application
FastAPI, ni modèle sérialisé. Le point d’entrée Uvicorn et la commande
d’installation/lancement ne peuvent donc pas être confirmés ni exécutés à ce
stade.

### Application Android

Le client est prévu en Java, avec une architecture MVVM et les bibliothèques
Retrofit et Gson. Le développement et l’exécution nécessiteront Android Studio,
un SDK Android compatible et un émulateur ou un appareil physique.

Aucun projet Gradle ou code Android n’étant présent dans ce dépôt, il n’existe
pas encore de module à ouvrir ni de commande de compilation vérifiable.

### Connexion de l’application à l’API

- **Émulateur Android vers le serveur exécuté sur la machine hôte :**
  `http://10.0.2.2:8000`
- **Appareil Android physique :** utiliser l’adresse IP locale (LAN) de la
  machine exécutant l’API et s’assurer que les deux appareils peuvent
  communiquer sur le réseau.
- Le serveur doit écouter sur `0.0.0.0:8000` pour accepter les connexions
  depuis l’émulateur ou l’appareil.

## Entraînement et évaluation

La démarche de cours proposée est d’entraîner le pipeline TF-IDF sur la
collection SMS, puis de comparer un classifieur Multinomial Naive Bayes à une
régression logistique équilibrée. Utiliser une séparation stratifiée 80/20 avec
`random_state=42` permet de rendre cette comparaison reproductible. Le choix du
modèle doit se fonder notamment sur le F1 de la classe spam. Le pipeline retenu
est sauvegardé avec `joblib`; l’API expose ensuite les métriques disponibles
via `GET /api/modele`.

Aucun script d’entraînement, résultat d’évaluation ou fichier de métriques
n’étant fourni dans la révision actuelle, aucune performance réelle n’est
annoncée ici. Les valeurs d’évaluation devront être renseignées à partir d’une
exécution effective de l’entraînement.

## Données et limites

Le jeu de données de référence est la **SMS Spam Collection** de l’UCI : 5 574
SMS en anglais. Le jeu de données est distribué sous licence **CC BY 4.0**.
Toute redistribution ou réutilisation doit respecter cette licence et citer la
source.

Le modèle est entraîné sur des messages en anglais. Sa capacité à détecter les
spams rédigés en français n’est pas garantie; les résultats doivent être
interprétés en tenant compte de cette limite.

## Citation des données

Almeida & Hidalgo (2011), *SMS Spam Collection*,
[UCI Machine Learning Repository](https://doi.org/10.24432/C5CC84).

## Licence du projet

Le code et les fichiers de ce dépôt sont publiés sous licence MIT (voir
[`LICENSE`](LICENSE)). Cette licence est distincte de la licence CC BY 4.0 du
jeu de données UCI.

## Contribution

Les contributions sont les bienvenues. Avant de proposer une modification,
veuillez préciser son objectif et inclure les étapes de reproduction ou de
validation pertinentes. Les contributions au modèle devraient notamment
indiquer les données et le protocole d’évaluation utilisés, sans présenter des
résultats non mesurés.
