package com.oakkaroo.mealmate;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;

import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageView;
import android.text.TextUtils;
import androidx.core.content.ContextCompat;
import android.text.InputType;
import com.oakkaroo.mealmate.R;
import android.app.AlertDialog;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;
import java.util.HashMap;
import java.util.Map;

public class CreateGroceryActivity extends AppCompatActivity {
    private static final String[] CATEGORIES = {"Vegetables", "Fruits", "Dairy", "Proteins", "Grains", "Pantry", "Household"};
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.WHITE);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));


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
        title.setText("Add Grocery Item");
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


        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(32, 32, 32, 32);
        contentLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));


        EditText nameField = new EditText(this);
        nameField.setHint("Name");
        nameField.setTextSize(16);
        nameField.setPadding(40, 32, 40, 32);
        nameField.setTextColor(Color.parseColor("#212121"));
        nameField.setHintTextColor(Color.parseColor("#BDBDBD"));
        nameField.setBackgroundResource(R.drawable.edittext_bg);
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


        final String[] selectedCategory = {null};
        Button categoryButton = new Button(this);
        categoryButton.setText("Select Category");
        categoryButton.setTextColor(Color.parseColor("#212121"));
        categoryButton.setTextSize(16);
        categoryButton.setBackgroundResource(R.drawable.edittext_bg);
        categoryButton.setPadding(40, 32, 40, 32);
        LinearLayout.LayoutParams catBtnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        catBtnParams.setMargins(0, 0, 0, 24);
        categoryButton.setLayoutParams(catBtnParams);
        categoryButton.setAllCaps(false);
        categoryButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Choose Category");
            builder.setItems(CATEGORIES, (dialog, which) -> {
                selectedCategory[0] = CATEGORIES[which];
                categoryButton.setText(CATEGORIES[which]);
            });
            builder.show();
        });
        contentLayout.addView(categoryButton);


        EditText amountField = new EditText(this);
        amountField.setHint("Amount");
        amountField.setTextSize(16);
        amountField.setPadding(40, 32, 40, 32);
        amountField.setTextColor(Color.parseColor("#212121"));
        amountField.setHintTextColor(Color.parseColor("#BDBDBD"));
        amountField.setBackgroundResource(R.drawable.edittext_bg);
        amountField.setSingleLine(true);
        amountField.setInputType(InputType.TYPE_CLASS_TEXT);
        amountField.setHorizontallyScrolling(true);
        amountField.setMaxLines(1);
        amountField.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams amtParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        amtParams.setMargins(0, 0, 0, 24);
        amountField.setLayoutParams(amtParams);
        contentLayout.addView(amountField);

        rootLayout.addView(contentLayout);
        setContentView(rootLayout);


        backArrow.setOnClickListener(v -> finish());


        saveButton.setOnClickListener(v -> {
            String name = nameField.getText().toString().trim();
            String category = selectedCategory[0];
            String amount = amountField.getText().toString().trim();
            if (name.isEmpty()) {
                nameField.setError("Name is required");
                return;
            }
            if (category == null || category.isEmpty()) {
                categoryButton.setError("Category is required");
                return;
            } else {
                categoryButton.setError(null);
            }
            if (amount.isEmpty()) {
                amountField.setError("Amount is required");
                return;
            }
            com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
            String uid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
            Map<String, Object> item = new HashMap<>();
            item.put("name", name);
            item.put("category", category);
            item.put("amount", amount);
            item.put("checked", false);
            db.collection("users").document(uid).collection("grocery").add(item)
              .addOnSuccessListener(ref -> {
                  Toast.makeText(CreateGroceryActivity.this, "Grocery item saved!", Toast.LENGTH_SHORT).show();
                  finish();
              })
              .addOnFailureListener(e -> {
                  Toast.makeText(CreateGroceryActivity.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
              });
        });
    }
} 