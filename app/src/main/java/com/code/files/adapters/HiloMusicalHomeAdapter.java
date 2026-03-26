package com.code.files.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.code.files.DetailsActivity;
import com.code.files.LoginActivity;
import com.bigtvbox.mobile.R;
import com.code.files.models.CommonModels;
import com.code.files.utils.PreferenceUtils;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for "Hilo Musical" section: circular image + label below.
 * Uses same data and click logic as HomePageAdapter (opens Details or Login).
 */
public class HiloMusicalHomeAdapter extends RecyclerView.Adapter<HiloMusicalHomeAdapter.ViewHolder> {

    private final List<CommonModels> items = new ArrayList<>();
    private final boolean isMandatoryLogin;
    private final HomePageAdapter.OnVideoClickListener videoClickListener;

    public HiloMusicalHomeAdapter(boolean isMandatoryLogin, HomePageAdapter.OnVideoClickListener videoClickListener) {
        this.isMandatoryLogin = isMandatoryLogin;
        this.videoClickListener = videoClickListener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_home_circle_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        CommonModels obj = items.get(position);
        if (obj == null) return;
        holder.name.setText(obj.getTitle());
        Picasso.get().load(obj.getImageUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black).into(holder.image);

        View.OnClickListener openVideo = v -> {
            if (obj == null) return;
            String vType = obj.getVideoType();
            String videoId = obj.getId();
            if (videoId == null || videoId.isEmpty()) return;
            if (vType == null) vType = "movie";

            if (videoClickListener != null) {
                videoClickListener.onVideoClick(vType, videoId);
                return;
            }
            Context ctx = holder.itemView.getContext();
            if (ctx == null) return;
            try {
                if (isMandatoryLogin && !PreferenceUtils.isLoggedIn(ctx)) {
                    Intent intent = new Intent(ctx, LoginActivity.class);
                    if (ctx instanceof Activity) {
                        ((Activity) ctx).startActivity(intent);
                    } else {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ctx.startActivity(intent);
                    }
                } else {
                    Intent intent = new Intent(ctx, DetailsActivity.class);
                    intent.putExtra("vType", vType);
                    intent.putExtra("id", videoId);
                    if (ctx instanceof Activity) {
                        ((Activity) ctx).startActivity(intent);
                    } else {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        ctx.startActivity(intent);
                    }
                }
            } catch (Exception e) {
                Log.e(HiloMusicalHomeAdapter.class.getSimpleName(), "Error opening video", e);
            }
        };
        holder.itemView.setOnClickListener(openVideo);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void replaceItems(List<CommonModels> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final RoundedImageView image;
        final TextView name;

        ViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.image);
            name = v.findViewById(R.id.name);
        }
    }
}
