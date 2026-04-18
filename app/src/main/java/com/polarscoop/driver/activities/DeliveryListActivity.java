package com.polarscoop.driver.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.polarscoop.driver.R;
import com.polarscoop.driver.adapters.DeliveryAdapter;
import com.polarscoop.driver.database.DatabaseHelper;
import com.polarscoop.driver.models.Delivery;

import java.util.List;

/**
 * DeliveryListActivity – the main driver dashboard.
 *
 * Shows today's delivery route as a RecyclerView of dark cards.
 * The progress bar and stats tiles update on every resume so changes
 * made in OrderDetailsActivity are immediately reflected here.
 */
public class DeliveryListActivity extends AppCompatActivity
        implements DeliveryAdapter.OnClickListener {

    public static final String EXTRA_DRIVER_ID = "extra_driver_id";

    private TextView     tvDriverName;
    private TextView     tvTotalStops;
    private TextView     tvCompleteCount;
    private TextView     tvProgressPct;
    private ProgressBar  progressBar;
    private RecyclerView recycler;

    private DatabaseHelper db;
    private List<Delivery> deliveries;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_list);

        String driverId = getIntent().getStringExtra(EXTRA_DRIVER_ID);

        // Bind views
        tvDriverName    = findViewById(R.id.tvDriverName);
        tvTotalStops    = findViewById(R.id.tvTotalStops);
        tvCompleteCount = findViewById(R.id.tvCompleteCount);
        tvProgressPct   = findViewById(R.id.tvProgressPct);
        progressBar     = findViewById(R.id.progressBar);
        recycler        = findViewById(R.id.recyclerDeliveries);
        Button btnSignOut = findViewById(R.id.btnSignOut);

        tvDriverName.setText("Driver: " + (driverId != null ? driverId : "Unknown"));

        recycler.setLayoutManager(new LinearLayoutManager(this));

        db = DatabaseHelper.getInstance(this);

        btnSignOut.setOnClickListener(v -> confirmSignOut());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time we return — picks up status changes from details screen
        loadAndRefresh();
    }

    // ── Data ─────────────────────────────────────────────────────────────────

    private void loadAndRefresh() {
        deliveries = db.getAllDeliveries();
        recycler.setAdapter(new DeliveryAdapter(this, deliveries, this));
        refreshStats();
    }

    /**
     * Recalculates the completed-stop count, percentage, and progress bar
     * based on the current delivery list.
     */
    private void refreshStats() {
        int total    = deliveries.size();
        int complete = 0;
        for (Delivery d : deliveries) {
            if (!d.isPending()) complete++;
        }

        tvTotalStops.setText(String.valueOf(total));
        tvCompleteCount.setText(String.valueOf(complete));

        int pct = total > 0 ? (complete * 100 / total) : 0;
        tvProgressPct.setText(pct + "%");
        progressBar.setProgress(pct);
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    @Override
    public void onClick(Delivery delivery) {
        Intent intent = new Intent(this, OrderDetailsActivity.class);
        intent.putExtra(OrderDetailsActivity.EXTRA_DELIVERY_ID, delivery.getId());
        startActivity(intent);
    }

    // ── Sign out ──────────────────────────────────────────────────────────────

    private void confirmSignOut() {
        new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out", (d, w) -> {
                    Intent i = new Intent(this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        confirmSignOut();
    }
}
