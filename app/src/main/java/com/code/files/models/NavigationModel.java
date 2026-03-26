package com.code.files.models;

public class NavigationModel {

    public static final int TYPE_ITEM = 0;
    public static final int TYPE_SECTION = 1;

    private String img;
    private String title;
    /** true = section header (EXPLORAR, MI CUENTA) */
    private boolean section;
    /** logical index for click handling (0-9); -1 for sections */
    private int logicalIndex;
    /** true = "Salir" item, icon and text in red */
    private boolean salir;

    public NavigationModel(String img, String title) {
        this.img = img;
        this.title = title;
        this.section = false;
        this.logicalIndex = -1;
        this.salir = false;
    }

    /** Section header (EXPLORAR, MI CUENTA). */
    public static NavigationModel section(String title) {
        NavigationModel m = new NavigationModel(null, title);
        m.section = true;
        return m;
    }

    /** Menu item with optional logical index and salir flag. */
    public static NavigationModel item(String img, String title, int logicalIndex, boolean salir) {
        NavigationModel m = new NavigationModel(img, title);
        m.logicalIndex = logicalIndex;
        m.salir = salir;
        return m;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isSection() {
        return section;
    }

    public void setSection(boolean section) {
        this.section = section;
    }

    public int getLogicalIndex() {
        return logicalIndex;
    }

    public void setLogicalIndex(int logicalIndex) {
        this.logicalIndex = logicalIndex;
    }

    public boolean isSalir() {
        return salir;
    }

    public void setSalir(boolean salir) {
        this.salir = salir;
    }
}
