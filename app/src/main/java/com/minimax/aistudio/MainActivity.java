
package com.minimax.aistudio;

import android.os.Bundle;
import android.content.Intent;
import android.content.ContentValues;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.net.URL;
import java.net.HttpURLConnection;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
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

    Button textTab;
    Button imageTab;
    Button uploadButton;
    Button generateButton;
    Button downloadButton;
    Button deleteButton;

    String resolution = "4 MP";
    boolean imageMode = false;

    Uri selectedImageUri = null;
    Bitmap generatedBitmap = null;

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

        addHeading("Choose Generation Mode");

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);

        textTab = makeButton("Text to Image");
        imageTab = makeButton("Image to Image");

        LinearLayout.LayoutParams tabParams =
            new LinearLayout.LayoutParams(0, 55, 1);

        tabParams.setMargins(3, 3, 3, 3);

        tabs.addView(textTab, tabParams);
        tabs.addView(imageTab, tabParams);
        layout.addView(tabs);

        textTab.setOnClickListener(v -> setMode(false));
        imageTab.setOnClickListener(v -> setMode(true));

        addHeading("Image Resolution");

        LinearLayout resolutions = new LinearLayout(this);
        resolutions.setOrientation(LinearLayout.HORIZONTAL);

        addResolutionButton(resolutions, "4 MP");
        addResolutionButton(resolutions, "8 MP");
        addResolutionButton(resolutions, "16 MP");

        layout.addView(resolutions);

        addHeading("Upload Picture");

        uploadButton = makeButton("＋ Upload Image");
        layout.addView(uploadButton);

        imagePreview = new ImageView(this);
        imagePreview.setVisibility(View.GONE);
        imagePreview.setAdjustViewBounds(true);
        imagePreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imagePreview.setBackgroundColor(Color.rgb(39, 36, 47));

        LinearLayout.LayoutParams imageParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 400
            );

        imageParams.setMargins(0, 15, 0, 5);
        layout.addView(imagePreview, imageParams);

        imageStatus = new TextView(this);
        imageStatus.setText("No image selected");
        imageStatus.setTextColor(Color.LTGRAY);
        imageStatus.setTextSize(13);
        layout.addView(imageStatus);

        uploadButton.setOnClickListener(v -> openGallery());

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

        generateButton = makeButton("✦ Generate Image");
        layout.addView(generateButton);

        addHeading("Generated Image");

        generatedStatus = new TextView(this);
        generatedStatus.setText(
            "Your generated image will appear here."
        );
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

        downloadButton = makeButton("↓ Download Image");
        downloadButton.setEnabled(false);
        layout.addView(downloadButton);

        deleteButton = makeButton("Delete Preview");
        deleteButton.setEnabled(false);
        layout.addView(deleteButton);

        generateButton.setOnClickListener(v -> startGeneration());

        downloadButton.setOnClickListener(v -> saveGeneratedImage());

        deleteButton.setOnClickListener(v -> clearGeneratedImage());

        TextView footer = new TextView(this);
        footer.setText("MiniMax AI Studio • Version 1.0");
        footer.setTextColor(Color.GRAY);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 30, 0, 10);
        layout.addView(footer);

        setMode(false);
    }

    void setMode(boolean useImage) {
        imageMode = useImage;

        textTab.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                useImage ? Color.rgb(55, 50, 65) : purple
            )
        );

        imageTab.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                useImage ? purple : Color.rgb(55, 50, 65)
            )
        );

        uploadButton.setVisibility(
            useImage ? View.VISIBLE : View.GONE
        );

        imagePreview.setVisibility(
            useImage && selectedImageUri != null
                ? View.VISIBLE : View.GONE
        );

        imageStatus.setVisibility(
            useImage ? View.VISIBLE : View.GONE
        );

        if (useImage) {
            imageStatus.setText(
                selectedImageUri == null
                    ? "Please upload an image"
                    : "✓ Image selected"
            );
        }
    }

    void startGeneration() {
        String text = prompt.getText().toString().trim();

        if (text.isEmpty()) {
            prompt.setError("Please describe your image");
            return;
        }

        if (imageMode && selectedImageUri == null) {
            Toast.makeText(
                this,
                "Please upload an image first",
                Toast.LENGTH_SHORT
            ).show();
            return;
        }

        generateButton.setEnabled(false);
        generateButton.setText("Generating...");
        generatedPreview.setImageDrawable(null);
        generatedBitmap = null;
        downloadButton.setEnabled(false);
        deleteButton.setEnabled(false);
        generatedStatus.setText("Generating image... Please wait.");

        new Thread(() -> {
            try {
                generateImage(text);
            } catch (Exception e) {
                runOnUiThread(() -> {
                    generatedStatus.setText(
                        "Error: " + e.getMessage()
                    );
                    generateButton.setEnabled(true);
                    generateButton.setText("✦ Generate Image");
                });
            }
        }).start();
    }

    void generateImage(String text) throws Exception {

        JSONObject body = new JSONObject();

        body.put("prompt", text);
        body.put("resolution", resolution);
        body.put("aspect", "auto");

        if (imageMode) {
            InputStream selectedStream =
                getContentResolver().openInputStream(selectedImageUri);

            if (selectedStream == null) {
                throw new Exception("Cannot read selected image");
            }

            ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

            byte[] data = new byte[8192];
            int count;

            while ((count = selectedStream.read(data)) != -1) {
                buffer.write(data, 0, count);
            }

            selectedStream.close();

            byte[] imageBytes = buffer.toByteArray();

            if (imageBytes.length > 8 * 1024 * 1024) {
                throw new Exception(
                    "Image is too large. Choose an image under 8 MB."
                );
            }

            String base64 =
                Base64.encodeToString(imageBytes, Base64.NO_WRAP);

            String mime = getContentResolver()
                .getType(selectedImageUri);

            if (mime == null) {
                mime = "image/jpeg";
            }

            body.put("imageBase64", base64);
            body.put("imageMimeType", mime);
            body.put("imageName", "upload.jpg");
        }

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

        OutputStream output = connection.getOutputStream();
        output.write(body.toString().getBytes("UTF-8"));
        output.close();

        int statusCode = connection.getResponseCode();

        InputStream responseStream =
            statusCode >= 200 && statusCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        if (responseStream == null) {
            throw new Exception("Empty server response");
        }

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
                responseJson.optString(
                    "error", "Server error"
                )
            );
        }

        if (!responseJson.optBoolean("success")) {
            throw new Exception(
                responseJson.optString(
                    "error", "Generation failed"
                )
            );
        }

        String imageUrl =
            responseJson.optString("imageUrl", "");

        if (imageUrl.isEmpty() || imageUrl.equals("null")) {
            throw new Exception("Image URL not received");
        }

        URL imageLink = new URL(imageUrl);

        HttpURLConnection imageConnection =
            (HttpURLConnection) imageLink.openConnection();

        imageConnection.setConnectTimeout(30000);
        imageConnection.setReadTimeout(120000);

        InputStream imageStream =
            imageConnection.getInputStream();

        Bitmap bitmap =
            BitmapFactory.decodeStream(imageStream);

        imageStream.close();
        imageConnection.disconnect();

        if (bitmap == null) {
            throw new Exception("Unable to load generated image");
        }

        runOnUiThread(() -> {
            generatedBitmap = bitmap;
            generatedPreview.setImageBitmap(bitmap);
            generatedStatus.setText(
                "✓ Image generated successfully!"
            );
            generateButton.setEnabled(true);
            generateButton.setText("✦ Generate Image");
            downloadButton.setEnabled(true);
            deleteButton.setEnabled(true);
        });
    }

    void saveGeneratedImage() {
        if (generatedBitmap == null) {
            return;
        }

        try {
            String filename =
                "MiniMax_" + System.currentTimeMillis() + ".png";

            ContentValues values = new ContentValues();
            values.put(
                MediaStore.Images.Media.DISPLAY_NAME, filename
            );
            values.put(
                MediaStore.Images.Media.MIME_TYPE, "image/png"
            );

            if (Build.VERSION.SDK_INT >= 29) {
                values.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/MiniMax AI Studio"
                );
                values.put(
                    MediaStore.Images.Media.IS_PENDING, 1
                );
            }

            Uri savedUri = getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            );

            if (savedUri == null) {
                throw new Exception("Could not create image file");
            }

            OutputStream stream =
                getContentResolver().openOutputStream(savedUri);

            if (stream == null) {
                throw new Exception("Could not save image");
            }

            generatedBitmap.compress(
                Bitmap.CompressFormat.PNG, 100, stream
            );

            stream.close();

            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues complete = new ContentValues();
                complete.put(
                    MediaStore.Images.Media.IS_PENDING, 0
                );
                getContentResolver().update(
                    savedUri, complete, null, null
                );
            }

            Toast.makeText(
                this,
                "Image saved to your Gallery!",
                Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Download error: " + e.getMessage(),
                Toast.LENGTH_LONG
            ).show();
        }
    }

    void clearGeneratedImage() {
        generatedBitmap = null;
        generatedPreview.setImageDrawable(null);
        generatedStatus.setText(
            "Your generated image will appear here."
        );
        downloadButton.setEnabled(false);
        deleteButton.setEnabled(false);

        Toast.makeText(
            this,
            "Preview cleared",
            Toast.LENGTH_SHORT
        ).show();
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
                final int flags = data.getFlags()
                    & (Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

                getContentResolver().takePersistableUriPermission(
                    selectedImageUri, flags
                );

                imagePreview.setImageURI(selectedImageUri);
                imagePreview.setVisibility(View.VISIBLE);
                imageStatus.setText("✓ Image selected successfully");

                Toast.makeText(
                    this,
                    "Image selected successfully!",
                    Toast.LENGTH_SHORT
                ).show();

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

    void addResolutionButton(
        LinearLayout parent, String value
    ) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(white);

        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                value.equals(resolution)
                    ? purple : Color.rgb(55, 50, 65)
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

            Toast.makeText(
                this,
                "Selected: " + resolution,
                Toast.LENGTH_SHORT
            ).show();
        });
    }
}
