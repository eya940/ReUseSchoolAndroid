package com.example.reuseschoolandroid;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomAdapterProduct extends ArrayAdapter<Product> {

    private final ExecutorService executor =
            Executors.newFixedThreadPool(3);

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private static final String BASE_URL =
            "http://10.231.216.113/reuse_school/";

    public CustomAdapterProduct(Context context,
                                ArrayList<Product> products) {
        super(context, 0, products);
    }

    @Override
    public View getView(int position,
                        View convertView,
                        ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.row_product, parent, false);
        }

        Product product = getItem(position);

        ImageView imgProduct =
                convertView.findViewById(R.id.imgProduct);

        TextView tvTitle =
                convertView.findViewById(R.id.tvTitle);

        TextView tvCategory =
                convertView.findViewById(R.id.tvCategory);

        TextView tvType =
                convertView.findViewById(R.id.tvType);

        if (product != null) {

            tvTitle.setText(product.getTitle());
            tvCategory.setText(product.getCategory());

            String type = product.getType();

            if (type != null && type.equalsIgnoreCase("don")) {
                tvType.setText("🎁 DON");
            } else {
                tvType.setText("🔄 ÉCHANGE");
            }

            // Image par défaut
            imgProduct.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );

            String imageName = product.getImage();

            if (imageName != null
                    && !imageName.trim().isEmpty()
                    && !imageName.equalsIgnoreCase("null")) {

                String imageUrl;

                if (imageName.startsWith("http://")
                        || imageName.startsWith("https://")) {

                    imageUrl = imageName;

                } else if (imageName.startsWith("uploads/")) {

                    imageUrl = BASE_URL + imageName;

                } else {

                    imageUrl = BASE_URL + "uploads/" + imageName;
                }

                chargerImage(imgProduct, imageUrl);
            }
        }

        return convertView;
    }

    private void chargerImage(ImageView imageView, String imageUrl) {

        imageView.setTag(imageUrl);

        executor.execute(() -> {

            Bitmap bitmap = null;
            HttpURLConnection connection = null;

            try {
                URL url = new URL(imageUrl);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestMethod("GET");

                connection.connect();

                if (connection.getResponseCode()
                        == HttpURLConnection.HTTP_OK) {

                    InputStream input =
                            connection.getInputStream();

                    bitmap = BitmapFactory.decodeStream(input);

                    input.close();
                }

            } catch (Exception e) {
                e.printStackTrace();

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

            Bitmap finalBitmap = bitmap;

            handler.post(() -> {

                if (imageUrl.equals(imageView.getTag())) {

                    if (finalBitmap != null) {
                        imageView.setImageBitmap(finalBitmap);
                    } else {
                        imageView.setImageResource(
                                android.R.drawable.ic_menu_gallery
                        );
                    }
                }
            });
        });
    }
}
