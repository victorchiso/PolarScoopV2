package com.polarscoop.driver.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.polarscoop.driver.R;
import com.polarscoop.driver.database.DatabaseHelper;
import com.polarscoop.driver.models.Delivery;
import com.polarscoop.driver.models.OrderItem;

import java.util.List;

/**
 * OrderDetailsActivity – dark-themed full-screen order view.
 *
 * Shows the store info, full order manifest (items inflated dynamically),
 * and action buttons. Once a status is set, buttons are replaced by a
 * read-only banner so the record cannot be double-updated.
 */
public class OrderDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_DELIVERY_ID = "extra_delivery_id";

    // Neon dot colours cycled per item row
    private static final int[] DOT_COLORS = {
            0xFF00BFA5,   // teal
            0xFF7C4DFF,   // purple
            0xFFFF6D00,   // orange
            0xFFF50057,   // pink
            0xFF00B0FF,   // sky blue
            0xFF76FF03,   // lime
    };

    private DatabaseHelper db;
    private Delivery       delivery;

    // Views – store card
    private TextView     tvStoreInitialDetail;
    private TextView     tvStoreName;
    private TextView     tvOrderRef;
    private TextView     tvAddress;
    private LinearLayout layoutNotes;
    private TextView     tvNotes;

    // Views – manifest card
    private TextView     tvTotalTubs;
    private LinearLayout layoutItems;

    // Views – fail reason card
    private LinearLayout cardFailReason;
    private EditText     etFailReason;
    private Button       btnConfirmFailed;

    // Views – action bar
    private LinearLayout layoutActions;
    private Button       btnMarkDelivered;
    private Button       btnMarkFailed;

    // Views – done banner
    private LinearLayout layoutDone;
    private TextView     tvDoneMsg;

    // Toolbar status badge
    private TextView tvToolbarStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        bindViews();

        db = DatabaseHelper.getInstance(this);

        int id = getIntent().getIntExtra(EXTRA_DELIVERY_ID, -1);
        delivery = db.getDeliveryById(id);

        if (delivery == null) {
            Toast.makeText(this, "Delivery not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        populateStoreCard();
        populateManifest();
        applyStatusUi();

        // Button wiring
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnMarkDelivered.setOnClickListener(v -> confirmDelivered());
        btnMarkFailed.setOnClickListener(v -> showFailInput());
        btnConfirmFailed.setOnClickListener(v -> confirmFailed());
    }

    // ── View binding ──────────────────────────────────────────────────────────

    private void bindViews() {
        tvToolbarStatus      = findViewById(R.id.tvToolbarStatus);
        tvStoreInitialDetail = findViewById(R.id.tvStoreInitialDetail);
        tvStoreName          = findViewById(R.id.tvStoreName);
        tvOrderRef           = findViewById(R.id.tvOrderRef);
        tvAddress            = findViewById(R.id.tvAddress);
        layoutNotes          = findViewById(R.id.layoutNotes);
        tvNotes              = findViewById(R.id.tvNotes);
        tvTotalTubs          = findViewById(R.id.tvTotalTubs);
        layoutItems          = findViewById(R.id.layoutItems);
        cardFailReason       = findViewById(R.id.cardFailReason);
        etFailReason         = findViewById(R.id.etFailReason);
        btnConfirmFailed     = findViewById(R.id.btnConfirmFailed);
        layoutActions        = findViewById(R.id.layoutActions);
        btnMarkDelivered     = findViewById(R.id.btnMarkDelivered);
        btnMarkFailed        = findViewById(R.id.btnMarkFailed);
        layoutDone           = findViewById(R.id.layoutDone);
        tvDoneMsg            = findViewById(R.id.tvDoneMsg);
    }

    // ── Population ────────────────────────────────────────────────────────────

    private void populateStoreCard() {
        tvStoreInitialDetail.setText(delivery.getInitial());
        tvStoreName.setText(delivery.getStoreName());
        tvOrderRef.setText("Order #" + String.format("%03d", delivery.getId()));
        tvAddress.setText(delivery.getAddress());

        // Show failure note if already failed
        String reason = delivery.getFailedReason();
        if (Delivery.STATUS_FAILED.equals(delivery.getStatus())
                && reason != null && !reason.isEmpty()) {
            tvNotes.setText("Reason: " + reason);
            layoutNotes.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Dynamically inflates one item_order_item row per OrderItem and adds
     * a thin divider between rows.
     */
    private void populateManifest() {
        layoutItems.removeAllViews();

        List<OrderItem> items = delivery.getItems();

        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);

            View row = LayoutInflater.from(this)
                    .inflate(R.layout.item_order_item, layoutItems, false);

            // Coloured dot — cycles through DOT_COLORS
            View dot = row.findViewById(R.id.viewDot);
            dot.getBackground().setTint(DOT_COLORS[i % DOT_COLORS.length]);

            TextView tvFlavor = row.findViewById(R.id.tvFlavor);
            TextView tvQty    = row.findViewById(R.id.tvQty);
            tvFlavor.setText(item.getDisplayName());
            tvQty.setText(item.getQuantity() + "x");

            layoutItems.addView(row);

            // Thin divider between rows (not after last)
            if (i < items.size() - 1) {
                View div = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 1);
                lp.setMarginStart(18);
                lp.setMarginEnd(18);
                div.setLayoutParams(lp);
                div.setBackgroundColor(
                        getResources().getColor(R.color.divider, null));
                layoutItems.addView(div);
            }
        }

        int total = delivery.getTotalTubs();
        tvTotalTubs.setText(total + " tub" + (total != 1 ? "s" : ""));
    }

    /**
     * Shows/hides the action buttons vs the done banner and styles the
     * toolbar badge based on current status.
     */
    private void applyStatusUi() {
        String status = delivery.getStatus();
        tvToolbarStatus.setText(status);

        if (Delivery.STATUS_PENDING.equals(status)) {
            layoutActions.setVisibility(View.VISIBLE);
            layoutDone.setVisibility(View.GONE);
            tvToolbarStatus.setTextColor(
                    getResources().getColor(R.color.status_pending, null));
            tvToolbarStatus.setBackgroundResource(R.drawable.badge_pending);

        } else {
            layoutActions.setVisibility(View.GONE);
            cardFailReason.setVisibility(View.GONE);
            layoutDone.setVisibility(View.VISIBLE);

            if (Delivery.STATUS_DELIVERED.equals(status)) {
                tvDoneMsg.setText("✓  Marked as DELIVERED");
                tvDoneMsg.setTextColor(
                        getResources().getColor(R.color.status_delivered, null));
                tvToolbarStatus.setTextColor(
                        getResources().getColor(R.color.status_delivered, null));
                tvToolbarStatus.setBackgroundResource(R.drawable.badge_delivered);
            } else {
                tvDoneMsg.setText("✕  Marked as FAILED");
                tvDoneMsg.setTextColor(
                        getResources().getColor(R.color.status_failed, null));
                tvToolbarStatus.setTextColor(
                        getResources().getColor(R.color.status_failed, null));
                tvToolbarStatus.setBackgroundResource(R.drawable.badge_failed);
            }
        }
    }

    // ── Status updates ────────────────────────────────────────────────────────

    private void confirmDelivered() {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Delivery")
                .setMessage("Mark delivery to " + delivery.getStoreName() + " as DELIVERED?")
                .setPositiveButton("Yes, Delivered", (d, w) -> saveStatus(Delivery.STATUS_DELIVERED, null))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFailInput() {
        cardFailReason.setVisibility(View.VISIBLE);
        cardFailReason.requestFocus();
    }

    private void confirmFailed() {
        String reason = etFailReason.getText().toString().trim();
        if (reason.isEmpty()) reason = "No reason provided";
        saveStatus(Delivery.STATUS_FAILED, reason);
    }

    /**
     * Writes the new status to SQLite and refreshes the UI.
     * DeliveryListActivity picks up the change via onResume.
     */
    private void saveStatus(String newStatus, String reason) {
        int rows = db.updateStatus(delivery.getId(), newStatus, reason);
        if (rows > 0) {
            delivery.setStatus(newStatus);
            delivery.setFailedReason(reason);

            if (reason != null && !reason.isEmpty()) {
                tvNotes.setText("Reason: " + reason);
                layoutNotes.setVisibility(View.VISIBLE);
            }

            applyStatusUi();

            String msg = Delivery.STATUS_DELIVERED.equals(newStatus)
                    ? "✓ Marked as Delivered!" : "✕ Marked as Failed.";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(this, "Update failed. Please try again.",
                    Toast.LENGTH_LONG).show();
        }
    }
}
