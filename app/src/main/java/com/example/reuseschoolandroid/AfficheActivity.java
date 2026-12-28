
package com.example.reuseschoolandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AfficheActivity extends AppCompatActivity {

    ListView list;

    Button btnAjout;
    Button btnDemandes;
    Button btnDemandesEnvoyees;
    ProgressBar progressBar;

    ArrayList<Product> products;
    CustomAdapterProduct adapter;

    ExecutorService executor;

    String role;

    int ownerId = 1;
    int requesterId = 2;

    String URL_PRODUCTS =
            "http://10.231.216.113/reuse_school/get_products.php";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_affiche);

        list = findViewById(R.id.list);
        btnAjout = findViewById(R.id.btnAjout);
        btnDemandes = findViewById(R.id.btnDemandes);
        btnDemandesEnvoyees =
                findViewById(R.id.btnDemandesEnvoyees);
        progressBar = findViewById(R.id.progressBar);

        role = getIntent().getStringExtra("role");

        products = new ArrayList<>();
        adapter = new CustomAdapterProduct(this, products);
        list.setAdapter(adapter);

        executor = Executors.newSingleThreadExecutor();

        // Afficher les boutons selon le rôle
        if ("proposer".equals(role)) {

            btnAjout.setVisibility(View.VISIBLE);
            btnDemandes.setVisibility(View.VISIBLE);
            btnDemandesEnvoyees.setVisibility(View.GONE);

        } else {

            btnAjout.setVisibility(View.GONE);
            btnDemandes.setVisibility(View.GONE);
            btnDemandesEnvoyees.setVisibility(View.VISIBLE);
        }

        // Ajouter un produit
        btnAjout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AfficheActivity.this,
                    AjoutActivity.class
            );
            startActivity(intent);
        });

        // Demandes reçues
        btnDemandes.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AfficheActivity.this,
                    DemandesRecuesActivity.class
            );

            intent.putExtra("type", "recues");
            intent.putExtra("user_id", ownerId);

            startActivity(intent);
        });

        // Demandes envoyées
        btnDemandesEnvoyees.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AfficheActivity.this,
                    DemandesRecuesActivity.class
            );

            intent.putExtra("type", "envoyees");
            intent.putExtra("user_id", requesterId);

            startActivity(intent);
        });

        // Cliquer sur un produit
        list.setOnItemClickListener((parent, view, position, id) -> {

            Product product = products.get(position);

            Intent intent = new Intent(
                    AfficheActivity.this,
                    DetailActivity.class
            );

            intent.putExtra("pid", product.getId());
            intent.putExtra("role", role);

            startActivity(intent);
        });
    }

    // Charger les produits depuis PHP
    private void chargerProduits() {

        progressBar.setVisibility(View.VISIBLE);

        executor.execute(() -> {

            try {
                String response =
                        HttpHandler.makeServiceCall(URL_PRODUCTS);

                if (response == null || response.trim().isEmpty()) {
                    throw new Exception("Aucune réponse du serveur");
                }

                JSONObject jsonObject = new JSONObject(response);

                boolean success =
                        jsonObject.optBoolean("success", false);

                if (!success) {
                    throw new Exception(
                            jsonObject.optString(
                                    "message",
                                    "Erreur retournée par PHP"
                            )
                    );
                }

                JSONArray array =
                        jsonObject.optJSONArray("products");

                if (array == null) {
                    throw new Exception(
                            "La clé products est absente du JSON"
                    );
                }

                ArrayList<Product> liste = new ArrayList<>();

                for (int i = 0; i < array.length(); i++) {

                    JSONObject obj = array.getJSONObject(i);

                    Product product = new Product(
                            obj.getInt("id"),
                            obj.getInt("user_id"),
                            obj.getString("title"),
                            obj.optString("description"),
                            obj.optString("category"),
                            obj.optString("condition_product"),
                            obj.optString("type"),
                            obj.optString("image"),
                            obj.optString("status")
                    );

                    liste.add(product);
                }

                runOnUiThread(() -> {

                    progressBar.setVisibility(View.GONE);

                    products.clear();
                    products.addAll(liste);
                    adapter.notifyDataSetChanged();

                    if (products.isEmpty()) {
                        Toast.makeText(
                                AfficheActivity.this,
                                "Aucun produit disponible",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            AfficheActivity.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (executor != null && !executor.isShutdown()) {
            chargerProduits();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executor != null) {
            executor.shutdown();
        }
    }
}
