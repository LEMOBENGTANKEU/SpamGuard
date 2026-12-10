package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.network.RetrofitClient;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {

    private AnalyseViewModel viewModel;
    private TextInputLayout tilMessage;
    private MaterialButton btnAnalyser;
    private LinearProgressIndicator progress;
    private MaterialCardView cardResultat;
    private Chip chipServeur;
    private TextView tvTempsReponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tilMessage = findViewById(R.id.tilMessage);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        progress = findViewById(R.id.progress);
        cardResultat = findViewById(R.id.cardResultat);
        chipServeur = findViewById(R.id.chipServeur);
        tvTempsReponse = findViewById(R.id.tvTempsReponse);

        // ViewModel
        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        // État du serveur (Chip)
        if (chipServeur != null) {
            chipServeur.setOnClickListener(v -> viewModel.verifierEtatServeur());
            viewModel.getEtatServeur().observe(this, this::afficherEtatServeur);
            viewModel.verifierEtatServeur(); // Vérification au lancement
        }

        // Observation de l'analyse
        viewModel.getAnalyse().observe(this, resultat -> {
            switch (resultat.etat) {
                case CHARGEMENT:
                    progress.setVisibility(View.VISIBLE);
                    btnAnalyser.setEnabled(false);
                    break;
                case SUCCES:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    afficherResultat(resultat.donnees);
                    break;
                case ERREUR:
                    progress.setVisibility(View.GONE);
                    btnAnalyser.setEnabled(true);
                    Snackbar.make(findViewById(R.id.racine), resultat.message, Snackbar.LENGTH_LONG)
                            .setAction(R.string.reessayer, v -> lancerAnalyse())
                            .show();
                    break;
            }
        });

        // Menu de la barre
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_historique) {
                startActivity(new Intent(this, HistoriqueActivity.class));
                return true;
            } else if (id == R.id.action_modele) {
                startActivity(new Intent(this, ModeleActivity.class));
                return true;
            } else if (id == R.id.action_serveur) {
                ouvrirDialogueChangementServeur();
                return true;
            }
            return false;
        });

        // Bouton Coller
        findViewById(R.id.btnColler).setOnClickListener(v -> collerDepuisPressePapiers());

        // Exemples
        findViewById(R.id.chipArnaque)
                .setOnClickListener(v -> tilMessage.getEditText().setText(R.string.texte_exemple_arnaque));
        findViewById(R.id.chipNormal)
                .setOnClickListener(v -> tilMessage.getEditText().setText(R.string.texte_exemple_normal));

        btnAnalyser.setOnClickListener(v -> lancerAnalyse());
    }

    private void lancerAnalyse() {
        String texte = tilMessage.getEditText().getText().toString().trim();
        if (texte.isEmpty()) {
            tilMessage.setError(getString(R.string.erreur_vide));
            return;
        }
        tilMessage.setError(null);
        cacherClavier();
        viewModel.analyser(texte);
    }

    private void afficherResultat(ReponseAnalyse r) {
        boolean spam = r.isSpam();
        int couleur = ContextCompat.getColor(this, spam ? R.color.danger : R.color.safe);
        int fond = ContextCompat.getColor(this, spam ? R.color.danger_container : R.color.safe_container);

        // Couleurs de la carte
        cardResultat.setCardBackgroundColor(fond);
        cardResultat.setStrokeColor(couleur);

        // Icône
        ImageView ivVerdict = findViewById(R.id.ivVerdict);
        ivVerdict.setImageResource(spam ? R.drawable.ic_dangerous : R.drawable.ic_check_circle);
        ivVerdict.setBackgroundTintList(ColorStateList.valueOf(couleur));
        ImageViewCompat.setImageTintList(ivVerdict,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.on_primary)));

        // Textes
        TextView tvVerdict = findViewById(R.id.tvVerdict);
        tvVerdict.setText(spam ? R.string.verdict_spam : R.string.verdict_fiable);
        tvVerdict.setTextColor(couleur);
        ((TextView) findViewById(R.id.tvConfiance))
                .setText(getString(R.string.confiance_format, r.getConfiance()));
        ((TextView) findViewById(R.id.tvConseil))
                .setText(spam ? R.string.conseil_spam : R.string.conseil_fiable);

        // Affichage du temps de réponse (Bonus 1)
        if (tvTempsReponse != null && r.getDureeMs() > 0) {
            tvTempsReponse.setText(getString(R.string.temps_reponse_format, r.getDureeMs()));
            tvTempsReponse.setVisibility(View.VISIBLE);
        }

        // Jauge animée
        LinearProgressIndicator barre = findViewById(R.id.barreConfiance);
        barre.setIndicatorColor(couleur);
        barre.setProgressCompat(0, false);
        barre.setProgressCompat(r.getConfiance(), true);

        // Apparition : fondu + glissement, puis défilement jusqu'à la carte
        cardResultat.setVisibility(View.VISIBLE);
        cardResultat.setAlpha(0f);
        cardResultat.setTranslationY(48f);
        cardResultat.animate().alpha(1f).translationY(0f).setDuration(350).start();
        NestedScrollView scroll = findViewById(R.id.scroll);
        scroll.post(() -> scroll.smoothScrollTo(0, cardResultat.getTop()));
    }

    private void afficherEtatServeur(Resultat<EtatServeur> resultat) {
        if (chipServeur == null) return;

        if (resultat.etat == Resultat.Etat.CHARGEMENT) {
            chipServeur.setText(R.string.serveur_verification);
            chipServeur.setChipBackgroundColorResource(R.color.primary);
            chipServeur.setTextColor(ContextCompat.getColor(this, R.color.on_primary));
            chipServeur.setChipIconResource(R.drawable.ic_shield);
            chipServeur.setChipIconTintResource(R.color.on_primary);
            return;
        }

        boolean enLigne = resultat.etat == Resultat.Etat.SUCCES
                && resultat.donnees != null
                && "ok".equalsIgnoreCase(resultat.donnees.getStatut());

        chipServeur.setText(enLigne ? R.string.serveur_en_ligne : R.string.serveur_hors_ligne);
        chipServeur.setChipBackgroundColorResource(enLigne ? R.color.safe : R.color.danger);
        chipServeur.setTextColor(ContextCompat.getColor(this, R.color.on_primary));
        chipServeur.setChipIconResource(R.drawable.ic_shield);
        chipServeur.setChipIconTintResource(R.color.on_primary);
    }

    private void ouvrirDialogueChangementServeur() {
        CharSequence[] options = new CharSequence[]{
                getString(R.string.serveur_option_distant),
                getString(R.string.serveur_option_local),
                getString(R.string.serveur_option_custom)
        };

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_titre_serveur)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        appliquerNouvelleUrl(RetrofitClient.URL_DISTANTE);
                    } else if (which == 1) {
                        appliquerNouvelleUrl(RetrofitClient.URL_LOCAL_EMULATEUR);
                    } else if (which == 2) {
                        demanderUrlPersonnalisee();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void demanderUrlPersonnalisee() {
        final EditText input = new EditText(this);
        input.setHint("http://192.168.1.XX:8000/");
        input.setText(RetrofitClient.getBaseUrl(this));

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.serveur_option_custom)
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String url = input.getText().toString().trim();
                    if (!url.isEmpty()) {
                        appliquerNouvelleUrl(url);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void appliquerNouvelleUrl(String url) {
        RetrofitClient.setBaseUrl(this, url);
        Snackbar.make(findViewById(R.id.racine),
                getString(R.string.serveur_modifie, url), Snackbar.LENGTH_LONG).show();
        viewModel.verifierEtatServeur(); // Re-tester la connexion avec la nouvelle URL
    }

    private void collerDepuisPressePapiers() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            tilMessage.getEditText().setText(item.coerceToText(this));
        } else {
            Snackbar.make(findViewById(R.id.racine), R.string.presse_papiers_vide,
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void cacherClavier() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
