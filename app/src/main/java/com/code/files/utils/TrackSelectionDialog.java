package com.code.files.utils;

import android.content.Context;

import androidx.annotation.OptIn;
import androidx.appcompat.app.AlertDialog;
import androidx.media3.common.C;
import androidx.media3.common.Player;
import androidx.media3.common.TrackGroup;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;
import androidx.media3.common.util.UnstableApi;

import com.google.common.collect.ImmutableList;

import java.util.ArrayList;
import java.util.List;

@OptIn(markerClass = UnstableApi.class)
public final class TrackSelectionDialog {

    private TrackSelectionDialog() {}

    public static void showForPlayer(Context context, Player player, String title) {
        Tracks tracks = player.getCurrentTracks();
        List<String> labels = new ArrayList<>();
        List<TrackGroup> trackGroups = new ArrayList<>();

        labels.add("Auto");

        for (Tracks.Group group : tracks.getGroups()) {
            int type = group.getType();
            if (type == C.TRACK_TYPE_AUDIO || type == C.TRACK_TYPE_VIDEO || type == C.TRACK_TYPE_TEXT) {
                for (int i = 0; i < group.length; i++) {
                    if (group.isTrackSupported(i)) {
                        trackGroups.add(group.getMediaTrackGroup());
                        String label = buildTrackLabel(group, i);
                        labels.add(label);
                    }
                }
            }
        }

        String[] items = labels.toArray(new String[0]);
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        player.setTrackSelectionParameters(
                                player.getTrackSelectionParameters()
                                        .buildUpon()
                                        .clearOverrides()
                                        .build());
                    } else {
                        int trackIndex = which - 1;
                        if (trackIndex < trackGroups.size()) {
                            TrackGroup group = trackGroups.get(trackIndex);
                            TrackSelectionOverride override =
                                    new TrackSelectionOverride(group, ImmutableList.of(0));
                            player.setTrackSelectionParameters(
                                    player.getTrackSelectionParameters()
                                            .buildUpon()
                                            .setOverrideForType(override)
                                            .build());
                        }
                    }
                })
                .show();
    }

    private static String buildTrackLabel(Tracks.Group group, int trackIndex) {
        String label = "";
        if (group.getTrackFormat(trackIndex).label != null) {
            label = group.getTrackFormat(trackIndex).label;
        } else if (group.getTrackFormat(trackIndex).language != null) {
            label = group.getTrackFormat(trackIndex).language;
        }

        int type = group.getType();
        if (type == C.TRACK_TYPE_VIDEO) {
            int width = group.getTrackFormat(trackIndex).width;
            int height = group.getTrackFormat(trackIndex).height;
            if (width > 0 && height > 0) {
                label += (label.isEmpty() ? "" : " - ") + width + "x" + height;
            }
        } else if (type == C.TRACK_TYPE_AUDIO) {
            int bitrate = group.getTrackFormat(trackIndex).bitrate;
            if (bitrate > 0) {
                label += (label.isEmpty() ? "" : " - ") + (bitrate / 1000) + " kbps";
            }
        }

        return label.isEmpty() ? "Track " + (trackIndex + 1) : label;
    }
}
