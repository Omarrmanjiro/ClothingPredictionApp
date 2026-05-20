package com.emsi.clothing_prediction_app.ui.result;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.emsi.clothing_prediction_app.R;
import com.emsi.clothing_prediction_app.domain.model.Store;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link RecyclerView.Adapter} that displays a list of nearby {@link Store} objects.
 *
 * <p>Each item shows the store name, address, distance, open/closed badge,
 * rating, and a "Directions" button that deep-links to Google Maps.
 */
public class StoreAdapter extends RecyclerView.Adapter<StoreAdapter.StoreViewHolder> {

    private final List<Store> stores = new ArrayList<>();

    /**
     * Replaces the current data set and refreshes the list.
     *
     * @param newStores New list of stores to display.
     */
    public void submitList(List<Store> newStores) {
        stores.clear();
        if (newStores != null) stores.addAll(newStores);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_store, parent, false);
        return new StoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StoreViewHolder holder, int position) {
        holder.bind(stores.get(position));
    }

    @Override
    public int getItemCount() {
        return stores.size();
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    static class StoreViewHolder extends RecyclerView.ViewHolder {

        private final TextView     tvStoreName;
        private final TextView     tvStoreAddress;
        private final TextView     tvDistance;
        private final TextView     tvRating;
        private final Chip         chipOpenStatus;
        private final MaterialButton btnDirections;

        StoreViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStoreName    = itemView.findViewById(R.id.tvStoreName);
            tvStoreAddress = itemView.findViewById(R.id.tvStoreAddress);
            tvDistance     = itemView.findViewById(R.id.tvDistance);
            tvRating       = itemView.findViewById(R.id.tvRating);
            chipOpenStatus = itemView.findViewById(R.id.chipOpenStatus);
            btnDirections  = itemView.findViewById(R.id.btnDirections);
        }

        void bind(Store store) {
            tvStoreName.setText(store.getName());
            tvStoreAddress.setText(store.getAddress());
            tvDistance.setText(store.getFormattedDistance());

            if (store.getRating() > 0) {
                tvRating.setVisibility(View.VISIBLE);
                tvRating.setText(String.format("★ %.1f", store.getRating()));
            } else {
                tvRating.setVisibility(View.GONE);
            }

            chipOpenStatus.setText(store.isOpen()
                    ? itemView.getContext().getString(R.string.store_open)
                    : itemView.getContext().getString(R.string.store_closed));
            chipOpenStatus.setChipBackgroundColorResource(
                    store.isOpen() ? R.color.open_green : R.color.closed_red);

            btnDirections.setOnClickListener(v -> openMapsDirections(v.getContext(), store));
        }

        /** Opens Google Maps with walking directions to this store. */
        private void openMapsDirections(Context context, Store store) {
            String uri = String.format(
                    "google.navigation:q=%f,%f&mode=w",
                    store.getLatitude(), store.getLongitude());

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage("com.google.android.apps.maps");

            // Fallback to browser Maps if Google Maps is not installed
            if (intent.resolveActivity(context.getPackageManager()) == null) {
                String browserUri = String.format(
                        "https://www.google.com/maps/dir/?api=1&destination=%f,%f",
                        store.getLatitude(), store.getLongitude());
                intent = new Intent(Intent.ACTION_VIEW, Uri.parse(browserUri));
            }

            context.startActivity(intent);
        }
    }
}
