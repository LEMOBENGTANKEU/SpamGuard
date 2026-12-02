SMS Spam Collection v.1
-------------------------
LEMOBENG TANKEU WILLY AUREL ITT3IR
---------------------
ATSAGUE SENILE ITT3RC
--------------------


## Présentation du projet SpamGuard

SpamGuard est un projet de détection de SMS indésirables. Il regroupe un pipeline d’apprentissage automatique en Python, une API HTTP pour analyser des messages et une application Android en cours de développement. Le corpus et les résultats de classification présentés plus haut sont conservés tels quels.

### Architecture actuelle

```mermaid
flowchart LR
    D["Corpus SMS (ham / spam)"] --> T["ml/train.py"]
    T --> F["TF-IDF (unigrammes et bigrammes)"]
    F --> N["Naive Bayes et régression logistique"]
    N --> S["Sélection selon le F1 de la classe spam"]
    S --> M["Modèle .joblib et métriques JSON"]
    M --> A["API FastAPI"]
    C["Client HTTP"] --> A
    A --> E["Résultat : label et probabilité"]
    Android["Application Android (écran de démonstration)"] -. "pas encore connectée" .-> A
```

Le script d’entraînement lit `ml/data/SMSSpamCollection`, divise les données en ensembles d’entraînement et de test en conservant la proportion des classes (80/20), compare les deux classifieurs avec une représentation TF-IDF et sauvegarde le modèle ayant le meilleur F1 pour la classe `spam`. L’API charge le modèle et les métriques au démarrage depuis `ml/modele/`.

### Composants

- **Machine learning (`ml/`)** : `train.py` entraîne et compare les modèles; le corpus se trouve dans `ml/data/`. L’entraînement régénère `ml/modele/spam_model.joblib` et `ml/modele/metrics.json`, en remplaçant les fichiers existants.
- **API (`api/`)** : `main.py` expose les routes de santé, d’information sur le modèle et d’analyse d’un SMS.
- **Android (`android/`)** : projet Gradle avec une activité et une interface de démonstration « Hello World ». Les dossiers `data`, `model`, `network` et `viewmodel` ne contiennent actuellement que des fichiers squelettes; l’application n’appelle pas encore l’API.

### Installation et lancement de l’API

Depuis la racine du dépôt, dans PowerShell :

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m uvicorn api.main:app --reload
```

L’API est alors accessible sur `http://127.0.0.1:8000`; sa documentation interactive est disponible sur `http://127.0.0.1:8000/docs`. Le modèle sauvegardé doit être présent dans `ml/modele/` au démarrage. Pour le régénérer à partir du corpus, exécuter `python ml/train.py` depuis la racine avant de lancer l’API.

### Routes HTTP disponibles

| Méthode | Route | Fonction |
| --- | --- | --- |
| `GET` | `/api/sante` | Vérifie que l’API répond (`{"statut":"ok"}`). |
| `GET` | `/api/modele` | Renvoie les métriques enregistrées dans `metrics.json`. |
| `POST` | `/api/analyser` | Analyse le texte fourni et renvoie `spam`, `label` (`spam` ou `ham`) et `probabilite_spam`. |

Exemple de requête :

```json
{
  "texte": "Votre message à analyser"
}
```

Le texte est nettoyé des espaces en début et fin; il doit contenir de 1 à 1 000 caractères après ce nettoyage. Une entrée invalide reçoit une réponse HTTP `422`.

### Lancer l’application Android

Ouvrir le dossier `android/` dans Android Studio, laisser Gradle synchroniser le projet, puis lancer la configuration `app` sur un émulateur ou un appareil compatible (Android 7.0 / API 24 ou plus). Le projet Android est une base d’interface : l’analyse de SMS via l’API n’y est pas encore implémentée.

### Périmètre et limites

