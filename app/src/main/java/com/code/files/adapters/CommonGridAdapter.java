package com.code.files.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.LayoutRes;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.code.files.DetailsActivity;
import com.code.files.LoginActivity;
import com.bigtvbox.mobile.R;
import com.code.files.models.CommonModels;

import com.code.files.utils.ItemAnimation;
import com.code.files.utils.PreferenceUtils;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class CommonGridAdapter extends RecyclerView.Adapter<CommonGridAdapter.OriginalViewHolder> {
    private List<CommonModels> items = new ArrayList<>();
    private Context ctx;
    private boolean isMandatoryLogin = false;
    private final @LayoutRes int itemLayoutResId;
    private int lastPosition = -1;
    private boolean on_attach = true;
    private int animation_type = 2;

    public CommonGridAdapter(Context context, List<CommonModels> items, boolean isMandatoryLogin) {
        this(context, items, isMandatoryLogin, R.layout.item_grid_image_albums);
    }

    /**
     * @param itemLayoutResId layout for each grid cell; use {@code R.layout.item_grid_search_result} to match search.
     */
    public CommonGridAdapter(Context context, List<CommonModels> items, boolean isMandatoryLogin,
                             @LayoutRes int itemLayoutResId) {
        this.items = items;
        ctx = context;
        this.isMandatoryLogin = isMandatoryLogin;
        this.itemLayoutResId = itemLayoutResId;
    }


    @Override
    public CommonGridAdapter.OriginalViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        CommonGridAdapter.OriginalViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(itemLayoutResId, parent, false);
        vh = new OriginalViewHolder(v);
        return vh;

    }

    @Override
    public void onBindViewHolder(CommonGridAdapter.OriginalViewHolder holder, final int position) {
        final CommonModels obj = items.get(position);

//        holder.qualityTv.setText(obj.getQuality());
//        holder.releaseDateTv.setText(obj.getReleaseDate());
        holder.name.setText(obj.getTitle());

        Picasso.get().load(obj.getImageUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black).into(holder.image);

        View.OnClickListener openDetails = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ctx == null || obj == null) return;
                String videoId = obj.getId();
                if (videoId == null || videoId.isEmpty()) {
                    Log.w(CommonGridAdapter.class.getSimpleName(), "Video without id, ignoring click");
                    return;
                }
                try {
                    if (isMandatoryLogin) {
                        if (PreferenceUtils.isLoggedIn(ctx)) {
                            goToDetailsActivity(obj);
                        } else {
                            startLogin(ctx);
                        }
                    } else {
                        goToDetailsActivity(obj);
                    }
                } catch (Exception e) {
                    Log.e(CommonGridAdapter.class.getSimpleName(), "Error opening video", e);
                }
            }
        };
        holder.itemView.setOnClickListener(openDetails);
        holder.lyt_parent.setOnClickListener(openDetails);

        setAnimation(holder.itemView, position);


    }



    private void goToDetailsActivity(CommonModels obj) {
        if (ctx == null || obj == null) return;
        String vType = obj.getVideoType() != null ? obj.getVideoType() : "movie";
        String id = obj.getId();
        if (id == null || id.isEmpty()) return;
        Intent intent = new Intent(ctx, DetailsActivity.class);
        intent.putExtra("vType", vType);
        intent.putExtra("id", id);
        if (ctx instanceof Activity) {
            ((Activity) ctx).startActivity(intent);
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        }
    }

    private void startLogin(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        if (context instanceof Activity) {
            ((Activity) context).startActivity(intent);
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {

        public ImageView image;
        public TextView name, qualityTv, releaseDateTv;
        public View lyt_parent;

        public View view;

        public CardView cardView;

        public OriginalViewHolder(View v) {
            super(v);
            view = v;
            image = v.findViewById(R.id.image);
            name = v.findViewById(R.id.name);
            lyt_parent = v.findViewById(R.id.lyt_parent);
            if (lyt_parent == null) {
                lyt_parent = v;
            }
            qualityTv = v.findViewById(R.id.quality_tv);
//            releaseDateTv = v.findViewById(R.id.release_date_tv);
            cardView = v.findViewById(R.id.top_layout);
        }

    }


    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                on_attach = false;
                super.onScrollStateChanged(recyclerView, newState);
            }

        });

        super.onAttachedToRecyclerView(recyclerView);
    }

    private void setAnimation(View view, int position) {
        if (position > lastPosition) {
            ItemAnimation.animate(view, on_attach ? position : -1, animation_type);
            lastPosition = position;
        }
    }

}