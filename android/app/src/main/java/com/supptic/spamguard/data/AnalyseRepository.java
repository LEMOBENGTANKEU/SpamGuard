package com.supptic.spamguard.data;

import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonParser;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseRepository {

    private static AnalyseRepository instance;
    private final MutableLiveData<List<Analyse>> historique =
            new MutableLiveData<>(new ArrayList<>());

    public static synchronized AnalyseRepository getInstance() {
        if (instance == null) instance = new AnalyseRepository();
        return instance;
    }

    private ApiService getApi() {
        return RetrofitClient.getApi();
    }

    public LiveData<List<Analyse>> getHistorique() { return historique; }

    public void analyser(String texte, Rappel<ReponseAnalyse> rappel) {
        long debut = SystemClock.elapsedRealtime();
        executer(getApi().analyser(new RequeteAnalyse(texte)), resultat -> {
            long duree = SystemClock.elapsedRealtime() - debut;
            if (resultat.etat == Resultat.Etat.SUCCES && resultat.donnees != null) {
                resultat.donnees.setDureeMs(duree);
                List<Analyse> liste = new ArrayList<>(historique.getValue());
                liste.add(0, new Analyse(texte, resultat.donnees));
                historique.setValue(liste);
            }
            rappel.surResultat(resultat);
        });
    }

    public void infosModele(Rappel<InfosModele> rappel) {
        executer(getApi().infosModele(), rappel);
    }

    public void verifierEtatServeur(Rappel<EtatServeur> rappel) {
        executer(getApi().etatServeur(), rappel);
    }

    public void viderHistorique() {
        historique.setValue(new ArrayList<>());
    }

    private <T> void executer(Call<T> appel, Rappel<T> rappel) {
        appel.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (response.isSuccessful()) {
                    rappel.surResultat(Resultat.succes(response.body()));
                } else {
                    rappel.surResultat(Resultat.erreur(messageErreur(response)));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                rappel.surResultat(Resultat.erreur(
                        "Serveur injoignable. Vérifiez que l'API est démarrée."));
            }
        });
    }

    private String messageErreur(Response<?> response) {
        try {
            String corps = response.errorBody() != null ? response.errorBody().string() : "";
            return JsonParser.parseString(corps).getAsJsonObject().get("message").getAsString();
        } catch (Exception e) {
            return "Erreur " + response.code();
        }
    }
}