Le classifieur est entraîné sur le corpus SMS en anglais décrit dans la section précédente; ses résultats ne garantissent pas la même qualité sur d’autres langues ou d’autres types de messages. L’API exige le modèle généré pour démarrer. L’application Android n’est pas encore reliée à l’API, et les couches de données, de modèle, de réseau et de vue-modèle restent à réaliser.
1. DESCRIPTION
--------------

The SMS Spam Collection v.1 (hereafter the corpus) is a set of SMS tagged messages that have been collected for SMS Spam research. It contains one set of SMS messages in English of 5,574 messages, tagged acording being ham (legitimate) or spam. 

1.1. Compilation
----------------

This corpus has been collected from free or free for research sources at the Web:

- A collection of between 425 SMS spam messages extracted manually from the Grumbletext Web site. This is a UK forum in which cell phone users make public claims about SMS spam messages, most of them without reporting the very spam message received. The identification of the text of spam messages in the claims is a very hard and time-consuming task, and it involved carefully scanning hundreds of web pages. The Grumbletext Web site is: http://www.grumbletext.co.uk/
- A list of 450 SMS ham messages collected from Caroline Tag's PhD Theses available at http://etheses.bham.ac.uk/253/1/Tagg09PhD.pdf
- A subset of 3,375 SMS ham messages of the NUS SMS Corpus (NSC), which is a corpus of about 10,000 legitimate messages collected for research at the Department of Computer Science at the National University of Singapore. The messages largely originate from Singaporeans and mostly from students attending the University. These messages were collected from volunteers who were made aware that their contributions were going to be made publicly available. The NUS SMS Corpus is avalaible at: http://www.comp.nus.edu.sg/~rpnlpir/downloads/corpora/smsCorpus/
- The amount of 1,002 SMS ham messages and 322 spam messages extracted from the SMS Spam Corpus v.0.1 Big created by Jos  Mar a G mez Hidalgo and public available at: http://www.esp.uem.es/jmgomez/smsspamcorpus/


1.2. Statistics
---------------

There is one collection:

- The SMS Spam Collection v.1 (text file: smsspamcollection) has a total of 4,827 SMS legitimate messages (86.6%) and a total of 747 (13.4%) spam messages.


1.3. Format
-----------

The files contain one message per line. Each line is composed by two columns: one with label (ham or spam) and other with the raw text. Here are some examples:

ham   What you doing?how are you?
ham   Ok lar... Joking wif u oni...
ham   dun say so early hor... U c already then say...
ham   MY NO. IN LUTON 0125698789 RING ME IF UR AROUND! H*
ham   Siva is in hostel aha:-.
ham   Cos i was out shopping wif darren jus now n i called him 2 ask wat present he wan lor. Then he started guessing who i was wif n he finally guessed darren lor.
spam   FreeMsg: Txt: CALL to No: 86888 & claim your reward of 3 hours talk time to use from your phone now! ubscribe6GBP/ mnth inc 3hrs 16 stop?txtStop
spam   Sunshine Quiz! Win a super Sony DVD recorder if you canname the capital of Australia? Text MQUIZ to 82277. B
spam   URGENT! Your Mobile No 07808726822 was awarded a L2,000 Bonus Caller Prize on 02/09/03! This is our 2nd attempt to contact YOU! Call 0871-872-9758 BOX95QU

Note: messages are not chronologically sorted.


2. USAGE
--------

We offer a comprehensive study of this corpus in the following paper that is under review. This work presents a number of statistics, studies and baseline results for several machine learning methods.

