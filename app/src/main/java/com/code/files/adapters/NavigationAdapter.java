package com.code.files.adapters;

import androidx.core.content.ContextCompat;
import android.content.Context;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bigtvbox.mobile.R;
import com.code.files.models.NavigationModel;

import java.util.ArrayList;
import java.util.List;

public class NavigationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<NavigationModel> items = new ArrayList<>();
    private Context ctx;
    private OnItemClickListener mOnItemClickListener;
    NavigationAdapter.OriginalViewHolder viewHolder;
    private String menuStyle;
    private boolean isDark;
    /** Índice lógico del ítem seleccionado (para estilo list con secciones). */
    private int selectedLogicalIndex = 0;

    public interface OnItemClickListener {
        void onItemClick(View view, NavigationModel obj, int position, int logicalIndex, OriginalViewHolder holder);
    }

    public void setOnItemClickListener(final OnItemClickListener mItemClickListener) {
        this.mOnItemClickListener = mItemClickListener;
    }

    public void setSelectedLogicalIndex(int logicalIndex) {
        this.selectedLogicalIndex = logicalIndex;
    }

    /**
     * Actualiza el ítem seleccionado con notificación mínima (evita notifyDataSetChanged()).
     * Solo aplica a estilo list (no grid) y a items (no secciones).
     */
    public void setSelectedLogicalIndexAndNotify(int logicalIndex) {
        if (menuStyle != null && menuStyle.equals("grid")) {
            this.selectedLogicalIndex = logicalIndex;
            notifyDataSetChanged();
            return;
        }
        int prev = this.selectedLogicalIndex;
        if (prev == logicalIndex) return;
        this.selectedLogicalIndex = logicalIndex;
        int prevPos = findAdapterPositionByLogicalIndex(prev);
        int newPos = findAdapterPositionByLogicalIndex(logicalIndex);
        if (prevPos >= 0) notifyItemChanged(prevPos);
        if (newPos >= 0) notifyItemChanged(newPos);
    }

    private int findAdapterPositionByLogicalIndex(int logicalIndex) {
        if (items == null) return -1;
        for (int i = 0; i < items.size(); i++) {
            NavigationModel m = items.get(i);
            if (m == null || m.isSection()) continue;
            if (m.getLogicalIndex() == logicalIndex) return i;
        }
        return -1;
    }

    public NavigationAdapter(Context context, List<NavigationModel> items, String menuStyle) {
        this(context, items, menuStyle, false);
    }

    public NavigationAdapter(Context context, List<NavigationModel> items, String menuStyle, boolean isDark) {
        this.items = items;
        ctx = context;
        this.menuStyle = menuStyle;
        this.isDark = isDark;
    }

    @Override
    public int getItemViewType(int position) {
        if (menuStyle != null && menuStyle.equals("grid")) {
            return NavigationModel.TYPE_ITEM;
        }
        NavigationModel obj = items.get(position);
        return obj.isSection() ? NavigationModel.TYPE_SECTION : NavigationModel.TYPE_ITEM;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == NavigationModel.TYPE_SECTION) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.drawer_section_header, parent, false);
            return new SectionViewHolder(v);
        }
        View v;
        if (menuStyle != null && menuStyle.equals("grid")) {
            v = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_nav_view, parent, false);
        } else {
            v = LayoutInflater.from(parent.getContext()).inflate(R.layout.card_nav_view_2, parent, false);
        }
        return new OriginalViewHolder(v);
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
        NavigationModel obj = items.get(position);

        if (holder instanceof SectionViewHolder) {
            ((SectionViewHolder) holder).sectionTitle.setText(obj.getTitle());
            return;
        }

        final OriginalViewHolder itemHolder = (OriginalViewHolder) holder;
        if (menuStyle != null && menuStyle.equals("grid")) {
            bindGridItem(itemHolder, obj, position);
            return;
        }

        bindListItem(itemHolder, obj, position);
    }

    private void bindGridItem(final OriginalViewHolder holder, final NavigationModel obj, final int position) {
        if (position == 0) {
            viewHolder = holder;
            holder.cardView.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.colorPrimary));
            holder.name.setTextColor(ContextCompat.getColor(ctx, R.color.white));
        }
        holder.name.setText(obj.getTitle());
        holder.image.setImageResource(getImageId(ctx, obj.getImg()));
        holder.cardView.setOnClickListener(v -> {
            if (mOnItemClickListener != null) {
                mOnItemClickListener.onItemClick(v, obj, position, obj.getLogicalIndex() >= 0 ? obj.getLogicalIndex() : position, holder);
            }
        });
    }

    private void bindListItem(final OriginalViewHolder holder, final NavigationModel obj, final int position) {
        holder.name.setText(obj.getTitle());
        if (obj.getImg() != null) {
            holder.image.setImageResource(getImageId(ctx, obj.getImg()));
        }

        boolean selected = obj.getLogicalIndex() >= 0 && obj.getLogicalIndex() == selectedLogicalIndex;
        if (selected) {
            viewHolder = holder;
            int selectedBg = isDark ? R.drawable.bg_drawer_item_selected_dark : R.drawable.bg_drawer_item_selected_light;
            int activeColor = isDark ? R.color.bottomifyActiveColorDark : R.color.bottomifyActiveColorLight;
            holder.selectedLayout.setBackground(ContextCompat.getDrawable(ctx, selectedBg));
            holder.name.setTextColor(ContextCompat.getColor(ctx, activeColor));
            holder.image.setColorFilter(ContextCompat.getColor(ctx, activeColor));
        } else {
            holder.selectedLayout.setBackgroundColor(ContextCompat.getColor(ctx, android.R.color.transparent));
            if (obj.isSalir()) {
                holder.name.setTextColor(ContextCompat.getColor(ctx, R.color.red_600));
                holder.image.setColorFilter(ContextCompat.getColor(ctx, R.color.red_600));
            } else {
                int passiveColor = isDark ? R.color.bottomifyPassiveColorDark : R.color.bottomifyPassiveColorLight;
                holder.name.setTextColor(ContextCompat.getColor(ctx, passiveColor));
                holder.image.setColorFilter(ContextCompat.getColor(ctx, passiveColor));
            }
        }

        holder.itemLayout.setOnClickListener(v -> {
            if (obj.isSection()) return;
            if (mOnItemClickListener != null) {
                int logicalIndex = obj.getLogicalIndex() >= 0 ? obj.getLogicalIndex() : position;
                mOnItemClickListener.onItemClick(v, obj, position, logicalIndex, holder);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView sectionTitle;

        SectionViewHolder(View v) {
            super(v);
            sectionTitle = v.findViewById(R.id.section_title);
        }
    }

    public class OriginalViewHolder extends RecyclerView.ViewHolder {

        public ImageView image;
        public TextView name;
        public CardView cardView;
        public LinearLayout itemLayout;
        public LinearLayout selectedLayout;

        public OriginalViewHolder(View v) {
            super(v);
            image = v.findViewById(R.id.image);
            name = v.findViewById(R.id.name);

            if (menuStyle != null && menuStyle.equals("grid")) {
                cardView = v.findViewById(R.id.card_view_home);
                itemLayout = null;
                selectedLayout = null;
            } else {
                itemLayout = v.findViewById(R.id.item_layout);
                selectedLayout = v.findViewById(R.id.selected_layout);
                cardView = null;
            }
        }
    }

    public void chanColor(NavigationAdapter.OriginalViewHolder holder, int pos, int bgColor) {
        if (menuStyle != null && menuStyle.equals("grid")) {
            if (pos != 0 && viewHolder != null) {
                viewHolder.cardView.setCardBackgroundColor(ContextCompat.getColor(ctx, bgColor));
                viewHolder.name.setTextColor(ContextCompat.getColor(ctx, R.color.grey_60));
            }
            if (holder != null) {
                holder.cardView.setCardBackgroundColor(ContextCompat.getColor(ctx, bgColor));
                holder.name.setTextColor(ContextCompat.getColor(ctx, R.color.grey_60));
            }
            return;
        }

        int passiveColor = isDark ? R.color.bottomifyPassiveColorDark : R.color.bottomifyPassiveColorLight;
        if (pos != selectedLogicalIndex && viewHolder != null) {
            viewHolder.name.setTextColor(ContextCompat.getColor(ctx, passiveColor));
            viewHolder.selectedLayout.setBackgroundColor(ContextCompat.getColor(ctx, android.R.color.transparent));
            if (viewHolder.image != null) {
                viewHolder.image.clearColorFilter();
                viewHolder.image.setColorFilter(ContextCompat.getColor(ctx, passiveColor));
            }
        }
        if (holder != null) {
            holder.name.setTextColor(ContextCompat.getColor(ctx, passiveColor));
            holder.selectedLayout.setBackgroundColor(ContextCompat.getColor(ctx, android.R.color.transparent));
            if (holder.image != null) {
                holder.image.clearColorFilter();
                holder.image.setColorFilter(ContextCompat.getColor(ctx, passiveColor));
            }
        }
    }

    public static int getImageId(Context context, String imageName) {
        if (imageName == null) return 0;
        return context.getResources().getIdentifier("drawable/" + imageName, null, context.getPackageName());
    }
}
