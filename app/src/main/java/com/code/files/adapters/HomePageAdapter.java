package com.code.files.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.balysv.materialripple.MaterialRippleLayout;
import com.code.files.DetailsActivity;
import com.code.files.LoginActivity;
import com.bigtvbox.mobile.R;
import com.code.files.models.CommonModels;

import com.code.files.utils.ItemAnimation;
import com.code.files.utils.PreferenceUtils;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

/**
 * Si se pasa videoClickListener != null, el adapter solo notifica el click y quien abre Login/Details
 * es quien tiene el contexto (p. ej. el Fragment con getActivity()). Así se evita crash por context.
 */
public class HomePageAdapter extends RecyclerView.Adapter<HomePageAdapter.OriginalViewHolder> {

    public interface OnVideoClickListener {
        void onVideoClick(String vType, String id);
    }

    private List<CommonModels> items = new ArrayList<>();
    private Context ctx;
    private int lastPosition = -1;
    private boolean on_attach = true;
    private int animation_type = 2;
    private boolean isMandatoryLogin = false;
    private final OnVideoClickListener videoClickListener;

    public HomePageAdapter(Context context, List<CommonModels> items, boolean isMandatoryLogin) {
        this(context, items, isMandatoryLogin, null);
    }

    public HomePageAdapter(Context context, List<CommonModels> items, boolean isMandatoryLogin, OnVideoClickListener videoClickListener) {
        this.items = items;
        ctx = context;
        this.isMandatoryLogin = isMandatoryLogin;
        this.videoClickListener = videoClickListener;
    }


    @Override
    public HomePageAdapter.OriginalViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        HomePageAdapter.OriginalViewHolder vh;
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_home_view, parent, false);
        vh = new HomePageAdapter.OriginalViewHolder(v);
        return vh;
    }

    @Override
    public void onBindViewHolder(final HomePageAdapter.OriginalViewHolder holder, final int position) {

        final CommonModels obj = items.get(position);
        holder.name.setText(obj.getTitle());
        Picasso.get().load(obj.getImageUrl()).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black).into(holder.image);

        // Subtitle: e.g. "Película • 2020" or "Serie • 2019"
        String sub = buildSubtitle(obj);
        if (sub != null && !sub.isEmpty()) {
            holder.subtitleTv.setText(sub);
            holder.subtitleTv.setVisibility(View.VISIBLE);
        } else {
            holder.subtitleTv.setVisibility(View.GONE);
        }



        // Click on whole card (itemView) so tapping title or image opens the video
        View.OnClickListener openVideo = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (obj == null) return;
                String vType = obj.getVideoType();
                String videoId = obj.getId();
                if (videoId == null || videoId.isEmpty()) {
                    Log.w(HomePageAdapter.class.getSimpleName(), "Video without id, ignoring click");
                    return;
                }
                if (vType == null) vType = "movie";

                if (videoClickListener != null) {
                    videoClickListener.onVideoClick(vType, videoId);
                    return;
                }

                if (ctx == null) return;
                try {
                    if (isMandatoryLogin) {
                        if (PreferenceUtils.isLoggedIn(ctx)) {
                            openDetails(ctx, vType, videoId);
                        } else {
                            openLogin(ctx);
                        }
                    } else {
                        openDetails(ctx, vType, videoId);
                    }
                } catch (Exception e) {
                    Log.e(HomePageAdapter.class.getSimpleName(), "Error opening video", e);
                }
            }
        };
        holder.itemView.setOnClickListener(openVideo);
        holder.lyt_parent.setOnClickListener(openVideo);

        setAnimation(holder.itemView, position);

    }


    public void updateData(List<CommonModels> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {

        public ImageView image;
        public TextView name, subtitleTv;
        public MaterialRippleLayout lyt_parent;

        public OriginalViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.image);
            name = v.findViewById(R.id.name);
            subtitleTv = v.findViewById(R.id.subtitle_tv);
            lyt_parent = v.findViewById(R.id.lyt_parent);
        }
    }

    private static String buildSubtitle(CommonModels obj) {
        String type = obj.getVideoType();
        String release = obj.getReleaseDate();
        if (release != null && !release.trim().isEmpty()) {
            String year = release.length() >= 4 ? release.substring(0, 4) : release;
            if (type != null && !type.trim().isEmpty()) {
                String label = "movie".equalsIgnoreCase(type) ? "Película" : "Serie";
                return label + " • " + year;
            }
            return year;
        }
        if (type != null && !type.trim().isEmpty()) {
            return "movie".equalsIgnoreCase(type) ? "Película" : "Serie";
        }
        return null;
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

    /** Abre DetailsActivity; usa Activity para startActivity o FLAG_ACTIVITY_NEW_TASK si el context no es una Activity (evita crash). */
    private void openDetails(Context context, String vType, String id) {
        Intent intent = new Intent(context, DetailsActivity.class);
        intent.putExtra("vType", vType);
        intent.putExtra("id", id);
        if (context instanceof Activity) {
            ((Activity) context).startActivity(intent);
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }

    /** Abre LoginActivity; mismo criterio que openDetails para evitar crash por context. */
    private void openLogin(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        if (context instanceof Activity) {
            ((Activity) context).startActivity(intent);
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }

}
