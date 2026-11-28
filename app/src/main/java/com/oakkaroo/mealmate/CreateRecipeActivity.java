package com.oakkaroo.mealmate;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.graphics.drawable.GradientDrawable;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import android.view.inputmethod.EditorInfo;
import android.widget.HorizontalScrollView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.util.TypedValue;

public class CreateRecipeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#FFFFFF"));
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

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

        ImageView backArrow = new ImageView(this);
        backArrow.setImageResource(R.drawable.ic_back_arrow);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(96, 96);
        backParams.gravity = Gravity.CENTER_VERTICAL;
        backParams.setMargins(24, 0, 0, 0);
        backArrow.setLayoutParams(backParams);
        backArrow.setColorFilter(Color.WHITE);
        topBar.addView(backArrow);

        TextView title = new TextView(this);
        title.setText("Add Recipe");
        title.setTextSize(22);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.gravity = Gravity.CENTER;
        title.setLayoutParams(titleParams);
        topBar.addView(title);

        TextView saveButton = new TextView(this);
        saveButton.setText("SAVE");
        saveButton.setTextColor(Color.WHITE);
        saveButton.setTypeface(Typeface.DEFAULT_BOLD);
        saveButton.setTextSize(16);
        saveButton.setPadding(32, 16, 32, 16);
        saveButton.setClickable(true);
        saveButton.setFocusable(true);
        saveButton.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        saveParams.gravity = Gravity.CENTER_VERTICAL;
        saveParams.setMargins(0, 0, 24, 0);
        saveButton.setLayoutParams(saveParams);
        topBar.addView(saveButton);

        rootLayout.addView(topBar);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(32, 32, 32, 32);
        contentLayout.setGravity(Gravity.TOP);
        contentLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.light_neutral));
        scrollView.addView(contentLayout);

        EditText photoUrlField = new EditText(this);
        photoUrlField.setHint("Paste image URL here");
        photoUrlField.setTextColor(Color.parseColor("#212121"));
        photoUrlField.setHintTextColor(Color.parseColor("#BDBDBD"));
        photoUrlField.setBackgroundResource(R.drawable.modern_input_bg);
        photoUrlField.setHeight(dpToPx(56));
        photoUrlField.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        photoUrlField.setSingleLine(true);
        photoUrlField.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        photoUrlField.setHorizontallyScrolling(true);
        photoUrlField.setMaxLines(1);
        photoUrlField.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        urlParams.setMargins(0, 0, 0, 24);
        photoUrlField.setLayoutParams(urlParams);
        contentLayout.addView(photoUrlField);

        EditText nameField = new EditText(this);
        nameField.setHint("Name. Eg, Beef Stew");
        nameField.setTextColor(Color.parseColor("#212121"));
        nameField.setHintTextColor(Color.parseColor("#BDBDBD"));
        nameField.setBackgroundResource(R.drawable.modern_input_bg);
        nameField.setHeight(dpToPx(56));
        nameField.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        nameField.setSingleLine(true);
        nameField.setInputType(InputType.TYPE_CLASS_TEXT);
        nameField.setHorizontallyScrolling(true);
        nameField.setMaxLines(1);
        nameField.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        nameParams.setMargins(0, 0, 0, 24);
        nameField.setLayoutParams(nameParams);
        contentLayout.addView(nameField);

        EditText descField = new EditText(this);
        descField.setHint("Description. Eg, A hearty stew with beef and veggies");
        descField.setTextColor(Color.parseColor("#212121"));
        descField.setHintTextColor(Color.parseColor("#BDBDBD"));
        descField.setBackgroundResource(R.drawable.modern_input_bg);
        descField.setMinHeight(dpToPx(56));
        descField.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        descField.setSingleLine(false);
        descField.setMaxLines(3);
        descField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        descField.setHorizontallyScrolling(false);
        descField.setEllipsize(null);
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        descParams.setMargins(0, 0, 0, 24);
        descField.setLayoutParams(descParams);
        contentLayout.addView(descField);

        EditText prepTime = new EditText(this);
        prepTime.setHint("Prep Time. Eg, 30 min");
        prepTime.setTextColor(Color.parseColor("#212121"));
        prepTime.setHintTextColor(Color.parseColor("#BDBDBD"));
        prepTime.setBackgroundResource(R.drawable.modern_input_bg);
        prepTime.setHeight(dpToPx(56));
        prepTime.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        prepTime.setSingleLine(true);
        prepTime.setInputType(InputType.TYPE_CLASS_TEXT);
        prepTime.setHorizontallyScrolling(true);
        prepTime.setMaxLines(1);
        prepTime.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams prepParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        prepParams.setMargins(0, 0, 0, 24);
        prepTime.setLayoutParams(prepParams);
        contentLayout.addView(prepTime);

        EditText servingsField = new EditText(this);
        servingsField.setHint("e.g., 4 servings");
        servingsField.setTextColor(Color.parseColor("#212121"));
        servingsField.setHintTextColor(Color.parseColor("#BDBDBD"));
        servingsField.setBackgroundResource(R.drawable.modern_input_bg);
        servingsField.setHeight(dpToPx(56));
        servingsField.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
        servingsField.setSingleLine(true);
        servingsField.setInputType(InputType.TYPE_CLASS_TEXT);
        servingsField.setHorizontallyScrolling(true);
        servingsField.setMaxLines(1);
        servingsField.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams servingsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        servingsParams.setMargins(0, 0, 0, 24);
        servingsField.setLayoutParams(servingsParams);
        contentLayout.addView(servingsField);

        TextView ingredientsLabel = new TextView(this);
        ingredientsLabel.setText("Ingredients");
        ingredientsLabel.setTextColor(Color.parseColor("#212121"));
        ingredientsLabel.setTextSize(18);
        ingredientsLabel.setTypeface(Typeface.DEFAULT_BOLD);
        ingredientsLabel.setPadding(0, 32, 0, 16);
        ingredientsLabel.setGravity(Gravity.CENTER_HORIZONTAL);
        contentLayout.addView(ingredientsLabel);

        LinearLayout ingredientsList = new LinearLayout(this);
        ingredientsList.setOrientation(LinearLayout.VERTICAL);
        ingredientsList.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        contentLayout.addView(ingredientsList);

        Button addIngredientBtn = new Button(this);
        addIngredientBtn.setText("Add Ingredient");
        addIngredientBtn.setBackgroundResource(R.drawable.modern_button_bg);
        addIngredientBtn.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_add_green, 0, 0, 0);
        addIngredientBtn.setCompoundDrawablePadding(dpToPx(16));
        addIngredientBtn.setPadding(dpToPx(32), dpToPx(16), dpToPx(32), dpToPx(16));
        addIngredientBtn.setTextSize(16);
        addIngredientBtn.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams addIngParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addIngParams.setMargins(dpToPx(8), 0, dpToPx(8), 24);
        addIngredientBtn.setLayoutParams(addIngParams);
        contentLayout.addView(addIngredientBtn);

        final String[] categories = {"Vegetables", "Fruits", "Dairy", "Proteins", "Grains", "Pantry", "Household"};

        addIngredientBtn.setOnClickListener(v -> {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.ingredient_card_bg);
            card.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
            card.setElevation(dpToPx(4));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, dpToPx(16));
            card.setLayoutParams(cardParams);
            card.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout amtUnitCatGroup = new LinearLayout(this);
            amtUnitCatGroup.setOrientation(LinearLayout.HORIZONTAL);
            amtUnitCatGroup.setPadding(0, 0, 0, 0);
            amtUnitCatGroup.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(56)));

            EditText amount = new EditText(this);
            amount.setHint("Amt");
            amount.setBackgroundResource(R.drawable.modern_input_bg);
            amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            amount.setPadding(dpToPx(12), dpToPx(14), dpToPx(12), dpToPx(14));
            LinearLayout.LayoutParams amtParams = new LinearLayout.LayoutParams(0, dpToPx(56), 1f);
            amount.setLayoutParams(amtParams);
            amtUnitCatGroup.addView(amount);

            View sep1 = new View(this);
            sep1.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(1), dpToPx(56)));
            sep1.setBackgroundColor(Color.parseColor("#E0E0E0"));
            amtUnitCatGroup.addView(sep1);

            Spinner unitSpinner = new Spinner(this, Spinner.MODE_DROPDOWN);
            unitSpinner.setBackgroundResource(R.drawable.modern_input_bg);
            ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(this, R.array.ingredient_units, android.R.layout.simple_spinner_item);
            unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            unitSpinner.setAdapter(unitAdapter);
            unitSpinner.setPadding(dpToPx(12), dpToPx(14), dpToPx(12), dpToPx(14));
            LinearLayout.LayoutParams unitParams = new LinearLayout.LayoutParams(0, dpToPx(56), 1f);
            unitSpinner.setLayoutParams(unitParams);
            amtUnitCatGroup.addView(unitSpinner);

            View sep2 = new View(this);
            sep2.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(1), dpToPx(56)));
            sep2.setBackgroundColor(Color.parseColor("#E0E0E0"));
            amtUnitCatGroup.addView(sep2);

            Spinner catSpinner = new Spinner(this, Spinner.MODE_DROPDOWN);
            catSpinner.setBackgroundResource(R.drawable.modern_input_bg);
            ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
            catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            catSpinner.setAdapter(catAdapter);
            catSpinner.setPadding(dpToPx(12), dpToPx(14), dpToPx(12), dpToPx(14));
            LinearLayout.LayoutParams catParams = new LinearLayout.LayoutParams(0, dpToPx(56), 1f);
            catSpinner.setLayoutParams(catParams);
            amtUnitCatGroup.addView(catSpinner);
            card.addView(amtUnitCatGroup);

            EditText name = new EditText(this);
            name.setHint("Name");
            name.setBackgroundResource(R.drawable.modern_input_bg);
            name.setPadding(dpToPx(12), dpToPx(14), dpToPx(12), dpToPx(14));
            name.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(56)));
            card.addView(name);

            LinearLayout delRow = new LinearLayout(this);
            delRow.setOrientation(LinearLayout.HORIZONTAL);
            delRow.setGravity(Gravity.END);
            ImageButton deleteBtn = new ImageButton(this);
            deleteBtn.setImageResource(R.drawable.ic_delete_red);
            deleteBtn.setBackgroundColor(Color.TRANSPARENT);
            deleteBtn.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
            LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(dpToPx(48), dpToPx(48));
            delParams.gravity = Gravity.CENTER_VERTICAL;
            delParams.setMargins(dpToPx(12), 0, 0, 0);
            deleteBtn.setLayoutParams(delParams);
            deleteBtn.setOnClickListener(delV -> ingredientsList.removeView(card));
            delRow.addView(deleteBtn);
            card.addView(delRow);
            ingredientsList.addView(card);
        });

        TextView instructionsLabel = new TextView(this);
        instructionsLabel.setText("Instructions");
        instructionsLabel.setTextColor(Color.parseColor("#212121"));
        instructionsLabel.setTextSize(18);
        instructionsLabel.setTypeface(Typeface.DEFAULT_BOLD);
        instructionsLabel.setPadding(0, 32, 0, 16);
        instructionsLabel.setGravity(Gravity.CENTER_HORIZONTAL);
        contentLayout.addView(instructionsLabel);

        LinearLayout instructionsList = new LinearLayout(this);
        instructionsList.setOrientation(LinearLayout.VERTICAL);
        instructionsList.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        contentLayout.addView(instructionsList);

        Button addInstructionBtn = new Button(this);
        addInstructionBtn.setText("Add Instruction");
        addInstructionBtn.setBackgroundResource(R.drawable.modern_button_bg);
        addInstructionBtn.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_add_green, 0, 0, 0);
        addInstructionBtn.setCompoundDrawablePadding(dpToPx(16));
        addInstructionBtn.setPadding(dpToPx(32), dpToPx(16), dpToPx(32), dpToPx(16));
        addInstructionBtn.setTextSize(16);
        addInstructionBtn.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams addInstParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        addInstParams.setMargins(dpToPx(8), 0, dpToPx(8), 24);
        addInstructionBtn.setLayoutParams(addInstParams);
        contentLayout.addView(addInstructionBtn);

        addInstructionBtn.setOnClickListener(v -> {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(56));
            rowParams.setMargins(0, 0, 0, dpToPx(16));
            row.setLayoutParams(rowParams);

            EditText desc = new EditText(this);
            desc.setHint("Step description");
            desc.setBackgroundResource(R.drawable.modern_input_bg);
            desc.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
            desc.setMinHeight(dpToPx(56));
            desc.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
            row.addView(desc);

            ImageButton deleteBtn = new ImageButton(this);
            deleteBtn.setImageResource(R.drawable.ic_delete_red);
            deleteBtn.setBackgroundColor(Color.TRANSPARENT);
            deleteBtn.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));
            LinearLayout.LayoutParams delParams = new LinearLayout.LayoutParams(dpToPx(48), dpToPx(48));
            delParams.gravity = Gravity.CENTER_VERTICAL;
            delParams.setMargins(dpToPx(12), 0, 0, 0);
            deleteBtn.setLayoutParams(delParams);
            deleteBtn.setOnClickListener(delV -> instructionsList.removeView(row));
            row.addView(deleteBtn);
            instructionsList.addView(row);
        });

        rootLayout.addView(scrollView);
        setContentView(rootLayout);

        backArrow.setOnClickListener(v -> finish());

        saveButton.setOnClickListener(v -> {
            String name = nameField.getText().toString().trim();
            String desc = descField.getText().toString().trim();
            String prep = prepTime.getText().toString().trim();
            String photoUrl = photoUrlField.getText().toString().trim();
            String servings = servingsField.getText().toString().trim();
            if (name.isEmpty()) {
                nameField.setError("Recipe name is required");
                return;
            }
            if (desc.isEmpty()) {
                descField.setError("Description is required");
                return;
            }
            if (prep.isEmpty()) {
                prepTime.setError("Prep time is required");
                return;
            }
            if (photoUrl.isEmpty()) {
                photoUrlField.setError("Photo URL is required");
                return;
            }
            if (servings.isEmpty()) {
                servingsField.setError("Servings is required");
                return;
            }

            java.util.List<Map<String, Object>> ingredients = new java.util.ArrayList<>();
            for (int i = 0; i < ingredientsList.getChildCount(); i++) {
                LinearLayout card = (LinearLayout) ingredientsList.getChildAt(i);

                LinearLayout amtUnitGroup = (LinearLayout) card.getChildAt(0);
                EditText amountEt = (EditText) amtUnitGroup.getChildAt(0);
                Spinner unitSpinner = (Spinner) amtUnitGroup.getChildAt(2);
                Spinner catSpinner = (Spinner) amtUnitGroup.getChildAt(4);
                EditText nameEt = (EditText) card.getChildAt(1);
                String amount = amountEt.getText().toString().trim();
                String unit = unitSpinner.getSelectedItem().toString();
                String ingredientName = nameEt.getText().toString().trim();
                String category = catSpinner.getSelectedItem().toString();
                if (!amount.isEmpty() || !ingredientName.isEmpty()) {
                    Map<String, Object> ing = new HashMap<>();
                    ing.put("amount", amount);
                    ing.put("unit", unit);
                    ing.put("name", ingredientName);
                    ing.put("category", category);
                    ing.put("orderIndex", i);
                    ingredients.add(ing);
                }
            }

            java.util.List<Map<String, Object>> instructions = new java.util.ArrayList<>();
            for (int i = 0; i < instructionsList.getChildCount(); i++) {
                LinearLayout row = (LinearLayout) instructionsList.getChildAt(i);
                EditText descEt = (EditText) row.getChildAt(0);
                String stepDesc = descEt.getText().toString().trim();
                if (!stepDesc.isEmpty()) {
                    Map<String, Object> inst = new HashMap<>();
                    inst.put("orderIndex", i);
                    inst.put("textDescription", stepDesc);
                    instructions.add(inst);
                }
            }

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            Map<String, Object> recipe = new HashMap<>();
            recipe.put("name", name);
            recipe.put("description", desc);
            recipe.put("prepTime", prep);
            recipe.put("photoUrl", photoUrl);
            recipe.put("servings", servings);
            recipe.put("userId", uid);

            android.content.Intent intent = getIntent();
            boolean isEditMode = intent.getBooleanExtra("isEditMode", false);
            String recipeId = intent.getStringExtra("RECIPE_ID");
            String userId = intent.getStringExtra("USER_ID");

            if (isEditMode && recipeId != null && userId != null) {

                db.collection("users").document(userId)
                  .collection("recipes").document(recipeId)
                  .set(recipe)
                  .addOnSuccessListener(aVoid -> {

                      db.collection("users").document(userId)
                        .collection("recipes").document(recipeId)
                        .collection("ingredients").get()
                        .addOnSuccessListener(snapshot -> {
                            for (com.google.firebase.firestore.QueryDocumentSnapshot doc : snapshot) {
                                doc.getReference().delete();
                            }
                            for (Map<String, Object> ing : ingredients) {
                                db.collection("users").document(userId)
                                  .collection("recipes").document(recipeId)
                                  .collection("ingredients").add(ing);
                            }
                        });
                      db.collection("users").document(userId)
                        .collection("recipes").document(recipeId)
                        .collection("instructions").get()
                        .addOnSuccessListener(snapshot -> {
                            for (com.google.firebase.firestore.QueryDocumentSnapshot doc : snapshot) {
                                doc.getReference().delete();
                            }
                            for (Map<String, Object> inst : instructions) {
                                db.collection("users").document(userId)
                                  .collection("recipes").document(recipeId)
                                  .collection("instructions").add(inst);
                            }
                        });
                      Toast.makeText(this, "Recipe updated!", Toast.LENGTH_SHORT).show();
                      setResult(RESULT_OK);
                      finish();
                  })
                  .addOnFailureListener(e -> {
                      Toast.makeText(this, "Failed to update recipe: " + e.getMessage(), Toast.LENGTH_LONG).show();
                  });
            } else {

                db.collection("users").document(uid)
                  .collection("recipes")
                  .add(recipe)
                  .addOnSuccessListener(documentReference -> {
                      for (Map<String, Object> ing : ingredients) {
                          documentReference.collection("ingredients").add(ing);
                      }

                      for (Map<String, Object> inst : instructions) {
                          documentReference.collection("instructions").add(inst);
                      }
                      Toast.makeText(this, "Recipe saved!", Toast.LENGTH_SHORT).show();
                      finish();
                  })
                  .addOnFailureListener(e -> {
                      Toast.makeText(this, "Failed to save recipe: " + e.getMessage(), Toast.LENGTH_LONG).show();
                  });
            }
        });

        nameField.setHint("Name. Eg, Beef Stew");
        descField.setHint("Description. Eg, A hearty stew with beef and veggies");
        prepTime.setHint("Prep Time. Eg, 30 min");

        android.content.Intent intent = getIntent();
        boolean isEditMode = intent.getBooleanExtra("isEditMode", false);
        String recipeId = intent.getStringExtra("RECIPE_ID");
        String userId = intent.getStringExtra("USER_ID");
        if (isEditMode && recipeId != null && userId != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(userId).collection("recipes").document(recipeId).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        String desc = doc.getString("description");
                        String prep = doc.getString("prepTime");
                        String photoUrl = doc.getString("photoUrl");
                        String servings = doc.getString("servings");
                        if (name != null) nameField.setText(name);
                        if (desc != null) descField.setText(desc);
                        if (prep != null) prepTime.setText(prep);
                        if (photoUrl != null) photoUrlField.setText(photoUrl);
                        if (servings != null) servingsField.setText(servings);
                    }
                });

            db.collection("users").document(userId).collection("recipes").document(recipeId).collection("ingredients")
                .orderBy("orderIndex")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    ingredientsList.removeAllViews();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        addIngredientBtn.performClick();
                        LinearLayout card = (LinearLayout) ingredientsList.getChildAt(ingredientsList.getChildCount() - 1);
                        LinearLayout amtUnitGroup = (LinearLayout) card.getChildAt(0);
                        EditText amountEt = (EditText) amtUnitGroup.getChildAt(0);
                        Spinner unitSpinner = (Spinner) amtUnitGroup.getChildAt(2);
                        Spinner catSpinner = (Spinner) amtUnitGroup.getChildAt(4);
                        EditText nameEt = (EditText) card.getChildAt(1);
                        String amount = doc.getString("amount");
                        String unit = doc.getString("unit");
                        String ingName = doc.getString("name");
                        String category = doc.getString("category");
                        if (amount != null) amountEt.setText(amount);
                        if (unit != null) {
                            ArrayAdapter unitAdapter = (ArrayAdapter) unitSpinner.getAdapter();
                            int pos = unitAdapter.getPosition(unit);
                            if (pos >= 0) unitSpinner.setSelection(pos);
                        }
                        if (ingName != null) nameEt.setText(ingName);
                        if (category != null) {
                            ArrayAdapter catAdapter = (ArrayAdapter) catSpinner.getAdapter();
                            int pos = catAdapter.getPosition(category);
                            if (pos >= 0) catSpinner.setSelection(pos);
                        }
                    }
                });

            db.collection("users").document(userId).collection("recipes").document(recipeId).collection("instructions")
                .orderBy("orderIndex")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    instructionsList.removeAllViews();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        addInstructionBtn.performClick();
                        LinearLayout row = (LinearLayout) instructionsList.getChildAt(instructionsList.getChildCount() - 1);
                        EditText descEt = (EditText) row.getChildAt(0);
                        String stepDesc = doc.getString("textDescription");
                        if (stepDesc != null) descEt.setText(stepDesc);
                    }
                });
        }
    }

    private GradientDrawable createRoundedButtonDrawable(String colorHex) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(colorHex));
        drawable.setCornerRadius(32f);
        return drawable;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
} 