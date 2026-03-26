package com.code.files.listener;

/**
 * Fragment hosts that use {@link com.code.files.utils.SearchBarHelper} in-place search
 * can collapse the search UI when the user re-selects the same bottom tab.
 */
public interface InPlaceSearchCollapsible {

    void collapseInPlaceSearchIfExpanded();
}
