
package com.code.files.models.home_content;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Slide {

    @SerializedName("id")
    @Expose
    private String id;
    @SerializedName("title")
    @Expose
    private String title;
    @SerializedName("description")
    @Expose
    private String description;
    @SerializedName(value = "image_link", alternate = {"image", "thumb", "thumbnail_url", "poster_url"})
    @Expose
    private String imageLink;
    @SerializedName("slug")
    @Expose
    private String slug;
    @SerializedName(value = "action_type", alternate = {"type"})
    @Expose
    private String actionType;
    @SerializedName("action_btn_text")
    @Expose
    private String actionBtnText;
    @SerializedName(value = "action_id", alternate = {"live_tv_id"})
    @Expose
    private String actionId;
    @SerializedName("action_url")
    @Expose
    private String actionUrl;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageLink() {
        return imageLink;
    }

    public void setImageLink(String imageLink) {
        this.imageLink = imageLink;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getActionBtnText() {
        return actionBtnText;
    }

    public void setActionBtnText(String actionBtnText) {
        this.actionBtnText = actionBtnText;
    }

    /** Returns actionId, or id as fallback when API sends "id" for the action. */
    public String getActionId() {
        return actionId != null && !actionId.isEmpty() ? actionId : id;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

}
