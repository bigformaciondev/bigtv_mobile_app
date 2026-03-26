package com.code.files.adapters;


import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.bigtvbox.mobile.R;
import com.code.files.network.model.InactiveSubscription;

import java.util.List;

public class InactiveSubscriptionAdapter extends RecyclerView.Adapter<InactiveSubscriptionAdapter.ViewHolder> {

    private final List<InactiveSubscription> inactiveSubscriptions;
    private final Context context;
    private final boolean isDark;

    public InactiveSubscriptionAdapter(List<InactiveSubscription> inactiveSubscriptions, Context context,
                                       boolean isDark) {
        this.inactiveSubscriptions = inactiveSubscriptions;
        this.context = context;
        this.isDark = isDark;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.subscription_layout, parent,
                false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InactiveSubscription inactiveSubscription = inactiveSubscriptions.get(position);
        if (inactiveSubscription == null) {
            return;
        }

        int primary = ContextCompat.getColor(context, isDark ? R.color.white : R.color.black);
        int secondary = ContextCompat.getColor(context, isDark ? R.color.grey_20 : R.color.grey_60);

        holder.planTv.setText(inactiveSubscription.getPlanTitle());
        holder.planTv.setTextColor(primary);
        holder.fromTv.setText(inactiveSubscription.getStartDate());
        holder.fromTv.setTextColor(secondary);
        holder.toTv.setText(inactiveSubscription.getExpireDate());
        holder.toTv.setTextColor(secondary);
        holder.sepTv.setTextColor(secondary);
        ImageViewCompat.setImageTintList(holder.iconIv, ColorStateList.valueOf(secondary));

        String status = inactiveSubscription.getStatus();
        if (status != null && !status.isEmpty()) {
            holder.statusTv.setVisibility(View.VISIBLE);
            holder.statusTv.setText(status);
            boolean isPositive = status.toLowerCase().contains("act") || status.toLowerCase().contains("ok");
            if (isPositive) {
                holder.statusTv.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_chip_status_accent));
                holder.statusTv.setTextColor(ContextCompat.getColor(context, R.color.white));
            } else {
                holder.statusTv.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_chip_status));
                holder.statusTv.setTextColor(ContextCompat.getColor(context,
                        isDark ? R.color.grey_20 : R.color.grey_60));
            }
        } else {
            holder.statusTv.setVisibility(View.GONE);
        }

        if (holder.itemView instanceof MaterialCardView) {
            MaterialCardView card = (MaterialCardView) holder.itemView;
            card.setStrokeWidth(0);
            card.setCardElevation(0f);
            if (!isDark) {
                card.setCardBackgroundColor(
                        ContextCompat.getColor(context, R.color.subscription_card_surface_light));
            }
        }
    }

    @Override
    public int getItemCount() {
        return inactiveSubscriptions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView planTv, fromTv, toTv, statusTv, sepTv;
        final ImageView iconIv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            planTv = itemView.findViewById(R.id.plan_tv);
            fromTv = itemView.findViewById(R.id.from_tv);
            toTv = itemView.findViewById(R.id.to_tv);
            statusTv = itemView.findViewById(R.id.status_tv);
            sepTv = itemView.findViewById(R.id.date_range_sep_tv);
            iconIv = itemView.findViewById(R.id.subscription_row_icon);
        }
    }
}
