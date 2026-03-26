package com.code.files.adapters;


import static com.code.files.utils.MyAppClass.getContext;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.github.islamkhsh.CardSliderAdapter;
import com.makeramen.roundedimageview.RoundedImageView;
import com.code.files.DetailsActivity;
import com.code.files.LoginActivity;
import com.bigtvbox.mobile.R;
import com.code.files.WebViewActivity;
import com.code.files.models.home_content.Slide;
import com.code.files.utils.PreferenceUtils;
import com.squareup.picasso.Picasso;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;


public class SliderAdapter extends CardSliderAdapter<Slide> {
    private static final String TAG = SliderAdapter.class.getSimpleName();
    private final boolean isMandatoryLogin;
    /** Si no es null, se usa para startActivity y se evita crash por context. */
    private final Activity hostActivity;

    public SliderAdapter(@NotNull ArrayList<Slide> items, boolean isMandatoryLogin) {
        this(items, isMandatoryLogin, null);
    }

    public SliderAdapter(@NotNull ArrayList<Slide> items, boolean isMandatoryLogin, Activity hostActivity) {
        super(items);
        this.isMandatoryLogin = isMandatoryLogin;
        this.hostActivity = hostActivity;
    }

    @Override
    public void bindView(int i, @NotNull View view, @Nullable final Slide slide) {
        if (slide == null) return;
        TextView textView = view.findViewById(R.id.textView);
        TextView descriptionTv = view.findViewById(R.id.description_tv);
        if (slide.getTitle() != null) textView.setText(slide.getTitle());
        textView.setVisibility(android.view.View.VISIBLE);
        if (descriptionTv != null) {
            String desc = slide.getDescription();
            if (desc != null && !desc.trim().isEmpty()) {
                descriptionTv.setText(desc);
                descriptionTv.setVisibility(android.view.View.VISIBLE);
            } else {
                descriptionTv.setVisibility(android.view.View.GONE);
            }
        }
        RoundedImageView imageView = view.findViewById(R.id.imageview);
        String imgLink = slide.getImageLink();
        if (imgLink != null && !imgLink.isEmpty()) {
            Picasso.get().load(imgLink).placeholder(R.drawable.placeholder_black).error(R.drawable.placeholder_black).into(imageView);
        } else {
            imageView.setImageResource(R.drawable.placeholder_black);
        }
        View lyt_parent = view.findViewById(R.id.lyt_parent);
        lyt_parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Context ctx = hostActivity != null ? hostActivity : getContext();
                if (ctx == null) return;
                String actionType = slide.getActionType();
                String actionId = slide.getActionId();
                String actionUrl = slide.getActionUrl();
                if (actionType == null) actionType = "";
                try {
                    if ("tvseries".equalsIgnoreCase(actionType) || "movie".equalsIgnoreCase(actionType)) {
                        if (actionId == null || actionId.isEmpty()) return;
                        if (isMandatoryLogin) {
                            if (PreferenceUtils.isLoggedIn(ctx)) {
                                startDetails(ctx, actionType, actionId);
                            } else {
                                startLogin(ctx);
                            }
                        } else {
                            startDetails(ctx, actionType, actionId);
                        }
                    } else if ("webview".equalsIgnoreCase(actionType)) {
                        if (actionUrl != null && !actionUrl.isEmpty()) {
                            Intent intent = new Intent(ctx, WebViewActivity.class);
                            intent.putExtra("url", actionUrl);
                            if (!(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            ctx.startActivity(intent);
                        }
                    } else if ("external_browser".equalsIgnoreCase(actionType)) {
                        if (actionUrl != null && !actionUrl.isEmpty()) {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(actionUrl));
                            if (!(ctx instanceof Activity)) browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            ctx.startActivity(browserIntent);
                        }
                    } else if ("tv".equalsIgnoreCase(actionType)) {
                        if (actionId == null || actionId.isEmpty()) return;
                        if (isMandatoryLogin) {
                            if (PreferenceUtils.isLoggedIn(ctx)) {
                                startDetails(ctx, actionType, actionId);
                            } else {
                                startLogin(ctx);
                            }
                        } else {
                            startDetails(ctx, actionType, actionId);
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error on slide click", e);
                }
            }
        });
    }

    private void startDetails(Context ctx, String vType, String id) {
        Intent intent = new Intent(ctx, DetailsActivity.class);
        intent.putExtra("vType", vType);
        intent.putExtra("id", id);
        if (!(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    private void startLogin(Context ctx) {
        Intent intent = new Intent(ctx, LoginActivity.class);
        if (!(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }


    @Override
    public int getItemContentLayout(int i) {
        return R.layout.slider_item;
    }
}
