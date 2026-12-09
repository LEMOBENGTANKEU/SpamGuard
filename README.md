# SpamGuard 
 
Détection de SMS frauduleux : modèle scikit-learn + API FastAPI + app Android (TP Sup'Ptic, 
Licence 3). 
 
## 1. Entraîner le modèle 
python -m venv .venv && source .venv/bin/activate   # Windows : .venv\Scripts\activate 
pip install -r requirements.txt 
python ml/train.py 
 
## 2. Lancer l'API 
cd api 
uvicorn main:app --reload --host 0.0.0.0 --port 8000 
# Documentation : http://localhost:8000/docs 
 
## 3. Lancer l'app 
Ouvrir android/ dans Android Studio, démarrer un émulateur, Run. 
 
## Résultats obtenus (jeu de test) 
| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam | 
|---|---|---|---|---| 
| Naive Bayes | ... | ... | ... | ... | 
| Régression logistique | ... | ... | ... | ... | 
 
## Captures 
| Analyse (arnaque) | Analyse (fiable) | Historique | Modèle | 
|---|---|---|---| 
| ![](captures/spam.png) | ![](captures/fiable.png) | ![](captures/historique.png) | 
![](captures/modele.png) | 
 
## Données 
Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine Learning 
Repository. 
https://doi.org/10.24432/C5CC84 - licence CC BY 4.0
# Auteurs 
- WILLY AUREL LEMOBENG TANKEU (étudiant A) 
- SENILE ATSAGUE (étudiant B) 