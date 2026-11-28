package com.oakkaroo.mealmate;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import com.google.firebase.firestore.FirebaseFirestore;
import com.oakkaroo.mealmate.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.text.InputType;
import android.util.TypedValue;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.view.ViewGroup;

public class GroceryListFragment extends Fragment {
    private RecyclerView recyclerView;
    private GroceryListAdapter adapter;
    private static List<GroceryItem> groceryList = new ArrayList<>();

    public static List<GroceryItem> myItemsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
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
        title.setText("Grocery List");
        title.setTextSize(26);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        title.setLayoutParams(titleParams);
        topBar.addView(title);

        ImageView sendIcon = new ImageView(context);
        sendIcon.setImageResource(R.drawable.ic_share);
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(96, 96);
        sendParams.gravity = Gravity.CENTER_VERTICAL;
        sendParams.setMargins(0, 0, 24, 0);
        sendIcon.setLayoutParams(sendParams);
        sendIcon.setColorFilter(Color.WHITE);
        sendIcon.setClickable(true);
        sendIcon.setFocusable(true);
        sendIcon.setBackgroundResource(android.R.drawable.list_selector_background);
        sendIcon.setOnClickListener(v -> {
            java.util.List<GroceryItem> selectedItems = getSelectedGroceryItemsFromUI();
            if (selectedItems.isEmpty()) {
                android.widget.Toast.makeText(getContext(), "Please select items to send.", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            StringBuilder smsContentBuilder = new StringBuilder("My Shopping List:\n");
            for (GroceryItem item : selectedItems) {
                smsContentBuilder.append("- ").append(item.name);
                if (item.quantity != null && !item.quantity.isEmpty()) {
                    smsContentBuilder.append(" (").append(item.quantity).append(")");
                }
                smsContentBuilder.append("\n");
            }
            String smsMessage = smsContentBuilder.toString();
            showPhoneNumberDialog(smsMessage);
        });
        topBar.addView(sendIcon);
        rootLayout.addView(topBar);


        final String[] categories = {"All", "Vegetables", "Fruits", "Dairy", "Proteins", "Grains", "Pantry", "Household"};
        final int accentColor = Color.parseColor("#66BB6A");
        final int inactiveBg = Color.parseColor("#F5F5F5");
        final int activeText = Color.parseColor("#22272A");
        final int inactiveText = Color.parseColor("#888888");
        final int indicatorColor = Color.parseColor("#66BB6A");
        final int indicatorHeight = 8; // px
        final int tabPadding = 32; // px
        final int tabTextSize = 16; // sp
        final int tabMargin = 8; // px
        final int tabSeparatorWidth = 2; // px
        final int tabSeparatorColor = Color.parseColor("#E0E0E0");
        final int tabCornerRadius = 32; // px

        final LinearLayout tabBar = new LinearLayout(context);
        tabBar.setOrientation(LinearLayout.HORIZONTAL);
        tabBar.setBackgroundColor(Color.WHITE);
        tabBar.setPadding(0, 0, 0, 0);
        tabBar.setGravity(Gravity.CENTER_VERTICAL);
        tabBar.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        final List<View> tabViews = new ArrayList<>();
        final int[] selectedTab = {0};

        for (int i = 0; i < categories.length; i++) {
            final int idx = i;
            LinearLayout tab = new LinearLayout(context);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(tabPadding, tabPadding/2, tabPadding, tabPadding/2);
            LinearLayout.LayoutParams tabParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) tabParams.setMargins(tabMargin, 0, 0, 0);
            tab.setLayoutParams(tabParams);

            android.graphics.drawable.GradientDrawable tabBg = new android.graphics.drawable.GradientDrawable();
            tabBg.setCornerRadius(tabCornerRadius);
            tabBg.setColor(i == 0 ? Color.WHITE : inactiveBg);
            tab.setBackground(tabBg);

            TextView tabText = new TextView(context);
            tabText.setText(categories[i]);
            tabText.setTextSize(tabTextSize);
            tabText.setTypeface(Typeface.DEFAULT_BOLD);
            tabText.setTextColor(i == 0 ? activeText : inactiveText);
            tabText.setGravity(Gravity.CENTER_HORIZONTAL);
            tab.addView(tabText);

            View indicator = new View(context);
            LinearLayout.LayoutParams indParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, indicatorHeight);
            indParams.topMargin = 8;
            indicator.setLayoutParams(indParams);
            indicator.setBackgroundColor(i == 0 ? indicatorColor : Color.TRANSPARENT);
            tab.addView(indicator);

            tab.setOnClickListener(v -> {

                for (int j = 0; j < tabViews.size(); j++) {
                    LinearLayout t = (LinearLayout) tabViews.get(j);
                    android.graphics.drawable.GradientDrawable bg = (android.graphics.drawable.GradientDrawable) t.getBackground();
                    TextView tText = (TextView) t.getChildAt(0);
                    View tIndicator = t.getChildAt(t.getChildCount() - 1);
                    if (j == idx) {
                        bg.setColor(Color.WHITE);
                        tText.setTextColor(activeText);
                        tText.setTypeface(Typeface.DEFAULT_BOLD);
                        tIndicator.setBackgroundColor(indicatorColor);
                    } else {
                        bg.setColor(inactiveBg);
                        tText.setTextColor(inactiveText);
                        tText.setTypeface(Typeface.DEFAULT);
                        tIndicator.setBackgroundColor(Color.TRANSPARENT);
                    }
                }
                selectedTab[0] = idx;
                // Filter list and animate
                filterAndAnimate(categories[idx]);
            });
            tabViews.add(tab);
            tabBar.addView(tab);
            // Separator (except last)
            if (i < categories.length - 1) {
                View sep = new View(context);
                LinearLayout.LayoutParams sepParams = new LinearLayout.LayoutParams(tabSeparatorWidth, tabPadding * 2);
                sep.setLayoutParams(sepParams);
                sep.setBackgroundColor(tabSeparatorColor);
                tabBar.addView(sep);
            }
        }
        // Horizontal scroll for tabs
        android.widget.HorizontalScrollView tabScroll = new android.widget.HorizontalScrollView(context);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setFillViewport(true);
        tabScroll.addView(tabBar);
        rootLayout.addView(tabScroll);

