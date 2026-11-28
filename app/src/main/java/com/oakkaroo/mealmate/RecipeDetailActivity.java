package com.oakkaroo.mealmate;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.squareup.picasso.Picasso;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import java.util.HashMap;
import java.util.Map;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.content.Intent;

public class RecipeDetailActivity extends AppCompatActivity {
    private ActivityResultLauncher<android.content.Intent> editRecipeLauncher;
    private FirebaseFirestore db;
    private TextView title;
    private TextView recipeName;
    private ImageView recipeImage;
    private TextView prepInfo;
    private LinearLayout ingredientsCard;
    private LinearLayout instructionsCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String recipeId = getIntent().getStringExtra("RECIPE_ID");
        String userId = getIntent().getStringExtra("USER_ID");

        // Root layout
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.WHITE);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        // Top App Bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#212121"));
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setElevation(16f);
        int topBarVerticalPadding = 96;
        topBar.setPadding(0, topBarVerticalPadding, 0, 32);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        topBar.setLayoutParams(topBarParams);

        // Back arrow
        ImageView backArrow = new ImageView(this);
        backArrow.setImageResource(R.drawable.ic_back_arrow);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(96, 96);
        backParams.gravity = Gravity.CENTER_VERTICAL;
        backParams.setMargins(24, 0, 0, 0);
        backArrow.setLayoutParams(backParams);
        backArrow.setColorFilter(Color.WHITE);
        backArrow.setOnClickListener(v -> finish());
        topBar.addView(backArrow);

        // Centered Recipe Name (truncated if too long)
        title = new TextView(this);
        String recipeNameStr = "Beef Stew with Vegetables and Herbs";
        title.setText(recipeNameStr);
        title.setTextSize(20);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.gravity = Gravity.CENTER;
        title.setLayoutParams(titleParams);
        topBar.addView(title);

        // Edit icon (pencil)
        ImageView editIcon = new ImageView(this);
        editIcon.setImageResource(R.drawable.ic_edit); // You need to add this drawable
        LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(96, 96);
        editParams.gravity = Gravity.CENTER_VERTICAL;
        editParams.setMargins(0, 0, 24, 0);
        editIcon.setLayoutParams(editParams);
        editIcon.setColorFilter(Color.WHITE);
        editRecipeLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent intent = new Intent(RecipeDetailActivity.this, MainActivity.class);
                    intent.putExtra("SHOW_RECIPES_TAB", true);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivity(intent);
                    finish();
                }
            }
        );
        editIcon.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(RecipeDetailActivity.this, CreateRecipeActivity.class);
            intent.putExtra("RECIPE_ID", recipeId);
            intent.putExtra("USER_ID", userId);
            intent.putExtra("isEditMode", true);
            editRecipeLauncher.launch(intent);
        });
        topBar.addView(editIcon);

        rootLayout.addView(topBar);

        // Main scrollable content
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(0, 0, 0, 0);
        contentLayout.setBackgroundColor(Color.WHITE);
        scrollView.addView(contentLayout);

        // Large Recipe Image
        recipeImage = new ImageView(this);
        recipeImage.setImageResource(R.drawable.beef_stew); // Example image
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 600);
        recipeImage.setLayoutParams(imageParams);
        recipeImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        contentLayout.addView(recipeImage);

        // Card: Recipe Name & Prep Info
        LinearLayout nameCard = new LinearLayout(this);
        nameCard.setOrientation(LinearLayout.VERTICAL);
        nameCard.setPadding(32, 32, 32, 24);
        LinearLayout.LayoutParams nameCardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nameCardParams.setMargins(32, -80, 32, 24); // Overlap image slightly
        nameCard.setLayoutParams(nameCardParams);
        nameCard.setBackground(createCardBg());
        nameCard.setElevation(8f);

        recipeName = new TextView(this);
        recipeName.setText(recipeNameStr);
        recipeName.setTextSize(24);
        recipeName.setTypeface(Typeface.DEFAULT_BOLD);
        recipeName.setTextColor(Color.parseColor("#212121"));
        recipeName.setPadding(0, 0, 0, 8);
        nameCard.addView(recipeName);

        prepInfo = new TextView(this);
        prepInfo.setText("Prep: 30 min | Serves: 4");
        prepInfo.setTextSize(16);
        prepInfo.setTextColor(Color.parseColor("#212121"));
        prepInfo.setPadding(0, 0, 0, 0);
        nameCard.addView(prepInfo);

        contentLayout.addView(nameCard);

        // Card: Ingredients
        ingredientsCard = new LinearLayout(this);
        ingredientsCard.setOrientation(LinearLayout.VERTICAL);
        ingredientsCard.setPadding(32, 32, 32, 24);
        LinearLayout.LayoutParams ingredientsCardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        ingredientsCardParams.setMargins(32, 0, 32, 24);
        ingredientsCard.setLayoutParams(ingredientsCardParams);
        ingredientsCard.setBackground(createCardBg());
        ingredientsCard.setElevation(8f);

        TextView ingredientsTitle = new TextView(this);
        ingredientsTitle.setText("Ingredients");
        ingredientsTitle.setTextSize(18);
        ingredientsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        ingredientsTitle.setTextColor(Color.parseColor("#212121"));
        ingredientsTitle.setPadding(0, 0, 0, 16);
        ingredientsCard.addView(ingredientsTitle);

        String[] ingredients = {"2 cups Flour", "1 lb Beef", "2 Carrots", "1 Onion", "2 cups Broth", "Salt & Pepper"};
        for (String ingredient : ingredients) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView bullet = new TextView(this);
            bullet.setText("\u2022");
            bullet.setTextSize(18);
            bullet.setTextColor(Color.parseColor("#388E3C")); // Accent green bullet
            bullet.setPadding(0, 0, 16, 0);
            row.addView(bullet);
            TextView item = new TextView(this);
            item.setText(ingredient);
            item.setTextSize(16);
            item.setTextColor(Color.parseColor("#212121"));
            row.addView(item);
            ingredientsCard.addView(row);
        }

        // Add to Weekly Plan button
        TextView addToPlan = new TextView(this);
        addToPlan.setText("+ Add to Weekly Plan");
        addToPlan.setTextColor(Color.WHITE);
        addToPlan.setTextSize(16);
        addToPlan.setTypeface(Typeface.DEFAULT_BOLD);
        addToPlan.setGravity(Gravity.CENTER);
        addToPlan.setBackground(createRoundedButtonDrawable("#66BB6A"));
        addToPlan.setPadding(0, 32, 0, 32);
        addToPlan.setClickable(true);
        LinearLayout.LayoutParams addToPlanParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addToPlanParams.setMargins(0, 32, 0, 0);
        addToPlan.setLayoutParams(addToPlanParams);
        ingredientsCard.addView(addToPlan);

        contentLayout.addView(ingredientsCard);

        // Card: Instructions
        instructionsCard = new LinearLayout(this);
        instructionsCard.setOrientation(LinearLayout.VERTICAL);
        instructionsCard.setPadding(32, 32, 32, 24);
        LinearLayout.LayoutParams instructionsCardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        instructionsCardParams.setMargins(32, 0, 32, 32);
        instructionsCard.setLayoutParams(instructionsCardParams);
        instructionsCard.setBackground(createCardBg());
        instructionsCard.setElevation(8f);

        TextView instructionsTitle = new TextView(this);
        instructionsTitle.setText("Instructions");
        instructionsTitle.setTextSize(18);
        instructionsTitle.setTypeface(Typeface.DEFAULT_BOLD);
        instructionsTitle.setTextColor(Color.parseColor("#212121"));
        instructionsTitle.setPadding(0, 0, 0, 16);
        instructionsCard.addView(instructionsTitle);

        String[] steps = {
                "Chop all vegetables.",
                "Brown the beef in a large pot.",
                "Add vegetables and cook for 5 minutes.",
                "Pour in broth, season, and simmer for 1 hour.",
                "Serve hot."
        };
        for (int i = 0; i < steps.length; i++) {
            TextView step = new TextView(this);
            step.setText((i + 1) + ". " + steps[i]);
            step.setTextSize(16);
            step.setTextColor(Color.parseColor("#212121"));
            step.setPadding(0, 0, 0, 8);
            instructionsCard.addView(step);
        }

        contentLayout.addView(instructionsCard);

        rootLayout.addView(scrollView);
        setContentView(rootLayout);
        // Get recipe ID from intent
        if (recipeId == null || userId == null) {
            Toast.makeText(this, "Recipe not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        // Fetch recipe from Firestore
        loadRecipeData(recipeId, userId);
    }

    private void loadRecipeData(String recipeId, String userId) {
        db = FirebaseFirestore.getInstance();
        // Fetch recipe
        db.collection("users").document(userId).collection("recipes").document(recipeId).get()
            .addOnSuccessListener(doc -> {
                if (!doc.exists()) {
                    Toast.makeText(this, "Recipe not found.", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }
                String name = doc.getString("name");
                String photoUrl = doc.getString("photoUrl");
                String prepTime = doc.getString("prepTime");
                String servings = doc.getString("servings");
                // Set UI fields
                title.setText(name != null ? name : "Recipe");
                recipeName.setText(name != null ? name : "Recipe");
                if (photoUrl != null && !photoUrl.isEmpty()) {
                    Picasso.get().load(photoUrl).placeholder(R.drawable.recipe_placeholder).into(recipeImage);
                } else {
                    recipeImage.setImageResource(R.drawable.recipe_placeholder);
                }
                String prepInfoStr = "";
                if (prepTime != null && !prepTime.isEmpty()) prepInfoStr += "Prep: " + prepTime;
                if (servings != null && !servings.isEmpty()) {
                    if (!prepInfoStr.isEmpty()) prepInfoStr += " | ";
                    prepInfoStr += "Serves: " + servings;
                }
                prepInfo.setText(prepInfoStr);
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to load recipe: " + e.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            });
        // Fetch ingredients
        db.collection("users").document(userId).collection("recipes").document(recipeId).collection("ingredients")
            .orderBy("orderIndex")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                ingredientsCard.removeViews(1, ingredientsCard.getChildCount() - 1); // Remove old rows/buttons
                for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                    String amount = doc.getString("amount");
                    String unit = doc.getString("unit");
                    String name = doc.getString("name");
                    StringBuilder ingredientText = new StringBuilder();
                    if (amount != null && !amount.isEmpty()) ingredientText.append(amount).append(" ");
                    if (unit != null && !unit.isEmpty()) ingredientText.append(unit).append(" ");
                    if (name != null && !name.isEmpty()) ingredientText.append(name);
                    if (ingredientText.length() > 0) {
                        LinearLayout row = new LinearLayout(this);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);
                        TextView bullet = new TextView(this);
                        bullet.setText("\u2022");
                        bullet.setTextSize(18);
                        bullet.setTextColor(Color.parseColor("#388E3C"));
                        bullet.setPadding(0, 0, 16, 0);
                        row.addView(bullet);
                        TextView item = new TextView(this);
                        item.setText(ingredientText.toString().trim());
                        item.setTextSize(16);
                        item.setTextColor(Color.parseColor("#212121"));
                        row.addView(item);
                        ingredientsCard.addView(row);
                    }
                }
            });
        // Fetch instructions
        db.collection("users").document(userId).collection("recipes").document(recipeId).collection("instructions")
            .orderBy("orderIndex")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                instructionsCard.removeViews(1, instructionsCard.getChildCount() - 1); // Remove old steps
                int i = 1;
                for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                    String desc = doc.getString("textDescription");
                    if (desc != null && !desc.isEmpty()) {
                        TextView step = new TextView(this);
                        step.setText(i + ". " + desc);
                        step.setTextSize(16);
                        step.setTextColor(Color.parseColor("#212121"));
                        step.setPadding(0, 0, 0, 8);
                        instructionsCard.addView(step);
                        i++;
                    }
                }
            });
    }

    private android.graphics.drawable.GradientDrawable createCardBg() {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(Color.WHITE);
        drawable.setCornerRadius(32f);
        drawable.setAlpha(255);
        drawable.setStroke(1, Color.parseColor("#E0E0E0"));
        return drawable;
    }

    private android.graphics.drawable.GradientDrawable createRoundedButtonDrawable(String colorHex) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(Color.parseColor(colorHex));
        drawable.setCornerRadius(32f);
        return drawable;
    }
} 