package com.oakkaroo.mealmate;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import com.google.firebase.FirebaseApp;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {
    private static final int TAB_RECIPES = 0;
    private static final int TAB_GROCERY = 1;
    private int currentTab = TAB_RECIPES;
    private LinearLayout tabMyRecipes, tabShoppingList;
    private ImageView fab;

    @SuppressLint("ResourceType")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);

        // FrameLayout root to overlay FAB
        FrameLayout rootFrame = new FrameLayout(this);
        rootFrame.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        // Main vertical layout (fragment + bottom bar)
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));

        // Fragment container
        FrameLayout fragmentContainer = new FrameLayout(this);
        fragmentContainer.setId(1001); // Arbitrary ID
        LinearLayout.LayoutParams fragParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        fragmentContainer.setLayoutParams(fragParams);
        rootLayout.addView(fragmentContainer);

        // Separator line above bottom bar
        android.view.View separator = new android.view.View(this);
        LinearLayout.LayoutParams separatorParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2);
        separator.setLayoutParams(separatorParams);
        separator.setBackgroundColor(ContextCompat.getColor(this, R.color.separator_gray));
        rootLayout.addView(separator);

        // Bottom navigation bar
        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setBackgroundColor(ContextCompat.getColor(this, R.color.inactive_bottom_bar));
        bottomBar.setGravity(Gravity.CENTER);
        bottomBar.setPadding(0, 0, 0, 0);
        bottomBar.setElevation(2f);
        LinearLayout.LayoutParams bottomBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        bottomBar.setLayoutParams(bottomBarParams);

        tabMyRecipes = createTab(getString(R.string.my_recipes), R.drawable.ic_recipes, true);
        tabShoppingList = createTab(getString(R.string.shopping_list), R.drawable.ic_shopping_list, false);

        bottomBar.addView(tabMyRecipes, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        bottomBar.addView(tabShoppingList, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        rootLayout.addView(bottomBar);
        rootFrame.addView(rootLayout);

        // FAB overlay
        fab = new ImageView(this);
        fab.setImageResource(R.drawable.ic_add_green);
        fab.setBackgroundResource(R.drawable.fab_white_green_border);
        FrameLayout.LayoutParams fabParams = new FrameLayout.LayoutParams(160, 160);
        fabParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        // Place FAB so half overlaps the bottom bar and half is above it
        fabParams.setMargins(0, 0, 0, bottomBar.getLayoutParams().height + 128); // Lift FAB higher above the bottom bar
        fab.setLayoutParams(fabParams);
        fab.setPadding(20, 20, 20, 20);
        fab.setClickable(true);
        fab.setFocusable(true);
        fab.setElevation(32f);
        fab.setContentDescription("Add Item");
        rootFrame.addView(fab);

        setContentView(rootFrame);

        // Tab click listeners
        tabMyRecipes.setOnClickListener(v -> selectTab(TAB_RECIPES));
        tabShoppingList.setOnClickListener(v -> selectTab(TAB_GROCERY));

        // Show initial fragment
        selectTab(TAB_RECIPES);

        fab.setOnClickListener(v -> {
            if (currentTab == TAB_RECIPES) {
                Intent intent = new Intent(MainActivity.this, CreateRecipeActivity.class);
                startActivity(intent);
            } else if (currentTab == TAB_GROCERY) {
                Intent intent = new Intent(MainActivity.this, CreateGroceryActivity.class);
                startActivity(intent);
            }
        });
    }

    protected void onResume() {
        super.onResume();
        Intent intent = getIntent();
        if (intent != null && intent.getBooleanExtra("SHOW_RECIPES_TAB", false)) {
            selectTab(TAB_RECIPES);
            intent.removeExtra("SHOW_RECIPES_TAB");
        }
    }

    @SuppressLint("ResourceType")
    private void selectTab(int tab) {
        currentTab = tab;
        updateTabStates();
        Fragment fragment;
        switch (tab) {
            case TAB_GROCERY:
                fragment = new GroceryListFragment();
                break;
            case TAB_RECIPES:
            default:
                fragment = new MyRecipesFragment();
                break;
        }
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.replace(1001, fragment);
        ft.commit();
    }

    private void updateTabStates() {
        setTabActive(tabMyRecipes, currentTab == TAB_RECIPES);
        setTabActive(tabShoppingList, currentTab == TAB_GROCERY);
    }

    private void setTabActive(LinearLayout tab, boolean isActive) {
        int color = isActive ? getResources().getColor(R.color.primary_green) : Color.WHITE;
        tab.setBackgroundColor(color);
        ImageView icon = (ImageView) ((LinearLayout) tab.getChildAt(0)).getChildAt(0);
        TextView text = (TextView) ((LinearLayout) tab.getChildAt(0)).getChildAt(1);
        icon.setColorFilter(isActive ? Color.WHITE : getResources().getColor(R.color.accent_green));
        text.setTextColor(isActive ? Color.WHITE : getResources().getColor(R.color.accent_green));
    }

    private LinearLayout createTab(String label, int iconRes, boolean isActive) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.VERTICAL);
        tab.setGravity(Gravity.CENTER);
        int color = isActive ? getResources().getColor(R.color.primary_green) : Color.WHITE;
        tab.setBackgroundColor(color);
        tab.setPadding(0, 24, 0, 24);
        LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        tab.setLayoutParams(tabParams);
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(Gravity.CENTER);
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(80, 80);
        iconParams.gravity = Gravity.CENTER_HORIZONTAL;
        icon.setLayoutParams(iconParams);
        icon.setColorFilter(isActive ? Color.WHITE : getResources().getColor(R.color.accent_green));
        inner.addView(icon);
        TextView text = new TextView(this);
        text.setText(label);
        text.setTextSize(15);
        text.setTypeface(null, Typeface.BOLD);
        text.setTextColor(isActive ? Color.WHITE : getResources().getColor(R.color.accent_green));
        text.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.topMargin = 8;
        text.setLayoutParams(textParams);
        inner.addView(text);
        tab.addView(inner);
        return tab;
    }
}