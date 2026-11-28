package com.oakkaroo.mealmate;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MyItemsFragment extends Fragment {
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
        LinearLayout topBar = new LinearLayout(context);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(getResources().getColor(R.color.dark_neutral));
        int topBarVerticalPadding = 96;
        topBar.setPadding(0, topBarVerticalPadding, 0, 32);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setElevation(16f);
        LinearLayout.LayoutParams topBarParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        topBar.setLayoutParams(topBarParams);
        View leftSpace = new View(context);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(96, 96);
        leftParams.setMargins(24, 0, 0, 0);
        leftSpace.setLayoutParams(leftParams);
        leftSpace.setVisibility(View.INVISIBLE);
        topBar.addView(leftSpace);
        TextView title = new TextView(context);
        title.setText("My Items");
        title.setTextSize(26);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleParams);
        topBar.addView(title);
        ImageView sendIcon = new ImageView(context);
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(96, 96);
        sendParams.gravity = Gravity.CENTER_VERTICAL;
        sendParams.setMargins(0, 0, 24, 0);
        sendIcon.setLayoutParams(sendParams);
        sendIcon.setVisibility(View.INVISIBLE);
        topBar.addView(sendIcon);
        rootLayout.addView(topBar);
        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        LinearLayout listLayout = new LinearLayout(context);
        listLayout.setOrientation(LinearLayout.VERTICAL);
        listLayout.setPadding(32, 32, 32, 32);
        listLayout.setBackgroundColor(Color.WHITE);
        scrollView.addView(listLayout);
        String[][] items = {
                {"Eggs", "12"},
                {"Flour", "1 kg"},
                {"Sugar", "500 g"},
                {"Butter", "2 sticks"},
                {"Milk", "1 L"}
        };
        int accentGreen = getResources().getColor(R.color.accent_green);
        int darkGreen = getResources().getColor(R.color.primary_green);
        int darkNeutral = getResources().getColor(R.color.dark_neutral);
        int subtleGray = getResources().getColor(R.color.separator_gray);
        int fadedGray = getResources().getColor(R.color.input_border);
        for (String[] itemData : items) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, 0, 0, 16);
            android.graphics.drawable.GradientDrawable itemBg = new android.graphics.drawable.GradientDrawable();
            itemBg.setColor(Color.WHITE);
            itemBg.setCornerRadius(24f);
            itemBg.setStroke(2, subtleGray);
            row.setBackground(itemBg);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, 16);
            row.setLayoutParams(rowParams);
            TextView itemName = new TextView(context);
            itemName.setText(itemData[0]);
            itemName.setTextSize(16);
            itemName.setTextColor(darkNeutral);
            itemName.setTypeface(Typeface.DEFAULT_BOLD);
            itemName.setPadding(32, 0, 16, 0);
            LinearLayout.LayoutParams itemNameParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            itemName.setLayoutParams(itemNameParams);
            row.addView(itemName);
            TextView qtyView = new TextView(context);
            qtyView.setText(itemData[1]);
            qtyView.setTextSize(16);
            qtyView.setTextColor(darkNeutral);
            qtyView.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams qtyViewParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            qtyView.setLayoutParams(qtyViewParams);
            row.addView(qtyView);
            ImageView editIcon = new ImageView(context);
            editIcon.setImageResource(R.drawable.ic_edit);
            LinearLayout.LayoutParams editParams = new LinearLayout.LayoutParams(72, 72);
            editParams.setMargins(32, 0, 0, 0);
            editIcon.setLayoutParams(editParams);
            editIcon.setColorFilter(accentGreen);
            editIcon.setClickable(true);
            editIcon.setFocusable(true);
            row.addView(editIcon);
            ImageView deleteIcon = new ImageView(context);
            deleteIcon.setImageResource(R.drawable.ic_delete);
            LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(72, 72);
            deleteParams.setMargins(16, 0, 0, 0);
            deleteIcon.setLayoutParams(deleteParams);
            deleteIcon.setColorFilter(getResources().getColor(R.color.error_red));
            deleteIcon.setClickable(true);
            deleteIcon.setFocusable(true);
            row.addView(deleteIcon);
            listLayout.addView(row);
        }
        rootLayout.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return rootLayout;
    }
} 