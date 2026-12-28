
package com.example.reuseschoolandroid;

import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ModifierActivity extends AppCompatActivity {

    EditText etTitle, etDescription, etCategory;
    EditText etCondition, etType;

    ImageView imgProduit;
    Button btnChoisirPhoto, btnModifier;

    ExecutorService executor;

    int id;
    int userId;

    Uri imageUri;
    String ancienneImage = "";

    String BASE_URL =
            "http://10.231.216.113/reuse_school/";

    String URL_UPDATE =
            BASE_URL + "update_product.php";

    Handler handler = new Handler(Looper.getMainLooper());

    ActivityResultLauncher<String> galleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modifier);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etCategory = findViewById(R.id.etCategory);
        etCondition = findViewById(R.id.etCondition);
        etType = findViewById(R.id.etType);

        imgProduit = findViewById(R.id.imgProduit);
        btnChoisirPhoto = findViewById(R.id.btnChoisirPhoto);
        btnModifier = findViewById(R.id.btnModifier);

        executor = Executors.newSingleThreadExecutor();

        // Sélectionner une photo depuis la galerie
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

        id = getIntent().getIntExtra("id", -1);
        userId = getIntent().getIntExtra("user_id", 1);

        if (id == -1) {
            Toast.makeText(this,
                    "ID produit invalide",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etTitle.setText(getIntent().getStringExtra("title"));
        etDescription.setText(getIntent().getStringExtra("description"));
        etCategory.setText(getIntent().getStringExtra("category"));
        etCondition.setText(getIntent().getStringExtra("condition"));
        etType.setText(getIntent().getStringExtra("type"));

        // Récupérer l'ancienne image
        ancienneImage = getIntent().getStringExtra("image");

        if (ancienneImage != null && !ancienneImage.isEmpty()
                && !ancienneImage.equalsIgnoreCase("null")) {
            chargerAncienneImage(ancienneImage);
        }

        btnModifier.setOnClickListener(v -> modifierProduit());
    }

    private void chargerAncienneImage(String imageName) {

        String imageUrl;

        if (imageName.startsWith("http://")
                || imageName.startsWith("https://")) {

            imageUrl = imageName;

        } else if (imageName.startsWith("uploads/")) {

            imageUrl = BASE_URL + imageName;

        } else {

            imageUrl = BASE_URL + "uploads/" + imageName;
        }

        executor.execute(() -> {

            Bitmap bitmap = null;
            HttpURLConnection connection = null;

            try {
                URL url = new URL(imageUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                InputStream input = connection.getInputStream();
                bitmap = BitmapFactory.decodeStream(input);
                input.close();

            } catch (Exception e) {
                e.printStackTrace();

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

            Bitmap finalBitmap = bitmap;

            handler.post(() -> {
                if (finalBitmap != null && imageUri == null) {
                    imgProduit.setImageBitmap(finalBitmap);
                }
            });
        });
    }

    private void modifierProduit() {

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String condition = etCondition.getText().toString().trim();
        String type = etType.getText().toString().trim().toLowerCase();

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

        btnModifier.setEnabled(false);

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                String boundary = "----AndroidBoundary" + UUID.randomUUID();

                URL url = new URL(URL_UPDATE);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);

                connection.setRequestProperty(
                        "Content-Type",
                        "multipart/form-data; boundary=" + boundary
                );

                OutputStream output = connection.getOutputStream();
                DataOutputStream data = new DataOutputStream(output);

                ajouterChamp(data, boundary, "id", String.valueOf(id));
                ajouterChamp(data, boundary, "user_id", String.valueOf(userId));
                ajouterChamp(data, boundary, "title", title);
                ajouterChamp(data, boundary, "description", description);
                ajouterChamp(data, boundary, "category", category);
                ajouterChamp(data, boundary, "condition_product", condition);
                ajouterChamp(data, boundary, "type", type);

                // Envoyer une nouvelle image seulement si elle est sélectionnée
                if (imageUri != null) {

                    String mimeType = getContentResolver()
                            .getType(imageUri);

                    if (mimeType == null) {
                        mimeType = "image/jpeg";
                    }

                    if (!mimeType.equals("image/jpeg")
                            && !mimeType.equals("image/png")
                            && !mimeType.equals("image/webp")) {
                        throw new Exception(
                                "Format accepté : JPG, PNG ou WEBP"
                        );
                    }

                    InputStream input = getContentResolver()
                            .openInputStream(imageUri);

                    if (input == null) {
                        throw new Exception("Impossible de lire l'image");
                    }

                    ByteArrayOutputStream buffer =
                            new ByteArrayOutputStream();

                    byte[] bytes = new byte[4096];
                    int count;

                    while ((count = input.read(bytes)) != -1) {
                        buffer.write(bytes, 0, count);
                    }

                    input.close();

                    byte[] imageBytes = buffer.toByteArray();

                    if (imageBytes.length > 5 * 1024 * 1024) {
                        throw new Exception(
                                "Image trop grande (maximum 5 Mo)"
                        );
                    }

                    String extension = "jpg";

                    if (mimeType.equals("image/png")) {
                        extension = "png";
                    } else if (mimeType.equals("image/webp")) {
                        extension = "webp";
                    }

                    data.writeBytes("--" + boundary + "\r\n");
                    data.writeBytes(
                            "Content-Disposition: form-data; name=\"image\"; filename=\"photo."
                                    + extension + "\"\r\n"
                    );
                    data.writeBytes(
                            "Content-Type: " + mimeType + "\r\n\r\n"
                    );

                    data.write(imageBytes);
                    data.writeBytes("\r\n");
                }

                data.writeBytes("--" + boundary + "--\r\n");
                data.flush();
                data.close();

                int responseCode = connection.getResponseCode();

                InputStream responseStream;

                if (responseCode >= 200 && responseCode < 300) {
                    responseStream = connection.getInputStream();
                } else {
                    responseStream = connection.getErrorStream();
                }

                if (responseStream == null) {
                    throw new Exception("Erreur serveur : " + responseCode);
                }

                ByteArrayOutputStream responseBuffer =
                        new ByteArrayOutputStream();

                byte[] responseBytes = new byte[4096];
                int responseLength;

                while ((responseLength =
                        responseStream.read(responseBytes)) != -1) {
                    responseBuffer.write(responseBytes, 0, responseLength);
                }

                responseStream.close();

                String response = responseBuffer.toString("UTF-8");

                JSONObject json = new JSONObject(response);

                boolean success = json.optBoolean("success", false);
                String message = json.optString(
                        "message",
                        "Réponse inconnue"
                );

                runOnUiThread(() -> {

                    Toast.makeText(
                            ModifierActivity.this,
                            message,
                            Toast.LENGTH_LONG
                    ).show();

                    if (success) {
                        finish();
                    } else {
                        btnModifier.setEnabled(true);
                    }
                });

            } catch (Exception e) {

                e.printStackTrace();

                runOnUiThread(() -> {
                    btnModifier.setEnabled(true);

                    Toast.makeText(
                            ModifierActivity.this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });
    }

    private void ajouterChamp(DataOutputStream data,
                              String boundary,
                              String nom,
                              String valeur) throws Exception {

        data.writeBytes("--" + boundary + "\r\n");
        data.writeBytes(
                "Content-Disposition: form-data; name=\""
                        + nom + "\"\r\n\r\n"
        );
        data.write(valeur.getBytes("UTF-8"));
        data.writeBytes("\r\n");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (executor != null) {
            executor.shutdown();
        }
    }
}
