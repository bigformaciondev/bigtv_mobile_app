package com.code.files.utils;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bigtvbox.mobile.R;
import com.code.files.MainActivity;
import com.code.files.SearchResultActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;

import java.util.Calendar;

/**
 * Helper for inline search in the toolbar. Expands the search bar to show an EditText
 * instead of navigating to SearchActivity.
 */
public final class SearchBarHelper {

    private static final long DEBOUNCE_MS = 400;

    private SearchBarHelper() {}

    /**
     * Callback for in-place search: invoked when a search should be performed.
     */
    public interface InPlaceSearchCallback {
        void onSearch(String query);
    }

    /**
     * Sets up the search bar: configures the lupa click to expand, and the EditText/close
     * listeners for when expanded. Call this once from onViewCreated.
     */
    public static void setupSearchBar(CardView searchBar, MainActivity activity) {
        if (searchBar == null || activity == null) return;

        ImageButton searchIv = searchBar.findViewById(R.id.search_iv);
        ImageButton searchCloseIv = searchBar.findViewById(R.id.search_close_iv);
        TextView pageTitleTv = searchBar.findViewById(R.id.page_title_tv);
        LinearLayout searchModeLayout = searchBar.findViewById(R.id.search_mode_layout);
        EditText searchEditText = searchBar.findViewById(R.id.search_edit_text);

        if (searchIv == null || searchCloseIv == null || pageTitleTv == null
                || searchModeLayout == null || searchEditText == null) {
            return;
        }

        // Apply dark mode colors to search EditText and close icon when in dark mode
        if (activity.isDark) {
            searchEditText.setTextColor(ContextCompat.getColor(activity, R.color.white));
            searchEditText.setHintTextColor(ContextCompat.getColor(activity, R.color.grey_60));
            searchCloseIv.setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_close));
        }

        searchIv.setOnClickListener(v -> expandSearchBar(searchBar, activity));

        searchCloseIv.setOnClickListener(v -> collapseSearchBar(searchBar, activity));

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchBar, activity);
                return true;
            }
            return false;
        });
    }

    /**
     * Expands the search bar: hides title and lupa, shows EditText and close button,
     * focuses the EditText and opens the keyboard.
     */
    public static void expandSearchBar(CardView searchBar, MainActivity activity) {
        if (searchBar == null || activity == null) return;

        ImageButton searchIv = searchBar.findViewById(R.id.search_iv);
        ImageButton searchCloseIv = searchBar.findViewById(R.id.search_close_iv);
        TextView pageTitleTv = searchBar.findViewById(R.id.page_title_tv);
        LinearLayout searchModeLayout = searchBar.findViewById(R.id.search_mode_layout);
        EditText searchEditText = searchBar.findViewById(R.id.search_edit_text);

        if (searchIv == null || searchCloseIv == null || pageTitleTv == null
                || searchModeLayout == null || searchEditText == null) {
            return;
        }

        pageTitleTv.setVisibility(View.GONE);
        searchIv.setVisibility(View.GONE);
        searchModeLayout.setVisibility(View.VISIBLE);
        searchCloseIv.setVisibility(View.VISIBLE);

        searchEditText.setText("");
        searchEditText.requestFocus();
        showKeyboard(activity, searchEditText);
    }

    private static void collapseSearchBar(CardView searchBar, MainActivity activity) {
        if (searchBar == null || activity == null) return;

        ImageButton searchIv = searchBar.findViewById(R.id.search_iv);
        ImageButton searchCloseIv = searchBar.findViewById(R.id.search_close_iv);
        TextView pageTitleTv = searchBar.findViewById(R.id.page_title_tv);
        LinearLayout searchModeLayout = searchBar.findViewById(R.id.search_mode_layout);
        EditText searchEditText = searchBar.findViewById(R.id.search_edit_text);

        if (searchIv == null || searchCloseIv == null || pageTitleTv == null
                || searchModeLayout == null || searchEditText == null) {
            return;
        }

        searchModeLayout.setVisibility(View.GONE);
        searchCloseIv.setVisibility(View.GONE);
        pageTitleTv.setVisibility(View.VISIBLE);
        searchIv.setVisibility(View.VISIBLE);

        searchEditText.clearFocus();
        hideKeyboard(activity, searchEditText);
    }

    private static void performSearch(CardView searchBar, MainActivity activity) {
        if (searchBar == null || activity == null) return;

        EditText searchEditText = searchBar.findViewById(R.id.search_edit_text);
        if (searchEditText == null) return;

        String query = searchEditText.getText() != null
                ? searchEditText.getText().toString().trim()
                : "";

        if (TextUtils.isEmpty(query)) {
            new ToastMsg(activity).toastIconError(activity.getResources().getString(R.string.searcHError_message));
            return;
        }

        if (!new NetworkInst(activity).isNetworkAvailable()) {
            new ToastMsg(activity).toastIconError(activity.getResources().getString(R.string.no_internet));
            return;
        }

        collapseSearchBar(searchBar, activity);

        Intent intent = new Intent(activity, SearchResultActivity.class);
        intent.putExtra("q", query);
        // Parámetros requeridos por la API: buscar en películas y series, sin filtros de año
        intent.putExtra("type", "movietvserieslive");
        intent.putExtra("range_from", 1900);
        intent.putExtra("range_to", Calendar.getInstance().get(Calendar.YEAR));
        intent.putExtra("tv_category_id", 0);
        intent.putExtra("genre_id", 0);
        intent.putExtra("country_id", 0);
        activity.startActivity(intent);
    }

    private static void showKeyboard(Activity activity, View view) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private static void hideKeyboard(Activity activity, View view) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    /**
     * Sets up the search bar for in-place search: results in the same page.
     * Uses TextWatcher with debounce only; no Enter/IME action (búsqueda automática al escribir).
     */
    public static void setupSearchBarInPlace(
            CardView searchBar,
            MainActivity activity,
            View mainContentContainer,
            View searchResultsInclude,
            InPlaceSearchCallback callback) {
        if (searchBar == null || activity == null || mainContentContainer == null
                || searchResultsInclude == null || callback == null) return;

        ImageButton searchIv = searchBar.findViewById(R.id.search_iv);
        ImageButton searchCloseIv = searchBar.findViewById(R.id.search_close_iv);
        TextView pageTitleTv = searchBar.findViewById(R.id.page_title_tv);
        LinearLayout searchModeLayout = searchBar.findViewById(R.id.search_mode_layout);
        EditText searchEditText = searchBar.findViewById(R.id.search_edit_text);

        if (searchIv == null || searchCloseIv == null || pageTitleTv == null
                || searchModeLayout == null || searchEditText == null) {
            return;
        }

        if (activity.isDark) {
            searchEditText.setTextColor(ContextCompat.getColor(activity, R.color.white));
            searchEditText.setHintTextColor(ContextCompat.getColor(activity, R.color.grey_60));
            searchCloseIv.setImageDrawable(ContextCompat.getDrawable(activity, R.drawable.ic_close));
        }

        // Sin acción Enter: la búsqueda es automática al escribir; el teclado no muestra "Buscar"
        searchEditText.setImeOptions(EditorInfo.IME_ACTION_NONE);

        // Consumir Enter/IME para evitar que el evento propague al RecyclerView y abra un video
        searchEditText.setOnEditorActionListener((v, actionId, event) -> true);
        searchEditText.setOnKeyListener((v, keyCode, event) -> {
            boolean isEnterLike = keyCode == KeyEvent.KEYCODE_ENTER
                    || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER
                    || keyCode == KeyEvent.KEYCODE_DPAD_CENTER;
            boolean isDownOrUp = event.getAction() == KeyEvent.ACTION_DOWN
                    || event.getAction() == KeyEvent.ACTION_UP;
            if (isEnterLike && isDownOrUp) {
                v.requestFocus();
                return true;
            }
            return false;
        });

        searchIv.setOnClickListener(v -> expandSearchBar(searchBar, activity));

        searchCloseIv.setOnClickListener(v -> collapseSearchBarInPlace(searchBar, activity,
                mainContentContainer, searchResultsInclude));

        Handler debounceHandler = new Handler(Looper.getMainLooper());
        final Runnable[] pendingRunnable = new Runnable[1];

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (pendingRunnable[0] != null) {
                    debounceHandler.removeCallbacks(pendingRunnable[0]);
                }
                String query = s != null ? s.toString().trim() : "";
                if (query.isEmpty()) {
                    mainContentContainer.setVisibility(View.VISIBLE);
                    searchResultsInclude.setVisibility(View.GONE);
                    return;
                }
                String q = query;
                pendingRunnable[0] = () -> {
                    if (q.isEmpty()) return;
                    if (!new NetworkInst(activity).isNetworkAvailable()) {
                        new ToastMsg(activity).toastIconError(activity.getResources().getString(R.string.no_internet));
                        return;
                    }
                    mainContentContainer.setVisibility(View.GONE);
                    searchResultsInclude.setVisibility(View.VISIBLE);
                    callback.onSearch(q);
                };
                debounceHandler.postDelayed(pendingRunnable[0], DEBOUNCE_MS);
            }
        });
    }

    /**
     * Collapses the search bar and shows main content (hides search results).
     * Use when fragment loses visibility (e.g. onPause) to auto-close search on tab change.
     */
    public static void collapseSearchBarInPlace(CardView searchBar, MainActivity activity,
            View mainContentContainer, View searchResultsInclude) {
        collapseSearchBar(searchBar, activity);
        if (mainContentContainer != null) mainContentContainer.setVisibility(View.VISIBLE);
        if (searchResultsInclude != null) searchResultsInclude.setVisibility(View.GONE);
    }

    /**
     * Shows loading state (shimmer) in the search results area.
     */
    public static void showSearchLoading(View searchResultsInclude) {
        if (searchResultsInclude == null) return;
        ShimmerFrameLayout shimmer = searchResultsInclude.findViewById(R.id.search_results_shimmer);
        RecyclerView rv = searchResultsInclude.findViewById(R.id.search_results_rv);
        View empty = searchResultsInclude.findViewById(R.id.search_results_empty);
        if (shimmer != null) {
            shimmer.setVisibility(View.VISIBLE);
            shimmer.startShimmer();
        }
        if (rv != null) rv.setVisibility(View.GONE);
        if (empty != null) empty.setVisibility(View.GONE);
    }

    /**
     * Shows the search results RecyclerView and hides loading/empty.
     */
    public static void showSearchResults(View searchResultsInclude) {
        if (searchResultsInclude == null) return;
        ShimmerFrameLayout shimmer = searchResultsInclude.findViewById(R.id.search_results_shimmer);
        RecyclerView rv = searchResultsInclude.findViewById(R.id.search_results_rv);
        View empty = searchResultsInclude.findViewById(R.id.search_results_empty);
        if (shimmer != null) {
            shimmer.stopShimmer();
            shimmer.setVisibility(View.GONE);
        }
        if (rv != null) rv.setVisibility(View.VISIBLE);
        if (empty != null) empty.setVisibility(View.GONE);
    }

    /**
     * Shows the empty state ("No se ha encontrado videos") and hides loading/results.
     */
    public static void showSearchNoResults(View searchResultsInclude) {
        if (searchResultsInclude == null) return;
        ShimmerFrameLayout shimmer = searchResultsInclude.findViewById(R.id.search_results_shimmer);
        RecyclerView rv = searchResultsInclude.findViewById(R.id.search_results_rv);
        View empty = searchResultsInclude.findViewById(R.id.search_results_empty);
        if (shimmer != null) {
            shimmer.stopShimmer();
            shimmer.setVisibility(View.GONE);
        }
        if (rv != null) rv.setVisibility(View.GONE);
        if (empty != null) empty.setVisibility(View.VISIBLE);
    }

    /**
     * Shows empty state (e.g. before first search). Hides loading and results.
     */
    public static void showSearchEmptyState(View searchResultsInclude) {
        showSearchNoResults(searchResultsInclude);
    }
}
