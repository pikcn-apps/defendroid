/*
 * Copyright (C) 2026 Pikcn Technologies (OPC) Private Limited
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.pikcn.defendroid.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Insets;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.preference.PreferenceManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.pikcn.defendroid.R;
import com.pikcn.defendroid.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private AppBarConfiguration mAppBarConfiguration;
    private boolean eulaNavigationPending;
    @Nullable
    private ActivityMainBinding activityBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Scan results expose installed-app inventory and the device's security posture.
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        // Use the documented manual path because this app's minimum SDK is 30. The broader
        // Activity helper retains unused, deprecated system-bar implementations in the release DEX.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        final ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
        activityBinding = binding;
        // Keep the navigation graph hidden until the off-main-thread EULA read decides the
        // correct first destination. This prevents accepted users seeing a legal-screen flash.
        binding.getRoot().setVisibility(View.INVISIBLE);
        setContentView(binding.getRoot());
        applyWindowInsets(binding);

        setSupportActionBar(binding.appBarMain.toolbar);


        if (binding.appBarMain.fab != null) {
            binding.appBarMain.fab.setOnClickListener(view -> {
                NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
                navController.navigate(R.id.nav_scan);
            });
        }


        final androidx.fragment.app.Fragment fragment = getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        if (!(fragment instanceof NavHostFragment navHostFragment)) {
            throw new IllegalStateException("Navigation host fragment is missing");
        }
        NavController navController = navHostFragment.getNavController();

        // Portrait Mode //
        NavigationView navigationView = binding.navView;

        if (navigationView != null) {
            final AppBarConfiguration.Builder configurationBuilder =
                    new AppBarConfiguration.Builder(
                    R.id.nav_scan,
                    R.id.nav_apps_advisory,
                    R.id.nav_settings_advisory,
                    R.id.nav_preferences,
                    R.id.nav_licences);
            final DrawerLayout drawerLayout = findViewById(R.id.drawer_layout);
            if (drawerLayout != null) {
                configurationBuilder.setOpenableLayout(drawerLayout);
            }
            mAppBarConfiguration = configurationBuilder.build();
            NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
            NavigationUI.setupWithNavController(navigationView, navController);
        }

        // Landscape Mode //
        final BottomNavigationView bottomNavigationView = binding.appBarMain.contentMain.bottomNavView;
        if (bottomNavigationView != null) {
            mAppBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.nav_scan, R.id.nav_apps_advisory,
                    R.id.nav_settings_advisory).build();
            NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
            NavigationUI.setupWithNavController(bottomNavigationView, navController);
        }


        navController.addOnDestinationChangedListener(
                new MainDestinationChangedListener(this, binding));

        leaveEulaWhenAlreadyAccepted(navController);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        boolean result = super.onCreateOptionsMenu(menu);
        // Using findViewById because NavigationView exists in different layout files
        // between w600dp and w1240dp
        NavigationView navView = findViewById(R.id.nav_view);
        if (navView == null) {
            // The navigation drawer already has the items including the items in the overflow menu
            // We only inflate the overflow menu if the navigation drawer isn't visible
            getMenuInflater().inflate(R.menu.overflow, menu);
        }
        return result;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        int currentId = getCurrentNavDestinationId();
        menu.setGroupVisible(R.id.group_options_menu, currentId != R.id.nav_eula);
        final MenuItem preferencesItem = menu.findItem(R.id.nav_preferences);
        if (preferencesItem != null) {
            preferencesItem.setVisible(currentId != R.id.nav_eula
                    && currentId != R.id.nav_preferences);
        }
        final MenuItem licensesItem = menu.findItem(R.id.nav_licences);
        if (licensesItem != null) {
            licensesItem.setVisible(currentId != R.id.nav_eula
                    && currentId != R.id.nav_licences);
        }
        return super.onPrepareOptionsMenu(menu);
    }


    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        final NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        int currentId = getCurrentNavDestinationId(navController);
        if (currentId != R.id.nav_eula) {
            if (item.getItemId() == R.id.nav_preferences) {
                navController.navigate(R.id.nav_preferences);
                return true;
            }
            if (item.getItemId() == R.id.nav_licences) {
                navController.navigate(R.id.nav_licences);
                return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        int currentId = getCurrentNavDestinationId();
        if (currentId == R.id.nav_eula) {
            // The EULA must not expose navigation away before it is accepted.
            return false;
        }

        final AppBarConfiguration appBarConfiguration = mAppBarConfiguration;
        return (appBarConfiguration != null
                && NavigationUI.navigateUp(
                        Navigation.findNavController(this, R.id.nav_host_fragment_content_main),
                        appBarConfiguration))
                || super.onSupportNavigateUp();
    }

    @Override
    protected void onPostResume() {
        super.onPostResume();
        navigateFromEulaWhenReady();
    }

    private int getCurrentNavDestinationId() {
        return getCurrentNavDestinationId(Navigation.findNavController(this, R.id.nav_host_fragment_content_main));
    }

    private int getCurrentNavDestinationId(NavController navController) {
        NavDestination current = navController.getCurrentDestination();
        if (current != null) {
            return current.getId();
        }
        return View.NO_ID;
    }

    private void leaveEulaWhenAlreadyAccepted(@NonNull final NavController navController) {
        if (getCurrentNavDestinationId(navController) != R.id.nav_eula) {
            revealContent();
            return;
        }

        final Thread preferenceThread = new Thread(() -> {
            final boolean accepted = EulaAcceptanceStore.isAccepted(MainActivity.this);
            runOnUiThread(() -> {
                if (accepted) {
                    onEulaAccepted();
                } else {
                    revealContent();
                }
            });
        }, "Defendroid EULA read");
        preferenceThread.start();
    }

    static final class EulaAcceptanceStore {
        private static final String KEY = "eula_accepted";
        private static final Object LOCK = new Object();

        private EulaAcceptanceStore() {
        }

        static boolean isAccepted(@NonNull final Context context) {
            synchronized (LOCK) {
                return PreferenceManager.getDefaultSharedPreferences(context)
                        .getBoolean(KEY, false);
            }
        }

        static boolean accept(@NonNull final Context context) {
            synchronized (LOCK) {
                final SharedPreferences preferences = PreferenceManager
                        .getDefaultSharedPreferences(context);
                final boolean saved = preferences.edit().putBoolean(KEY, true).commit();
                if (!saved) {
                    // commit() changes process memory before reporting a disk-write failure.
                    preferences.edit().remove(KEY).apply();
                }
                return saved;
            }
        }
    }

    void onEulaAccepted() {
        eulaNavigationPending = true;
        navigateFromEulaWhenReady();
    }

    private void navigateFromEulaWhenReady() {
        if (!eulaNavigationPending || isFinishing() || isDestroyed()
                || getSupportFragmentManager().isStateSaved()
                || !getLifecycle().getCurrentState().isAtLeast(
                        androidx.lifecycle.Lifecycle.State.RESUMED)) {
            return;
        }

        final NavController navController = Navigation.findNavController(
                this, R.id.nav_host_fragment_content_main);
        eulaNavigationPending = false;
        if (getCurrentNavDestinationId(navController) == R.id.nav_eula) {
            // EULA is already accepted, show scan page.
            navController.navigate(R.id.action_eula_to_scan);
            invalidateOptionsMenu();
        }
        revealContent();
    }

    private void revealContent() {
        final ActivityMainBinding binding = activityBinding;
        if (binding != null && binding.getRoot().getVisibility() != View.VISIBLE) {
            binding.getRoot().setAlpha(0f);
            binding.getRoot().setVisibility(View.VISIBLE);
            binding.getRoot().animate()
                    .alpha(1f)
                    .setDuration(180L)
                    .start();
        }
    }

    @Override
    protected void onDestroy() {
        activityBinding = null;
        super.onDestroy();
    }

    private static void applyWindowInsets(@NonNull ActivityMainBinding binding) {
        applyHorizontalInsets(binding.appBarMain.toolbar);

        final NavigationView navigationView = binding.navView;
        if (navigationView != null) {
            applyStartInset(binding.getRoot(), navigationView);
        }

        applyHorizontalInsets(binding.appBarMain.contentMain.navHostFragmentContentMain);
        applyBottomInset(
                binding.appBarMain.contentMain.getRoot(),
                binding.appBarMain.contentMain.bottomNavView);

        final View fab = binding.appBarMain.fab;
        if (fab != null) {
            applyFabInsets(fab);
        }
    }

    private static void applyHorizontalInsets(@NonNull View view) {
        final int initialLeft = view.getPaddingLeft();
        final int initialTop = view.getPaddingTop();
        final int initialRight = view.getPaddingRight();
        final int initialBottom = view.getPaddingBottom();

        view.setOnApplyWindowInsetsListener((insetView, windowInsets) -> {
            final Insets safeArea = windowInsets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            insetView.setPadding(
                    initialLeft + safeArea.left,
                    initialTop,
                    initialRight + safeArea.right,
                    initialBottom);
            return windowInsets;
        });
        view.requestApplyInsets();
    }

    private static void applyStartInset(@NonNull View insetSource, @NonNull View child) {
        final int initialStart = child.getPaddingStart();
        final int initialTop = child.getPaddingTop();
        final int initialEnd = child.getPaddingEnd();
        final int initialBottom = child.getPaddingBottom();

        insetSource.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            final Insets safeArea = windowInsets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            final boolean isRtl = child.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            final int startInset = isRtl ? safeArea.right : safeArea.left;
            child.setPaddingRelative(
                    initialStart + startInset,
                    initialTop,
                    initialEnd,
                    initialBottom);
            return windowInsets;
        });
        insetSource.requestApplyInsets();
    }

    private static void applyBottomInset(
            @NonNull View content, @Nullable View bottomNavigationView) {
        final int initialLeft = content.getPaddingLeft();
        final int initialTop = content.getPaddingTop();
        final int initialRight = content.getPaddingRight();
        final int initialBottom = content.getPaddingBottom();

        content.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            final Insets safeArea = windowInsets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            final Insets ime = windowInsets.getInsets(WindowInsets.Type.ime());
            final boolean bottomNavigationVisible = bottomNavigationView != null
                    && bottomNavigationView.getVisibility() == View.VISIBLE;
            final int bottomInset = Math.max(
                    bottomNavigationVisible ? 0 : safeArea.bottom,
                    ime.bottom);

            view.setPadding(
                    initialLeft,
                    initialTop,
                    initialRight,
                    initialBottom + bottomInset);
            return windowInsets;
        });
        content.requestApplyInsets();
    }

    private static void applyFabInsets(@NonNull View fab) {
        if (!(fab.getLayoutParams() instanceof ViewGroup.MarginLayoutParams initialParams)) {
            return;
        }

        final int initialStart = initialParams.getMarginStart();
        final int initialEnd = initialParams.getMarginEnd();
        final int initialBottom = initialParams.bottomMargin;

        fab.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            final Insets safeArea = windowInsets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            final Insets ime = windowInsets.getInsets(WindowInsets.Type.ime());
            final boolean isRtl = view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            final int startInset = isRtl ? safeArea.right : safeArea.left;
            final int endInset = isRtl ? safeArea.left : safeArea.right;

            final ViewGroup.MarginLayoutParams params =
                    (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            params.setMarginStart(initialStart + startInset);
            params.setMarginEnd(initialEnd + endInset);
            params.bottomMargin = initialBottom + Math.max(safeArea.bottom, ime.bottom);
            view.setLayoutParams(params);
            return windowInsets;
        });
        fab.requestApplyInsets();
    }
}
