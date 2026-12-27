
package com.minimax.aistudio;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    int bg = Color.rgb(16, 16, 25);
    int purple = Color.rgb(139, 92, 246);
    int white = Color.WHITE;

    LinearLayout layout;
    EditText prompt;
    ImageView imagePreview;
    TextView imageStatus;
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
        imagePreview.setVisibility(android.view.View.GONE);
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

        generate.setOnClickListener(v -> {
            String text = prompt.getText().toString().trim();

            if (text.isEmpty()) {
                prompt.setError("Please describe your image");
            } else {
                Toast.makeText(this,
                    "AI connection will be added next.",
                    Toast.LENGTH_LONG).show();
            }
        });

        addHeading("Generated Image");

        TextView preview = new TextView(this);
        preview.setText("Your generated image will appear here.");
        preview.setTextColor(Color.LTGRAY);
        preview.setGravity(Gravity.CENTER);
        preview.setBackgroundColor(Color.rgb(39, 36, 47));
        preview.setHeight(230);
        layout.addView(preview);

        TextView footer = new TextView(this);
        footer.setText("MiniMax AI Studio • Version 1.0");
        footer.setTextColor(Color.GRAY);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 30, 0, 10);
        layout.addView(footer);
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
                imagePreview.setVisibility(android.view.View.VISIBLE);
                imageStatus.setText("✓ Image selected successfully");

                Toast.makeText(this,
                    "Image uploaded successfully!",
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
