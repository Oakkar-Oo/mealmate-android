package com.oakkaroo.mealmate;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.squareup.picasso.Picasso;
import android.widget.Toast;
import java.util.HashMap;
import java.util.Map;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;

public class MyRecipesFragment extends Fragment {
    private LinearLayout recipesList;
    private java.util.List<com.google.firebase.firestore.QueryDocumentSnapshot> allRecipeDocs = new java.util.ArrayList<>();
    private String uid;
    private com.google.firebase.firestore.FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        android.content.Context context = getContext();
        LinearLayout rootLayout = new LinearLayout(context);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.WHITE);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        // Top navigation bar (modernized)
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(getResources().getColor(R.color.dark_neutral));
        int topBarVerticalPadding = 96;
        topBar.setPadding(0, topBarVerticalPadding, 0, 32);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setElevation(12f);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        topBar.setLayoutParams(topBarParams);
        View leftSpace = new View(context);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(96, 96);
        leftParams.setMargins(32, 0, 0, 0);
        leftSpace.setLayoutParams(leftParams);
        topBar.addView(leftSpace);
        TextView title = new TextView(context);
        title.setText("My Recipes");
        title.setTextSize(26);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setTextColor(getResources().getColor(R.color.light_neutral));
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleParams);
        topBar.addView(title);
        ImageView searchIcon = new ImageView(context);
        searchIcon.setImageResource(R.drawable.ic_search);
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(96, 96);
        searchParams.gravity = Gravity.CENTER_VERTICAL;
        searchParams.setMargins(0, 0, 32, 0);
        searchIcon.setLayoutParams(searchParams);
        searchIcon.setColorFilter(getResources().getColor(R.color.light_neutral));
        searchIcon.setClickable(true);
        searchIcon.setFocusable(true);
        searchIcon.setBackgroundResource(android.R.drawable.list_selector_background);
        topBar.addView(searchIcon);
        // Search input bar (initially hidden)
        EditText searchInput = new EditText(context);
        searchInput.setHint("Search recipes...");
        searchInput.setTextSize(18);
        searchInput.setPadding(32, 24, 32, 24);
        searchInput.setBackgroundResource(R.drawable.modern_input_bg);
        searchInput.setVisibility(View.GONE);
        LinearLayout.LayoutParams searchParamsInput = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        searchParamsInput.setMargins(0, 0, 0, 0);
        searchInput.setLayoutParams(searchParamsInput);
        // Clear/close button
        ImageButton clearBtn = new ImageButton(context);
        clearBtn.setImageResource(R.drawable.ic_close);
        clearBtn.setBackgroundColor(Color.TRANSPARENT);
        clearBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(96, 96);
        clearBtn.setLayoutParams(clearParams);
        // Add search bar to topBar (after title, before searchIcon)
        topBar.addView(searchInput, 2);
        topBar.addView(clearBtn, 3);
        searchIcon.setOnClickListener(v -> {
            searchInput.setVisibility(View.VISIBLE);
            clearBtn.setVisibility(View.VISIBLE);
            searchInput.requestFocus();
            searchIcon.setVisibility(View.GONE);
            // Show keyboard
            InputMethodManager imm = (InputMethodManager) context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(searchInput, InputMethodManager.SHOW_IMPLICIT);
        });
        clearBtn.setOnClickListener(v -> {
            searchInput.setText("");
            searchInput.setVisibility(View.GONE);
            clearBtn.setVisibility(View.GONE);
            searchIcon.setVisibility(View.VISIBLE);
            // Hide keyboard
            InputMethodManager imm = (InputMethodManager) context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
            // Reset list
            filterAndShowRecipes("");
        });
        rootLayout.addView(topBar);
        // Main content area with scrollable recipe cards
        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
        uid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        recipesList = new LinearLayout(context);
        recipesList.setOrientation(LinearLayout.VERTICAL);
        recipesList.setPadding(32, 32, 32, 32);
        recipesList.setGravity(Gravity.CENTER_HORIZONTAL);
        scrollView.addView(recipesList);
        // Fetch recipes from Firestore
        db.collection("users").document(uid).collection("recipes")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                // --- Recipe data storage ---
                allRecipeDocs.clear();
                for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                    allRecipeDocs.add(doc);
                }
                filterAndShowRecipes(searchInput.getText().toString());
                // ... add TextWatcher to searchInput ...
                searchInput.addTextChangedListener(new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        filterAndShowRecipes(s.toString());
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });
            })
            .addOnFailureListener(e -> {
                Toast.makeText(context, "Failed to load recipes: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
        rootLayout.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return rootLayout;
    }

    private void filterAndShowRecipes(String query) {
        recipesList.removeAllViews();
        String q = query.trim().toLowerCase();
        for (com.google.firebase.firestore.QueryDocumentSnapshot doc : allRecipeDocs) {
            String name = doc.getString("name");
            if (q.isEmpty() || (name != null && name.toLowerCase().contains(q))) {
                String photoUrl = doc.getString("photoUrl");
                String prepTime = doc.getString("prepTime");
                String recipeId = doc.getId();
                // Card UI
                LinearLayout card = new LinearLayout(getContext());
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setBackgroundResource(R.drawable.recipe_card_bg);
                card.setPadding(40, 40, 40, 40);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        320
                );
                cardParams.setMargins(0, 0, 0, 48);
                card.setLayoutParams(cardParams);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setClickable(true);
                card.setFocusable(true);
                card.setBackgroundResource(R.drawable.recipe_card_bg_ripple);
                ImageView thumb = new ImageView(getContext());
                LinearLayout.LayoutParams thumbParams = new LinearLayout.LayoutParams(220, 220);
                thumbParams.setMargins(0, 0, 40, 0);
                thumb.setLayoutParams(thumbParams);
                if (photoUrl != null && !photoUrl.isEmpty()) {
                    Picasso.get().load(photoUrl).placeholder(R.drawable.recipe_placeholder).into(thumb);
                } else {
                    thumb.setImageResource(R.drawable.recipe_placeholder);
                }
                card.addView(thumb);
                LinearLayout infoLayout = new LinearLayout(getContext());
                infoLayout.setOrientation(LinearLayout.VERTICAL);
                infoLayout.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                TextView recipeName = new TextView(getContext());
                recipeName.setText(name != null ? name : "Unnamed Recipe");
                recipeName.setTextSize(20);
                recipeName.setTypeface(null, Typeface.BOLD);
                recipeName.setTextColor(getResources().getColor(R.color.dark_neutral));
                infoLayout.addView(recipeName);
                if (prepTime != null && !prepTime.isEmpty()) {
                    TextView tag = new TextView(getContext());
                    tag.setText(prepTime);
                    tag.setTextSize(14);
                    tag.setTextColor(Color.WHITE);
                    tag.setBackgroundResource(R.drawable.tag_pill_bg);
                    tag.setPadding(32, 12, 32, 12);
                    LinearLayout.LayoutParams tagParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    tagParams.setMargins(0, 16, 0, 0);
                    tag.setLayoutParams(tagParams);
                    infoLayout.addView(tag);
                }
                card.addView(infoLayout);
                ImageView addToPlan = new ImageView(getContext());
                addToPlan.setImageResource(R.drawable.ic_add_to_plan);
                addToPlan.setColorFilter(getResources().getColor(R.color.accent_green));
                LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(88, 88);
                addParams.setMargins(32, 0, 0, 0);
                addToPlan.setLayoutParams(addParams);
                addToPlan.setClickable(true);
                addToPlan.setFocusable(true);
                addToPlan.setBackgroundResource(android.R.drawable.list_selector_background);
                // Add plus icon click logic
                addToPlan.setOnClickListener(v -> {
                    // Reuse existing uid and db if available, otherwise get them
                    String userId = uid; // assuming uid is already defined in the parent scope
                    FirebaseFirestore firestore = db; // assuming db is already defined in the parent scope
                    firestore.collection("users").document(userId)
                      .collection("recipes").document(recipeId)
                      .collection("ingredients")
                      .get()
                      .addOnSuccessListener(ingredientSnapshots -> {
                          for (com.google.firebase.firestore.QueryDocumentSnapshot ingredientDoc : ingredientSnapshots) {
                              String ingName = ingredientDoc.getString("name");
                              String amount = ingredientDoc.getString("amount");
                              String unit = ingredientDoc.getString("unit");
                              String category = ingredientDoc.getString("category");
                              if (ingName != null && !ingName.isEmpty()) {
                                  Map<String, Object> item = new HashMap<>();
                                  item.put("name", ingName);
                                  item.put("amount", amount != null ? amount : "");
                                  item.put("unit", unit != null ? unit : "");
                                  item.put("checked", false);
                                  item.put("category", category != null ? category : "Pantry");
                                  firestore.collection("users").document(userId)
                                    .collection("grocery")
                                    .add(item);
                              }
                          }
                          android.widget.Toast.makeText(getContext(), "Added to shopping list successfully", android.widget.Toast.LENGTH_SHORT).show();
                          addToPlan.setImageResource(R.drawable.ic_check_green);
                      })
                      .addOnFailureListener(e -> {
                          android.widget.Toast.makeText(getContext(), "Failed to add ingredients: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                      });
                });
                card.addView(addToPlan);
                card.setOnClickListener(v -> {
                    android.content.Intent intent = new android.content.Intent(getContext(), RecipeDetailActivity.class);
                    intent.putExtra("RECIPE_ID", recipeId);
                    intent.putExtra("USER_ID", uid);
                    startActivity(intent);
                });
                recipesList.addView(card);
            }
        }
        if (allRecipeDocs.isEmpty() || recipesList.getChildCount() == 0) {
            TextView empty = new TextView(getContext());
            empty.setText("No recipes found.");
            empty.setTextSize(18);
            empty.setTextColor(Color.GRAY);
            empty.setGravity(Gravity.CENTER);
            recipesList.addView(empty);
        }
    }
} 