[1] Almeida, T.A., G mez Hidalgo, J.M., Yamakami, A. Contributions to the study of SMS Spam Filtering: New Collection and Results. Proceedings of the 2011 ACM Symposium on Document Engineering (ACM DOCENG'11), Mountain View, CA, USA, 2011. (Under review)


3. ABOUT
--------

The corpus has been collected by Tiago Agostinho de Almeida (http://www.dt.fee.unicamp.br/~tiago) and Jos  Mar a G mez Hidalgo (http://www.esp.uem.es/jmgomez).

We would like to thank Dr. Min-Yen Kan (http://www.comp.nus.edu.sg/~kanmy/) and his team for making the NUS SMS Corpus available. See: http://www.comp.nus.edu.sg/~rpnlpir/downloads/corpora/smsCorpus/. He is currently collecting a bigger SMS corpus at: http://wing.comp.nus.edu.sg:8080/SMSCorpus/

4. LICENSE/DISCLAIMER
---------------------

We would appreciate if:

- In case you find this corpus useful, please make a reference to previous paper and the web page: http://www.dt.fee.unicamp.br/~tiago/smsspamcollection/ in your papers, research, etc.
- Send us a message to tiago@dt.fee.unicamp.br in case you make use of the corpus.

The SMS Spam Collection v.1 is provided for free and with no limitations excepting:

1. Tiago Agostinho de Almeida and Jos  Mar a G mez Hidalgo hold the copyrigth (c) for the SMS Spam Collection v.1.

2. No Warranty/Use At Your Risk. THE CORPUS IS MADE AT NO CHARGE. ACCORDINGLY, THE CORPUS IS PROVIDED `AS IS,' WITHOUT WARRANTY OF ANY KIND, INCLUDING WITHOUT LIMITATION THE WARRANTIES THAT THEY ARE MERCHANTABLE, FIT FOR A PARTICULAR PURPOSE OR NON-INFRINGING. YOU ARE SOLELY RESPONSIBLE FOR YOUR USE, DISTRIBUTION, MODIFICATION, REPRODUCTION AND PUBLICATION OF THE CORPUS AND ANY DERIVATIVE WORKS THEREOF BY YOU AND ANY OF YOUR SUBLICENSEES (COLLECTIVELY, `YOUR CORPUS USE'). THE ENTIRE RISK AS TO YOUR CORPUS USE IS BORNE BY YOU. YOU AGREE TO INDEMNIFY AND HOLD THE COPYRIGHT HOLDERS, AND THEIR AFFILIATES HARMLESS FROM ANY CLAIMS ARISING FROM OR RELATING TO YOUR CORPUS USE.

3. Limitation of Liability. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR THEIR AFFILIATES, OR THE CORPUS CONTRIBUTING EDITORS, BE LIABLE FOR ANY INDIRECT, SPECIAL, INCIDENTAL OR CONSEQUENTIAL DAMAGES, INCLUDING, WITHOUT LIMITATION, DAMAGES FOR LOSS OF GOODWILL OR ANY AND ALL OTHER COMMERCIAL DAMAGES OR LOSSES, EVEN IF ADVISED OF THE POSSIBILITY THEREOF, AND REGARDLESS OF WHETHER ANY CLAIM IS BASED UPON ANY CONTRACT, TORT OR OTHER LEGAL OR EQUITABLE THEORY, RELATING OR ARISING FROM THE CORPUS, YOUR CORPUS USE OR THIS LICENSE AGREEMENT.

#4 messages
P(spam)  Message
100.0%  WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim.
  0.0%  Hey, are we still meeting at the library at 5pm?
 79.0%  URGENT: your account is blocked. Send your PIN to unlock it.    
  0.1%  Can you buy some bread on your way home please

#resultat des algorithmes
===== Naive Bayes =====
              precision    recall  f1-score   support

         ham      0.987     0.999     0.993       966
        spam      0.993     0.913     0.951       149

    accuracy                          0.987      1115
   macro avg      0.990     0.956     0.972      1115
weighted avg      0.988     0.987     0.987      1115

Matrice de confusion (lignes = réalité, colonnes = prédiction) [ham, spam] :  
[[965   1]
 [ 13 136]]

===== Régression logistique =====
              precision    recall  f1-score   support

         ham      0.990     0.991     0.990       966
        spam      0.939     0.933     0.936       149

    accuracy                          0.983      1115
   macro avg      0.964     0.962     0.963      1115
weighted avg      0.983     0.983     0.983      1115

