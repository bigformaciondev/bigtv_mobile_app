package com.code.files.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.code.files.ItemMovieActivity;
import com.bigtvbox.mobile.R;
import com.code.files.models.CommonModels;
import com.code.files.models.GenreModel;
import com.code.files.utils.ItemAnimation;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para la sección "a la carta": lista vertical de categorías,
 * cada una con un carrusel horizontal de vídeos.
 * No inicia actividades para vídeos: solo notifica al listener.
 * "Ver más" sí abre ItemMovieActivity usando la Activity del host.
 */
public class GenreHomeAdapter extends RecyclerView.Adapter<GenreHomeAdapter.OriginalViewHolder> {

    private final List<GenreModel> items = new ArrayList<>();
    private final boolean isMandatoryLogin;
    private final Activity hostActivity;
    private final HomePageAdapter.OnVideoClickListener videoClickListener;

    private int lastPosition = -1;
    private boolean on_attach = true;
    private static final int ANIMATION_TYPE = 2;

    public GenreHomeAdapter(List<GenreModel> items, boolean isMandatoryLogin,
                            Activity hostActivity, HomePageAdapter.OnVideoClickListener videoClickListener) {
        this.isMandatoryLogin = isMandatoryLogin;
        this.hostActivity = hostActivity;
        this.videoClickListener = videoClickListener;
        if (items != null) {
            this.items.addAll(items);
        }
    }

    @Override
    public OriginalViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_genre_home, parent, false);
        return new OriginalViewHolder(v);
    }

    @Override
    public void onBindViewHolder(OriginalViewHolder holder, int position) {
        GenreModel genre = items.get(position);
        if (genre == null) return;

        holder.name.setText(genre.getName() != null ? genre.getName() : "");

        List<CommonModels> videoList = genre.getList();
        if (videoList == null) {
            videoList = new ArrayList<>();
        }
        if (holder.innerAdapter != null) {
            holder.innerAdapter.updateData(videoList);
        }

        holder.btnMore.setOnClickListener(v -> {
            if (hostActivity == null || hostActivity.isFinishing()) return;
            String genreId = genre.getId();
            String title = genre.getName();
            Intent intent = new Intent(hostActivity, ItemMovieActivity.class);
            intent.putExtra("id", genreId != null ? genreId : "");
            intent.putExtra("title", title != null ? title : "");
            intent.putExtra("type", "genre");
            hostActivity.startActivity(intent);
        });

        ItemAnimation.animate(holder.itemView, on_attach ? position : -1, ANIMATION_TYPE);
        if (position > lastPosition) lastPosition = position;
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void replaceItems(List<GenreModel> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final RecyclerView recyclerView;
        final Button btnMore;
        final HomePageAdapter innerAdapter;

        OriginalViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.tv_name);
            recyclerView = v.findViewById(R.id.recyclerView);
            btnMore = v.findViewById(R.id.btn_more);

            Context ctx = v.getContext();
            recyclerView.setLayoutManager(new LinearLayoutManager(ctx, LinearLayoutManager.HORIZONTAL, false));
            recyclerView.setHasFixedSize(true);
            recyclerView.setNestedScrollingEnabled(false);
            innerAdapter = new HomePageAdapter(ctx, new ArrayList<>(), isMandatoryLogin, videoClickListener);
            recyclerView.setAdapter(innerAdapter);
        }
    }

    @Override
    public void onAttachedToRecyclerView(RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                on_attach = false;
            }
        });
    }
}
