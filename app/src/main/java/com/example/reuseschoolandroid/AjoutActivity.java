
package com.example.reuseschoolandroid;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AjoutActivity extends AppCompatActivity {

    EditText etTitle, etDescription, etCategory;
    EditText etCondition, etType;

    Button btnAjouter, btnChoisirPhoto;
    ImageView imgProduit;

    Uri imageUri = null;

    ExecutorService executor;

    int USER_ID = 1;

    String URL_ADD =
            "http://10.231.216.113/reuse_school/add_product.php";

    ActivityResultLauncher<String> galleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout);

        // Récupération des champs
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etCategory = findViewById(R.id.etCategory);
        etCondition = findViewById(R.id.etCondition);
        etType = findViewById(R.id.etType);

        btnAjouter = findViewById(R.id.btnAjouter);
        btnChoisirPhoto = findViewById(R.id.btnChoisirPhoto);
        imgProduit = findViewById(R.id.imgProduit);

        executor = Executors.newSingleThreadExecutor();

        // Ouvrir la galerie
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        imageUri = uri;
                        imgProduit.setImageURI(imageUri);
                    }
                }
        );

        btnChoisirPhoto.setOnClickListener(v ->
                galleryLauncher.launch("image/*")
        );

        // Ajouter le produit
        btnAjouter.setOnClickListener(v -> ajouterProduit());
    }

    private void ajouterProduit() {

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String condition = etCondition.getText().toString().trim();
        String type = etType.getText().toString().trim().toLowerCase();

        // Vérification des champs
        if (title.isEmpty() || description.isEmpty()
                || category.isEmpty() || condition.isEmpty()
                || type.isEmpty()) {

            Toast.makeText(this,
                    "Remplir tous les champs",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!type.equals("don") && !type.equals("echange")) {
            Toast.makeText(this,
                    "Type doit être don ou echange",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnAjouter.setEnabled(false);

        Toast.makeText(this,
                "Ajout en cours...",
                Toast.LENGTH_SHORT).show();

        executor.execute(() -> {

            try {

                String response = envoyerProduit(
                        title,
                        description,
                        category,
                        condition,
                        type
                );

                JSONObject json = new JSONObject(response);

                boolean success = json.optBoolean("success", false);

                String message = json.optString(
                        "message",
                        "Réponse inconnue"
                );

                runOnUiThread(() -> {

                    Toast.makeText(
                            AjoutActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();

                    btnAjouter.setEnabled(true);

                    if (success) {
                        finish();
                    }
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {

                    btnAjouter.setEnabled(true);

                    Toast.makeText(
                            AjoutActivity.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    // Envoyer les informations et la photo au serveur
    private String envoyerProduit(
            String title,
            String description,
            String category,
            String condition,
            String type
    ) throws Exception {

        String boundary = "----AndroidBoundary" + UUID.randomUUID();

        HttpURLConnection connection =
                (HttpURLConnection) new URL(URL_ADD).openConnection();

        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);

        connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=" + boundary
        );

        DataOutputStream output =
                new DataOutputStream(connection.getOutputStream());

        // Envoi des champs texte
        ajouterChamp(output, boundary, "user_id",
                String.valueOf(USER_ID));

        ajouterChamp(output, boundary, "title", title);

        ajouterChamp(output, boundary, "description", description);

        ajouterChamp(output, boundary, "category", category);

        ajouterChamp(output, boundary, "condition_product", condition);

        ajouterChamp(output, boundary, "type", type);

        // Envoi de l'image si elle est sélectionnée
        if (imageUri != null) {

            String mimeType = getContentResolver().getType(imageUri);

            if (mimeType == null ||
                    !(mimeType.equals("image/jpeg")
                            || mimeType.equals("image/png")
                            || mimeType.equals("image/webp"))) {

                throw new Exception(
                        "Choisissez une image JPG, PNG ou WEBP"
                );
            }

            String extension;

            if (mimeType.equals("image/png")) {
                extension = "png";
            } else if (mimeType.equals("image/webp")) {
                extension = "webp";
            } else {
                extension = "jpg";
            }

            InputStream input =
                    getContentResolver().openInputStream(imageUri);

            if (input == null) {
                throw new Exception("Impossible de lire l'image");
            }

            ByteArrayOutputStream imageBytes =
                    new ByteArrayOutputStream();

            byte[] buffer = new byte[4096];
            int length;

            while ((length = input.read(buffer)) != -1) {
                imageBytes.write(buffer, 0, length);
            }

            input.close();

            byte[] imageData = imageBytes.toByteArray();

            if (imageData.length > 5 * 1024 * 1024) {
                throw new Exception(
                        "Image trop volumineuse (5 MB maximum)"
                );
            }

            output.writeBytes("--" + boundary + "\r\n");

            output.writeBytes(
                    "Content-Disposition: form-data; " +
                            "name=\"image\"; filename=\"produit." +
                            extension + "\"\r\n"
            );

            output.writeBytes(
                    "Content-Type: " + mimeType + "\r\n\r\n"
            );

            output.write(imageData);
            output.writeBytes("\r\n");
        }

        // Fin de la requête
        output.writeBytes("--" + boundary + "--\r\n");

        output.flush();
        output.close();

        int responseCode = connection.getResponseCode();

        InputStream responseStream;

        if (responseCode >= 200 && responseCode < 300) {
            responseStream = connection.getInputStream();
        } else {
            responseStream = connection.getErrorStream();
        }

        if (responseStream == null) {
            connection.disconnect();
            throw new Exception("Erreur serveur : " + responseCode);
        }

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        responseStream,
                        StandardCharsets.UTF_8
                )
        );

        StringBuilder response = new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        connection.disconnect();

        return response.toString();
    }

    // Ajouter un champ texte dans multipart
    private void ajouterChamp(
            DataOutputStream output,
            String boundary,
            String nom,
            String valeur
    ) throws Exception {

        output.writeBytes("--" + boundary + "\r\n");

        output.writeBytes(
                "Content-Disposition: form-data; name=\"" +
                        nom + "\"\r\n\r\n"
        );

        output.write(valeur.getBytes(StandardCharsets.UTF_8));

        output.writeBytes("\r\n");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executor != null) {
            executor.shutdown();
        }
    }
}
