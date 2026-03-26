package com.code.files.nav_fragments;

import androidx.core.content.ContextCompat;
import android.content.SharedPreferences;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.ViewParent;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ImageView;
import android.widget.LinearLayout;

import com.code.files.MainActivity;
import com.code.files.listener.InPlaceSearchCollapsible;
import com.bigtvbox.mobile.R;
import com.code.files.fragments.HomeFragment;
import com.code.files.fragments.LiveTvFragment;
import com.code.files.fragments.MoviesFragment;
import com.code.files.fragments.TvSeriesFragment;
import com.volcaniccoder.bottomify.BottomifyNavigationView;
import com.volcaniccoder.bottomify.OnNavigationItemChangeListener;

import org.jetbrains.annotations.NotNull;

import static android.content.Context.MODE_PRIVATE;

public class MainHomeFragment extends Fragment {
    private static final String ARG_INITIAL_TAB = "initial_tab";

    private MainActivity activity;
    private BottomifyNavigationView bottomifyNavigationViewDark, bottomifyNavigationViewLight;
    LinearLayout searchRootLayout;

    private Fragment activeFragment;
    private Fragment homeFragment, moviesFragment, genreFragment, countryFragment, favoriteFragment;

    /** Crea el fragmento con la pestaña inicial a mostrar (0=Inicio, 1=Hilo Musical, 2=En Directo, 3=A la Carta, 4=Favorito). */
    public static MainHomeFragment newInstance(int initialTabIndex) {
        MainHomeFragment f = new MainHomeFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_INITIAL_TAB, Math.max(0, Math.min(4, initialTabIndex)));
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();
        return inflater.inflate(R.layout.fragment_main_home, container,false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bottomifyNavigationViewDark = view.findViewById(R.id.bottomify_nav);
        bottomifyNavigationViewLight = view.findViewById(R.id.bottomify_nav_light);
        searchRootLayout = view.findViewById(R.id.search_root_layout);

        SharedPreferences sharedPreferences = activity.getSharedPreferences("push", MODE_PRIVATE);
        boolean isDark = sharedPreferences.getBoolean("dark", false);

        if (isDark) {
            bottomifyNavigationViewDark.setVisibility(View.VISIBLE);
            bottomifyNavigationViewDark.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.black_window_light));
        } else {
            bottomifyNavigationViewLight.setVisibility(View.VISIBLE);
            bottomifyNavigationViewLight.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white));
        }

        homeFragment = new HomeFragment();
        getChildFragmentManager().beginTransaction()
                .add(R.id.fragment_container, homeFragment)
                .commit();
        activeFragment = homeFragment;

        OnNavigationItemChangeListener listener = navigationItem -> {
            int index = navigationItem.getPosition();
            switch (navigationItem.getPosition()) {
                case 0:
                    switchFragment(homeFragment);
                    break;
                case 1:
                    if (moviesFragment == null) moviesFragment = new MoviesFragment();
                    switchFragment(moviesFragment);
                    break;
                case 2:
                    if (genreFragment == null) genreFragment = new GenreFragment();
                    switchFragment(genreFragment);
                    break;
                case 3:
                    if (countryFragment == null) countryFragment = new CountryFragment();
                    switchFragment(countryFragment);
                    break;
                case 4:
                    if (favoriteFragment == null) favoriteFragment = new FavoriteFragment();
                    switchFragment(favoriteFragment);
                    break;
            }
            applyBottomNavIconState(index);
        };

        bottomifyNavigationViewDark.setActiveNavigationIndex(0);
        bottomifyNavigationViewDark.setOnNavigationItemChangedListener(listener);

        bottomifyNavigationViewLight.setActiveNavigationIndex(0);
        bottomifyNavigationViewLight.setOnNavigationItemChangedListener(listener);

        int initialTab = 0;
        if (getArguments() != null) {
            initialTab = getArguments().getInt(ARG_INITIAL_TAB, 0);
        }
        applyBottomNavIconState(0);
        if (initialTab > 0) {
            switchToTab(initialTab);
        }
    }

    /** Cambia a la pestaña indicada (0–4). Usado desde el menú lateral para sincronizar con la barra inferior. */
    public void switchToTab(int tabIndex) {
        if (tabIndex < 0 || tabIndex > 4) return;
        int index = tabIndex;
        switch (index) {
            case 0:
                switchFragment(homeFragment);
                break;
            case 1:
                if (moviesFragment == null) moviesFragment = new MoviesFragment();
                switchFragment(moviesFragment);
                break;
            case 2:
                if (genreFragment == null) genreFragment = new GenreFragment();
                switchFragment(genreFragment);
                break;
            case 3:
                if (countryFragment == null) countryFragment = new CountryFragment();
                switchFragment(countryFragment);
                break;
            case 4:
                if (favoriteFragment == null) favoriteFragment = new FavoriteFragment();
                switchFragment(favoriteFragment);
                break;
        }
        bottomifyNavigationViewDark.setActiveNavigationIndex(index);
        bottomifyNavigationViewLight.setActiveNavigationIndex(index);
        applyBottomNavIconState(index);
    }

    private void switchFragment(Fragment target) {
        if (target == activeFragment) {
            if (activeFragment instanceof InPlaceSearchCollapsible) {
                ((InPlaceSearchCollapsible) activeFragment).collapseInPlaceSearchIfExpanded();
            }
            return;
        }
        if (!target.isAdded()) {
            getChildFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .add(R.id.fragment_container, target)
                    .commit();
        } else {
            getChildFragmentManager().beginTransaction()
                    .hide(activeFragment)
                    .show(target)
                    .commit();
        }
        activeFragment = target;
    }

    /** Lleva al usuario a la pestaña "A la Carta" (CountryFragment). */
    public void switchToALaCartaTab() {
        if (countryFragment == null) countryFragment = new CountryFragment();
        switchFragment(countryFragment);
        int index = 3;
        bottomifyNavigationViewDark.setActiveNavigationIndex(index);
        bottomifyNavigationViewLight.setActiveNavigationIndex(index);
        applyBottomNavIconState(index);
    }

    /**
     * Plan B: Bottomify no aplica state_checked a iconos, así que forzamos
     * outline/filled programáticamente según el índice activo.
     */
    private void applyBottomNavIconState(int activeIndex) {
        setBottomifyIcons(bottomifyNavigationViewDark, activeIndex);
        setBottomifyIcons(bottomifyNavigationViewLight, activeIndex);
    }

    private void setBottomifyIcons(BottomifyNavigationView nav, int activeIndex) {
        if (nav == null) return;
        // Los ítems usan item_bottomify.xml con ImageView id navigation_item_image
        ImageView[] icons = findBottomifyItemIconsInOrder(nav);
        if (icons == null || icons.length < 5) return;

        int[] outline = new int[]{
                R.drawable.ic_nav_home_outline,
                R.drawable.ic_nav_hilo_musical_outline,
                R.drawable.ic_nav_en_directo_outline,
                R.drawable.ic_nav_a_la_carta_outline,
                R.drawable.ic_nav_favorite_outline
        };
        int[] filled = new int[]{
                R.drawable.ic_nav_home_filled,
                R.drawable.ic_nav_hilo_musical_filled,
                R.drawable.ic_nav_en_directo_filled,
                R.drawable.ic_nav_a_la_carta_filled,
                R.drawable.ic_nav_favorite_filled
        };

        for (int i = 0; i < 5 && i < icons.length; i++) {
            icons[i].setImageResource(i == activeIndex ? filled[i] : outline[i]);
        }
    }

    private ImageView[] findBottomifyItemIconsInOrder(View root) {
        java.util.ArrayList<ImageView> out = new java.util.ArrayList<>();
        collectViewsById(root, R.id.navigation_item_image, out);
        return out.toArray(new ImageView[0]);
    }

    private void collectViewsById(View v, int id, java.util.ArrayList<ImageView> out) {
        if (v == null) return;
        if (v.getId() == id && v instanceof ImageView) {
            out.add((ImageView) v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectViewsById(vg.getChildAt(i), id, out);
            }
        }
    }
}
