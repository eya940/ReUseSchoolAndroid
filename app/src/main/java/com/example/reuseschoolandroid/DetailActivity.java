
package com.example.reuseschoolandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DetailActivity extends AppCompatActivity {

    TextView tvId, tvTitle, tvDescription;
    TextView tvCategory, tvCondition, tvType, tvStatus;

    Button btnModifier, btnSupprimer, btnDemander;

    ExecutorService executor;

    int productId;
    int userId = 1;
    int requesterId = 2;

    String role;

    String URL_GET =
            "http://10.231.216.113/reuse_school/get_product.php";

    String URL_DELETE =
            "http://10.231.216.113/reuse_school/delete_product.php";

    String URL_ADD_REQUEST =
            "http://10.231.216.113/reuse_school/add_request.php";

    Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        // Initialisation des TextView
        tvId = findViewById(R.id.tvId);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvCategory = findViewById(R.id.tvCategory);
        tvCondition = findViewById(R.id.tvCondition);
        tvType = findViewById(R.id.tvType);
        tvStatus = findViewById(R.id.tvStatus);

        // Initialisation des boutons
        btnModifier = findViewById(R.id.btnModifier);
        btnSupprimer = findViewById(R.id.btnSupprimer);
        btnDemander = findViewById(R.id.btnDemander);

        // Récupérer les données de l'activité précédente
        productId = getIntent().getIntExtra("pid", -1);
        role = getIntent().getStringExtra("role");

        executor = Executors.newSingleThreadExecutor();

        // Cacher les boutons au début
        btnModifier.setVisibility(View.GONE);
        btnSupprimer.setVisibility(View.GONE);
        btnDemander.setVisibility(View.GONE);

        // Vérifier l'identifiant du produit
        if (productId == -1) {
            Toast.makeText(
                    this,
                    "Identifiant du produit invalide",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Bouton Modifier
        btnModifier.setOnClickListener(v -> {

            if (product == null) {
                Toast.makeText(
                        this,
                        "Produit non chargé",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent intent = new Intent(
                    DetailActivity.this,
                    ModifierActivity.class
            );

            intent.putExtra("id", product.getId());
            intent.putExtra("user_id", product.getUser_id());
            intent.putExtra("title", product.getTitle());
            intent.putExtra("description", product.getDescription());
            intent.putExtra("category", product.getCategory());
            intent.putExtra("condition", product.getCondition_product());
            intent.putExtra("type", product.getType());
            intent.putExtra("image", product.getImage());

            startActivity(intent);
        });

        // Bouton Supprimer
        btnSupprimer.setOnClickListener(v -> confirmerSuppression());

        // Bouton Demander
        btnDemander.setOnClickListener(v -> envoyerDemande());
    }

    // Charger les informations du produit
    private void chargerProduit() {

        if (productId == -1) {
            return;
        }

        executor.execute(() -> {

            try {

                String response = HttpHandler.makeServiceCall(
                        URL_GET + "?id=" + productId
                );

                android.util.Log.d(
                        "DETAIL_TEST",
                        "RESPONSE = " + response
                );

                if (response == null || response.trim().isEmpty()) {
                    throw new Exception("Serveur inaccessible");
                }

                JSONObject json = new JSONObject(response);

                if (!json.optBoolean("success", false)) {
                    throw new Exception(
                            json.optString(
                                    "message",
                                    "Produit introuvable"
                            )
                    );
                }

                JSONObject obj = json.getJSONObject("data");

                product = new Product(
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

                runOnUiThread(() -> {

                    // Afficher les informations
                    tvId.setText("ID : " + product.getId());
                    tvTitle.setText(product.getTitle());
                    tvDescription.setText(product.getDescription());
                    tvCategory.setText(
                            "Catégorie : " + product.getCategory()
                    );
                    tvCondition.setText(
                            "État : " + product.getCondition_product()
                    );
                    tvType.setText(
                            "Type : " + product.getType()
                    );
                    tvStatus.setText(
                            "Statut : " + product.getStatus()
                    );

                    // Afficher les boutons selon le rôle
                    if ("demander".equals(role)) {

                        btnDemander.setVisibility(View.VISIBLE);

                    } else if ("proposer".equals(role)) {

                        if (product.getUser_id() == userId) {
                            btnModifier.setVisibility(View.VISIBLE);
                            btnSupprimer.setVisibility(View.VISIBLE);
                        }
                    }
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() ->
                        Toast.makeText(
                                DetailActivity.this,
                                "Erreur : " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // Confirmation de suppression
    private void confirmerSuppression() {

        new AlertDialog.Builder(this)
                .setTitle("Suppression")
                .setMessage("Voulez-vous supprimer ce produit ?")
                .setPositiveButton("Oui", (dialog, which) ->
                        supprimerProduit()
                )
                .setNegativeButton("Non", null)
                .show();
    }

    // Supprimer le produit
    private void supprimerProduit() {

        executor.execute(() -> {

            try {

                String params =
                        "id=" + productId +
                                "&user_id=" + userId;

                String response = HttpHandler.sendPostRequest(
                        URL_DELETE,
                        params
                );

                if (response == null || response.trim().isEmpty()) {
                    throw new Exception("Serveur inaccessible");
                }

                JSONObject json = new JSONObject(response);

                boolean success = json.optBoolean("success", false);

                runOnUiThread(() -> {

                    Toast.makeText(
                            DetailActivity.this,
                            json.optString("message"),
                            Toast.LENGTH_LONG
                    ).show();

                    if (success) {
                        finish();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() ->
                        Toast.makeText(
                                DetailActivity.this,
                                "Erreur : " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show()
                );
            }
        });
    }

    // Envoyer une demande au propriétaire
    private void envoyerDemande() {

        if (product == null) {
            Toast.makeText(
                    this,
                    "Produit non chargé",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        EditText input = new EditText(this);
        input.setHint("Écrire un message au propriétaire...");

        new AlertDialog.Builder(this)
                .setTitle("Demander ce produit")
                .setMessage("Écris un message pour le propriétaire :")
                .setView(input)
                .setPositiveButton("Envoyer", (dialog, which) -> {

                    String message = input.getText().toString().trim();

                    if (message.isEmpty()) {
                        message = "Je souhaite demander ce produit.";
                    }

                    final String finalMessage = message;

                    btnDemander.setEnabled(false);

                    executor.execute(() -> {

                        try {

                            String params =
                                    "product_id=" + productId +
                                            "&requester_id=" + requesterId +
                                            "&message=" + URLEncoder.encode(
                                            finalMessage,
                                            "UTF-8"
                                    );

                            String response = HttpHandler.sendPostRequest(
                                    URL_ADD_REQUEST,
                                    params
                            );

                            if (response == null || response.trim().isEmpty()) {
                                throw new Exception("Serveur inaccessible");
                            }

                            JSONObject json = new JSONObject(response);

                            boolean success =
                                    json.optBoolean("success", false);

                            String messageServeur =
                                    json.optString("message");

                            runOnUiThread(() -> {

                                Toast.makeText(
                                        DetailActivity.this,
                                        messageServeur,
                                        Toast.LENGTH_LONG
                                ).show();

                                if (success) {
                                    btnDemander.setEnabled(false);
                                } else {
                                    btnDemander.setEnabled(true);
                                }
                            });

                        } catch (Exception e) {

                            runOnUiThread(() -> {

                                btnDemander.setEnabled(true);

                                Toast.makeText(
                                        DetailActivity.this,
                                        "Erreur : " + e.getMessage(),
                                        Toast.LENGTH_LONG
                                ).show();
                            });
                        }
                    });

                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (executor != null && !executor.isShutdown()) {
            chargerProduit();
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
