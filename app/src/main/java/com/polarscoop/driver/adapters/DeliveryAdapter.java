package com.polarscoop.driver.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.polarscoop.driver.R;
import com.polarscoop.driver.models.Delivery;

import java.util.List;

/**
 * Adapter that renders each Delivery as a dark-themed card in the dashboard.
 *
 * Status-dependent styling:
 *   PENDING   → amber left accent + amber badge
 *   DELIVERED → green left accent + green badge
 *   FAILED    → red left accent   + red badge
 */
public class DeliveryAdapter extends RecyclerView.Adapter<DeliveryAdapter.ViewHolder> {

    public interface OnClickListener {
        void onClick(Delivery delivery);
    }

    private final Context          context;
    private final List<Delivery>   deliveries;
    private final OnClickListener  listener;

    public DeliveryAdapter(Context context, List<Delivery> deliveries,
                           OnClickListener listener) {
        this.context    = context;
        this.deliveries = deliveries;
        this.listener   = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_delivery, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        h.bind(deliveries.get(position));
    }

    @Override
    public int getItemCount() { return deliveries.size(); }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    class ViewHolder extends RecyclerView.ViewHolder {

        private final View     viewAccent;
        private final TextView tvInitial;
        private final TextView tvStoreName;
        private final TextView tvAddress;
        private final TextView tvItemCount;
        private final TextView tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            viewAccent  = itemView.findViewById(R.id.viewAccent);
            tvInitial   = itemView.findViewById(R.id.tvInitial);
            tvStoreName = itemView.findViewById(R.id.tvStoreName);
            tvAddress   = itemView.findViewById(R.id.tvAddress);
            tvItemCount = itemView.findViewById(R.id.tvItemCount);
            tvStatus    = itemView.findViewById(R.id.tvStatus);
        }

        void bind(Delivery d) {
            tvInitial.setText(d.getInitial());
            tvStoreName.setText(d.getStoreName());
            tvAddress.setText(d.getAddress());

            int tubs = d.getTotalTubs();
            tvItemCount.setText(tubs + " tub" + (tubs != 1 ? "s" : ""));

            styleByStatus(d.getStatus());

            itemView.setOnClickListener(v -> listener.onClick(d));
        }

        /**
         * Applies the correct accent colour, badge background, and badge text
         * colour for the delivery's current status.
         */
        private void styleByStatus(String status) {
            int accentColor, textColor, badgeBg;

            switch (status) {
                case Delivery.STATUS_DELIVERED:
                    accentColor = context.getResources().getColor(R.color.status_delivered, null);
                    textColor   = accentColor;
                    badgeBg     = R.drawable.badge_delivered;
                    tvStatus.setText(context.getString(R.string.status_delivered));
                    break;

                case Delivery.STATUS_FAILED:
                    accentColor = context.getResources().getColor(R.color.status_failed, null);
                    textColor   = accentColor;
                    badgeBg     = R.drawable.badge_failed;
                    tvStatus.setText(context.getString(R.string.status_failed));
                    break;

                default: // PENDING
                    accentColor = context.getResources().getColor(R.color.status_pending, null);
                    textColor   = accentColor;
                    badgeBg     = R.drawable.badge_pending;
                    tvStatus.setText(context.getString(R.string.status_pending));
                    break;
            }

            viewAccent.setBackgroundColor(accentColor);
            tvStatus.setTextColor(textColor);
            tvStatus.setBackgroundResource(badgeBg);
        }
    }
}
