
package com.example.reuseschoolandroid;

import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DemandesRecuesActivity extends AppCompatActivity {

    ListView listDemandes;
    TextView txtTitreDemandes;

    ArrayList<JSONObject> demandes;
    DemandeAdapter adapter;

    ExecutorService executor;

    int userId;
    String type;

    String URL_REQUESTS =
            "http://10.231.216.113/reuse_school/get_requests.php?user_id=";

    String URL_UPDATE =
            "http://10.231.216.113/reuse_school/update_request.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demandes_recues);

        listDemandes = findViewById(R.id.listDemandes);
        txtTitreDemandes = findViewById(R.id.txtTitreDemandes);

        type = getIntent().getStringExtra("type");
        userId = getIntent().getIntExtra("user_id", -1);

        if ("envoyees".equals(type)) {
            txtTitreDemandes.setText("Mes demandes envoyées");
        } else {
            txtTitreDemandes.setText("Mes demandes reçues");
        }

        demandes = new ArrayList<>();
        adapter = new DemandeAdapter();
        listDemandes.setAdapter(adapter);

        executor = Executors.newSingleThreadExecutor();

        chargerDemandes();
    }

    private void chargerDemandes() {

        if (userId == -1) {
            Toast.makeText(
                    this,
                    "ID utilisateur invalide",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        executor.execute(() -> {

            try {

                String response = HttpHandler.makeServiceCall(
                        URL_REQUESTS + userId
                );

                if (response == null || response.trim().isEmpty()) {
                    runOnUiThread(() ->
                            Toast.makeText(
                                    this,
                                    "Erreur de connexion au serveur",
                                    Toast.LENGTH_LONG
                            ).show()
                    );
                    return;
                }

                JSONObject json = new JSONObject(response);

                if (!json.optBoolean("success", false)) {
                    String message = json.optString(
                            "message",
                            "Erreur PHP"
                    );

                    runOnUiThread(() ->
                            Toast.makeText(
                                    this,
                                    message,
                                    Toast.LENGTH_LONG
                            ).show()
                    );
                    return;
                }

                JSONArray array = json.getJSONArray("requests");

                ArrayList<JSONObject> liste = new ArrayList<>();

                for (int i = 0; i < array.length(); i++) {

                    JSONObject demande = array.getJSONObject(i);

                    if ("envoyees".equals(type)) {

                        // Toutes les demandes envoyées par le demandeur
                        liste.add(demande);

                    } else {

                        // Demandes reçues par le propriétaire
                        int ownerId = demande.optInt("owner_id");

                        if (ownerId == userId) {
                            liste.add(demande);
                        }
                    }
                }

                runOnUiThread(() -> {

                    demandes.clear();
                    demandes.addAll(liste);

                    adapter.notifyDataSetChanged();

                    Toast.makeText(
                            DemandesRecuesActivity.this,
                            "Demandes chargées : " + demandes.size(),
                            Toast.LENGTH_LONG
                    ).show();

                    if (demandes.isEmpty()) {

                        String message =
                                "envoyees".equals(type)
                                        ? "Aucune demande envoyée"
                                        : "Aucune demande reçue";

                        Toast.makeText(
                                DemandesRecuesActivity.this,
                                message,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(
                                DemandesRecuesActivity.this,
                                "Erreur : " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // Accepter ou refuser une demande
    private void traiterDemande(int requestId, String status) {

        if (!"recues".equals(type)) {
            return;
        }

        executor.execute(() -> {

            try {

                String params =
                        "request_id=" + URLEncoder.encode(
                                String.valueOf(requestId), "UTF-8"
                        ) +
                                "&owner_id=" + URLEncoder.encode(
                                String.valueOf(userId), "UTF-8"
                        ) +
                                "&status=" + URLEncoder.encode(
                                status, "UTF-8"
                        );

                String response = HttpHandler.sendPostRequest(
                        URL_UPDATE,
                        params
                );

                runOnUiThread(() -> {

                    if (response == null || response.trim().isEmpty()) {
                        Toast.makeText(
                                this,
                                "Erreur de connexion",
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    try {

                        JSONObject json = new JSONObject(response);

                        Toast.makeText(
                                this,
                                json.optString("message"),
                                Toast.LENGTH_LONG
                        ).show();

                        if (json.optBoolean("success")) {
                            chargerDemandes();
                        }

                    } catch (Exception e) {

                        Toast.makeText(
                                this,
                                "Réponse serveur invalide",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() ->
                        Toast.makeText(
                                this,
                                "Erreur : " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // Adapter personnalisé
    private class DemandeAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return demandes.size();
        }

        @Override
        public Object getItem(int position) {
            return demandes.get(position);
        }

        @Override
        public long getItemId(int position) {
            return demandes.get(position).optInt("request_id");
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent
        ) {

            JSONObject demande = demandes.get(position);

            int requestId = demande.optInt("request_id");

            String produit = demande.optString("product_title");
            String message = demande.optString("message");
            String status = demande.optString("request_status");

            String nom;

            if ("envoyees".equals(type)) {
                nom = demande.optString("owner_name");
            } else {
                nom = demande.optString("requester_name");
            }

            // Carte
            LinearLayout card = new LinearLayout(
                    DemandesRecuesActivity.this
            );

            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(20, 20, 20, 20);

            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.WHITE);
            background.setCornerRadius(20);
            background.setStroke(
                    2,
                    Color.rgb(230, 221, 245)
            );

            card.setBackground(background);

            String labelNom =
                    "envoyees".equals(type)
                            ? "Propriétaire : "
                            : "Demandeur : ";

            TextView tvNom = creerTexte(
                    labelNom + nom,
                    17,
                    true
            );

            TextView tvProduit = creerTexte(
                    "Produit : " + produit,
                    15,
                    false
            );

            TextView tvMessage = creerTexte(
                    "Message : " + message,
                    15,
                    false
            );

            TextView tvStatus = creerTexte(
                    "Statut : " + status,
                    15,
                    true
            );

            card.addView(tvNom);
            card.addView(tvProduit);
            card.addView(tvMessage);
            card.addView(tvStatus);

            // Boutons seulement pour les demandes reçues en attente
            if ("recues".equals(type)
                    && "en attente".equalsIgnoreCase(status)) {

                LinearLayout boutons = new LinearLayout(
                        DemandesRecuesActivity.this
                );

                boutons.setOrientation(LinearLayout.HORIZONTAL);
                boutons.setGravity(Gravity.CENTER);
                boutons.setPadding(0, 15, 0, 0);

                Button btnAccepter = new Button(
                        DemandesRecuesActivity.this
                );

                btnAccepter.setText("Accepter");
                btnAccepter.setAllCaps(false);
                btnAccepter.setTextColor(Color.WHITE);
                btnAccepter.setBackgroundTintList(
                        ColorStateList.valueOf(
                                Color.rgb(46, 125, 50)
                        )
                );

                Button btnRefuser = new Button(
                        DemandesRecuesActivity.this
                );

                btnRefuser.setText("Refuser");
                btnRefuser.setAllCaps(false);
                btnRefuser.setTextColor(Color.WHITE);
                btnRefuser.setBackgroundTintList(
                        ColorStateList.valueOf(
                                Color.rgb(198, 40, 40)
                        )
                );

                LinearLayout.LayoutParams paramsAccepter =
                        new LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                1
                        );

                paramsAccepter.setMargins(5, 0, 5, 0);

                LinearLayout.LayoutParams paramsRefuser =
                        new LinearLayout.LayoutParams(
                                0,
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                1
                        );

                paramsRefuser.setMargins(5, 0, 5, 0);

                boutons.addView(btnAccepter, paramsAccepter);
                boutons.addView(btnRefuser, paramsRefuser);

                card.addView(boutons);

                btnAccepter.setOnClickListener(v ->
                        traiterDemande(requestId, "acceptee")
                );

                btnRefuser.setOnClickListener(v ->
                        traiterDemande(requestId, "refusee")
                );
            }

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 8, 0, 8);
            card.setLayoutParams(cardParams);

            return card;
        }
    }

    // Créer un TextView
    private TextView creerTexte(
            String contenu,
            int taille,
            boolean gras
    ) {

        TextView textView = new TextView(this);

        textView.setText(contenu);
        textView.setTextSize(taille);
        textView.setTextColor(Color.rgb(55, 48, 70));
        textView.setPadding(0, 5, 0, 5);

        if (gras) {
            textView.setTypeface(null, Typeface.BOLD);
        }

        return textView;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executor != null) {
            executor.shutdown();
        }
    }
}