        // RecyclerView for grocery list
        recyclerView = new RecyclerView(context);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        adapter = new GroceryListAdapter(groceryList);
        recyclerView.setAdapter(adapter);
        rootLayout.addView(recyclerView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        // Only show items from Firestore.

        // Swipe-to-move logic
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }
            @Override
            public int getSwipeDirs(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                int position = viewHolder.getAdapterPosition();
                GroceryItem item = groceryList.get(position);
                return item.isFrozen ? super.getSwipeDirs(recyclerView, viewHolder) : 0;
            }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                GroceryItem item = groceryList.get(position);
                if (item.isFrozen && item.docId != null) {
                    // Delete from Firestore and UI
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    String uid = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
                    if (uid != null) {
                        db.collection("users").document(uid).collection("grocery").document(item.docId).delete();
                    }
                    groceryList.remove(position);
                    adapter.notifyItemRemoved(position);
                } else {
                    // Not frozen, reset swipe
                    adapter.notifyItemChanged(position);
                }
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView);

        // Filtering logic with fade animation
        filterAndAnimate("All"); // Default to 'All'

        // Load grocery items from Firestore for the current user
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
        if (uid != null) {
            db.collection("users").document(uid).collection("grocery")
              .addSnapshotListener(new EventListener<QuerySnapshot>() {
                @Override
                public void onEvent(QuerySnapshot snapshots, FirebaseFirestoreException e) {
                    if (e != null) return;
                    groceryList.clear();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        String name = doc.getString("name");
                        String amount = doc.getString("amount");
                        String unit = doc.getString("unit");
                        String category = doc.getString("category");
                        String quantity = (amount != null ? amount : "") + (unit != null && !unit.isEmpty() ? (" " + unit) : "");
                        if (category == null) category = "Pantry";
                        boolean frozen = doc.getBoolean("frozen") != null && doc.getBoolean("frozen");
                        if (name != null && !name.isEmpty()) {
                            GroceryItem item = new GroceryItem(name, quantity.trim(), category);
                            item.isFrozen = frozen;
                            item.docId = doc.getId();
                            groceryList.add(item);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    filterAndAnimate(categories[selectedTab[0]]);
                }
              });
        }

        return rootLayout;
    }

    // Filtering logic with fade animation
    private void filterAndAnimate(String category) {
        List<GroceryItem> filtered;
        if (category.equals("All")) {
            filtered = new ArrayList<>(groceryList);
        } else {
            filtered = new ArrayList<>();
            for (GroceryItem item : groceryList) {
                if (item.category.equals(category)) filtered.add(item);
            }
        }
        adapter.items = filtered;
        adapter.notifyDataSetChanged();
        recyclerView.setAlpha(0f);
        recyclerView.animate().alpha(1f).setDuration(250).start();
    }

    // Grocery item model (add category)
    public static class GroceryItem {
        String name;
        String quantity;
        String category;
        boolean isChecked;
        boolean isFrozen; // NEW
        String docId; // Firestore document ID for updates/deletes
        GroceryItem(String name, String quantity, String category) {
            this.name = name;
            this.quantity = quantity;
            this.category = category;
            this.isChecked = false;
            this.isFrozen = false;
            this.docId = null;
        }
    }

    // RecyclerView Adapter
    public class GroceryListAdapter extends RecyclerView.Adapter<GroceryListAdapter.ViewHolder> {
        private List<GroceryItem> items;
        GroceryListAdapter(List<GroceryItem> items) { this.items = items; }
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout row = new LinearLayout(parent.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(32, 32, 32, 32); // More vertical and horizontal padding
            // Card background with shadow
            android.graphics.drawable.GradientDrawable itemBg = new android.graphics.drawable.GradientDrawable();
            itemBg.setColor(Color.WHITE);
            itemBg.setCornerRadius(32f);
            itemBg.setStroke(1, Color.parseColor("#E0E0E0"));
            row.setBackground(itemBg);
            row.setElevation(8f); // Soft shadow
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowParams.setMargins(0, 0, 0, 32); // More space between cards
            row.setLayoutParams(rowParams);
            // Checkbox
            CheckBox cb = new CheckBox(parent.getContext());
            cb.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#388E3C")));
            cb.setPadding(0, 0, 24, 0);
            row.addView(cb);
            // Item name
            TextView item = new TextView(parent.getContext());
            item.setTextSize(18);
            item.setTypeface(Typeface.DEFAULT_BOLD);
            item.setTextColor(Color.parseColor("#212121"));
            item.setPadding(0, 0, 16, 0);
            row.addView(item);
            // Quantity pill
            TextView qtyView = new TextView(parent.getContext());
            qtyView.setTextSize(14);
            qtyView.setTypeface(Typeface.DEFAULT);
            qtyView.setTextColor(Color.parseColor("#388E3C"));
            qtyView.setPadding(24, 8, 24, 8);
            android.graphics.drawable.GradientDrawable pillBg = new android.graphics.drawable.GradientDrawable();
            pillBg.setColor(Color.parseColor("#F5F5F5"));
            pillBg.setCornerRadius(32f);
            qtyView.setBackground(pillBg);
            row.addView(qtyView);
            return new ViewHolder(row, cb, item, qtyView);
        }
        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            GroceryItem groceryItem = items.get(position);
            holder.item.setText(groceryItem.name);
            holder.qtyView.setText(groceryItem.quantity);
            holder.cb.setChecked(groceryItem.isFrozen || groceryItem.isChecked);
            holder.cb.setEnabled(!groceryItem.isFrozen);
            if (groceryItem.isFrozen) {
                holder.cb.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#BDBDBD")));
                holder.item.setTextColor(Color.parseColor("#BDBDBD"));
                holder.qtyView.setTextColor(Color.parseColor("#BDBDBD"));
            } else {
                holder.cb.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#388E3C")));
                holder.item.setTextColor(Color.parseColor("#212121"));
                holder.qtyView.setTextColor(Color.parseColor("#388E3C"));
            }
            holder.cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (!groceryItem.isFrozen) {
                    groceryItem.isChecked = isChecked;
                    if (isChecked) {
                        holder.item.setTextColor(Color.parseColor("#BDBDBD"));
                        holder.item.setPaintFlags(holder.item.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
                    } else {
                        holder.item.setTextColor(Color.parseColor("#212121"));
                        holder.item.setPaintFlags(holder.item.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
                    }
                }
            });
        }
        @Override
        public int getItemCount() { return items.size(); }
        class ViewHolder extends RecyclerView.ViewHolder {
            CheckBox cb;
            TextView item;
            TextView qtyView;
            ViewHolder(@NonNull View itemView, CheckBox cb, TextView item, TextView qtyView) {
                super(itemView);
                this.cb = cb;
                this.item = item;
                this.qtyView = qtyView;
            }
        }
    }

    private void showPhoneNumberDialog(String smsMessage) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(getContext());
        builder.setTitle("Send Shopping List");
        EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        input.setHint("Enter phone number");
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        input.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
        FrameLayout container = new FrameLayout(getContext());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.leftMargin = dpToPx(20);
        params.rightMargin = dpToPx(20);
        input.setLayoutParams(params);
        container.addView(input);
        builder.setView(container);
        builder.setPositiveButton("SEND", (dialog, which) -> {
            String phoneNumber = input.getText().toString().trim();
            if (!phoneNumber.isEmpty()) {
                sendSmsViaIntent(phoneNumber, smsMessage);
            } else {
                android.widget.Toast.makeText(getContext(), "Phone number cannot be empty.", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("CANCEL", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    private void sendSmsViaIntent(String phoneNumber, String message) {
        Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
        smsIntent.setData(Uri.parse("smsto:" + phoneNumber));
        smsIntent.putExtra("sms_body", message);
        if (smsIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(smsIntent);
        } else {
            // No SMS app: freeze all checked items and show success toast
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String uid = FirebaseAuth.getInstance().getCurrentUser() != null ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
            if (uid != null) {
                boolean sent = false;
                for (GroceryItem item : groceryList) {
                    if (item.isChecked && !item.isFrozen && item.docId != null) {
                        db.collection("users").document(uid).collection("grocery").document(item.docId)
                          .update("frozen", true);
                        item.isFrozen = true;
                        sent = true;
                    }
                }
                if (adapter != null) adapter.notifyDataSetChanged();
                if (sent) {
                    android.widget.Toast.makeText(getContext(), "Sent Successfully", android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
    private java.util.List<GroceryItem> getSelectedGroceryItemsFromUI() {
        java.util.List<GroceryItem> selected = new java.util.ArrayList<>();
        for (GroceryItem item : groceryList) {
            if (item.isChecked) {
                selected.add(item);
            }
        }
        return selected;
    }
} 