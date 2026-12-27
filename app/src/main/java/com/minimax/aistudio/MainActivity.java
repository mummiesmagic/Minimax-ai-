
package com.minimax.aistudio;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;
import org.json.JSONArray;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {

    int bg = Color.rgb(16, 16, 25);
    int purple = Color.rgb(139, 92, 246);
    int white = Color.WHITE;

    String WORKER_URL =
        "https://long-butterfly-8f52.supergirl-513513.workers.dev";

    LinearLayout layout;
    EditText prompt;
    ImageView imagePreview;
    ImageView generatedPreview;
    TextView imageStatus;
    TextView generatedStatus;

    String resolution = "4 MP";
    Uri selectedImageUri = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(22, 28, 22, 28);

        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("✦ MiniMax AI Studio");
        title.setTextSize(27);
        title.setTextColor(white);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Create amazing AI images");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setPadding(0, 8, 0, 25);
        layout.addView(subtitle);

        addHeading("Image Resolution");

        LinearLayout resolutions = new LinearLayout(this);
        resolutions.setOrientation(LinearLayout.HORIZONTAL);

        addResolutionButton(resolutions, "4 MP");
        addResolutionButton(resolutions, "8 MP");
        addResolutionButton(resolutions, "16 MP");

        layout.addView(resolutions);

        addHeading("Upload Picture");

        Button upload = makeButton("＋ Upload Image");
        layout.addView(upload);

        imagePreview = new ImageView(this);
        imagePreview.setVisibility(View.GONE);
        imagePreview.setAdjustViewBounds(true);
        imagePreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imagePreview.setBackgroundColor(Color.rgb(39, 36, 47));

        LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 500
            );

        imageParams.setMargins(0, 15, 0, 5);
        layout.addView(imagePreview, imageParams);

        imageStatus = new TextView(this);
        imageStatus.setText("No image selected");
        imageStatus.setTextColor(Color.LTGRAY);
        imageStatus.setTextSize(13);
        layout.addView(imageStatus);

        upload.setOnClickListener(v -> openGallery());

        addHeading("Describe Your Image");

        prompt = new EditText(this);
        prompt.setHint("Describe the image you want to create...");
        prompt.setHintTextColor(Color.GRAY);
        prompt.setTextColor(white);
        prompt.setTextSize(16);
        prompt.setGravity(Gravity.TOP);
        prompt.setMinLines(5);
        prompt.setPadding(16, 16, 16, 16);
        prompt.setBackgroundColor(Color.rgb(39, 36, 47));
        layout.addView(prompt);

        TextView spacing = new TextView(this);
        spacing.setHeight(20);
        layout.addView(spacing);

        Button generate = makeButton("✦ Generate Image");
        layout.addView(generate);

        addHeading("Generated Image");

        generatedStatus = new TextView(this);
        generatedStatus.setText("Your generated image will appear here.");
        generatedStatus.setTextColor(Color.LTGRAY);
        generatedStatus.setGravity(Gravity.CENTER);
        layout.addView(generatedStatus);

        generatedPreview = new ImageView(this);
        generatedPreview.setAdjustViewBounds(true);
        generatedPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        generatedPreview.setBackgroundColor(Color.rgb(39, 36, 47));

        LinearLayout.LayoutParams generatedParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 500
            );

        generatedParams.setMargins(0, 12, 0, 12);
        layout.addView(generatedPreview, generatedParams);

        generate.setOnClickListener(v -> {
            String text = prompt.getText().toString().trim();

            if (text.isEmpty()) {
                prompt.setError("Please describe your image");
                return;
            }

            generate.setEnabled(false);
            generatedPreview.setImageDrawable(null);
            generatedStatus.setText("Generating image... Please wait.");

            new Thread(() -> {
                try {
                    generateImage(text);

                } catch (Exception e) {
                    runOnUiThread(() -> {
                        generatedStatus.setText(
                            "Error: " + e.getMessage()
                        );
                        generate.setEnabled(true);
                    });
                }
            }).start();

            generate.setTag("busy");
            generate.setText("Generating...");
        });

        TextView footer = new TextView(this);
        footer.setText("MiniMax AI Studio • Version 1.0");
        footer.setTextColor(Color.GRAY);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 30, 0, 10);
        layout.addView(footer);

        generate.setOnClickListener(v -> {
            String text = prompt.getText().toString().trim();

            if (text.isEmpty()) {
                prompt.setError("Please describe your image");
                return;
            }

            generate.setEnabled(false);
            generate.setText("Generating...");
            generatedStatus.setText("Generating image... Please wait.");

            new Thread(() -> {
                try {
                    generateImage(text);
                } catch (Exception e) {
                    runOnUiThread(() -> {
                        generatedStatus.setText(
                            "Error: " + e.getMessage()
                        );
                        generate.setEnabled(true);
                        generate.setText("✦ Generate Image");
                    });
                }
            }).start();
        });
    }

    void generateImage(String text) throws Exception {

        URL url = new URL(WORKER_URL);

        HttpURLConnection connection =
            (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(240000);
        connection.setDoOutput(true);
        connection.setRequestProperty(
            "Content-Type", "application/json"
        );

        JSONObject body = new JSONObject();
        body.put("prompt", text);
        body.put("resolution", resolution);
        body.put("aspect", "auto");

        OutputStream output = connection.getOutputStream();
        output.write(body.toString().getBytes("UTF-8"));
        output.close();

        int statusCode = connection.getResponseCode();

        InputStream responseStream =
            statusCode >= 200 && statusCode < 300
            ? connection.getInputStream()
            : connection.getErrorStream();

        BufferedReader reader = new BufferedReader(
            new InputStreamReader(responseStream)
        );

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        connection.disconnect();

        JSONObject responseJson =
            new JSONObject(response.toString());

        if (statusCode < 200 || statusCode >= 300) {
            throw new Exception(
                responseJson.optString("error", "Server error")
            );
        }

        if (!responseJson.optBoolean("success")) {
            throw new Exception(
                responseJson.optString("error", "Generation failed")
            );
        }

        JSONArray results = responseJson.optJSONArray("result");

        if (results == null || results.length() == 0) {
            throw new Exception("No image received from AI");
        }

        JSONObject imageData = results.getJSONObject(0);

        String imageUrl = imageData.optString("url", "");
        String imagePath = imageData.optString("path", "");

        if (imageUrl.isEmpty() || imageUrl.equals("null")) {
            if (imagePath.isEmpty() || imagePath.equals("null")) {
                throw new Exception("Image URL not found");
            }

            imageUrl =
                "https://minimaxai-minimax-h3-image.hf.space/gradio_api/file="
                + Uri.encode(imagePath, "/");
        }

        URL imageLink = new URL(imageUrl);

        HttpURLConnection imageConnection =
            (HttpURLConnection) imageLink.openConnection();

        imageConnection.setConnectTimeout(30000);
        imageConnection.setReadTimeout(120000);

        InputStream imageStream = imageConnection.getInputStream();

        Bitmap bitmap = BitmapFactory.decodeStream(imageStream);

        imageStream.close();
        imageConnection.disconnect();

        if (bitmap == null) {
            throw new Exception("Unable to load generated image");
        }

        runOnUiThread(() -> {
            generatedPreview.setImageBitmap(bitmap);
            generatedStatus.setText("✓ Image generated successfully!");
            Button button = findGenerateButton();
            if (button != null) {
                button.setEnabled(true);
                button.setText("✦ Generate Image");
            }
        });
    }

    Button findGenerateButton() {
        for (int i = 0; i < layout.getChildCount(); i++) {
            View view = layout.getChildAt(i);

            if (view instanceof Button) {
                Button button = (Button) view;
                if (button.getText().toString().contains("Generate")) {
                    return button;
                }
            }
        }
        return null;
    }

    void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 &&
            resultCode == RESULT_OK &&
            data != null &&
            data.getData() != null) {

            selectedImageUri = data.getData();

            try {
                imagePreview.setImageURI(selectedImageUri);
                imagePreview.setVisibility(View.VISIBLE);
                imageStatus.setText("✓ Image selected successfully");

                Toast.makeText(this,
                    "Image selected successfully!",
                    Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                imageStatus.setText("Unable to display image");
            }
        }
    }

    void addHeading(String text) {
        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextColor(white);
        heading.setTextSize(18);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(0, 22, 0, 12);
        layout.addView(heading);
    }

    Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(white);
        button.setTextSize(15);
        button.setAllCaps(false);

        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(purple)
        );

        return button;
    }

    void addResolutionButton(LinearLayout parent, String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(white);

        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                value.equals(resolution) ? purple :
                Color.rgb(55, 50, 65)
            )
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(0, 55, 1);

        params.setMargins(3, 0, 3, 0);
        parent.addView(button, params);

        button.setOnClickListener(v -> {
            resolution = value;

            for (int i = 0; i < parent.getChildCount(); i++) {
                Button b = (Button) parent.getChildAt(i);

                b.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(
                        b.getText().toString().equals(resolution)
                        ? purple : Color.rgb(55, 50, 65)
                    )
                );
            }

            Toast.makeText(this,
                "Selected: " + resolution,
                Toast.LENGTH_SHORT).show();
        });
    }
}
