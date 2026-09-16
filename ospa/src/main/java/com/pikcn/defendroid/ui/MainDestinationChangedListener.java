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

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.pikcn.defendroid.R;
import com.pikcn.defendroid.databinding.ActivityMainBinding;

public class MainDestinationChangedListener implements NavController.OnDestinationChangedListener {
    private final MainActivity activity;
    private final ActivityMainBinding mainBinding;

    public MainDestinationChangedListener(@NonNull final MainActivity activity,
                                          @NonNull final ActivityMainBinding mainBinding) {
        this.activity = activity;
        this.mainBinding = mainBinding;
    }

    @Override
    public void onDestinationChanged(@NonNull NavController navController,
                                     @NonNull NavDestination navDestination,
                                     @Nullable Bundle bundle) {
        final int currentId = navDestination.getId();
        final boolean isAdvisory = currentId == R.id.nav_apps_advisory
                || currentId == R.id.nav_settings_advisory;
        final boolean isRestrictedDestination = currentId == R.id.nav_eula;
        final BottomNavigationView bottomNavigationView =
                mainBinding.appBarMain.contentMain.bottomNavView;
        final View floatingActionButton = mainBinding.appBarMain.fab;
        final Toolbar toolbar = mainBinding.appBarMain.toolbar;

        if (bottomNavigationView != null) {
            bottomNavigationView.setVisibility(isAdvisory ? View.VISIBLE : View.GONE);
            mainBinding.appBarMain.contentMain.getRoot().requestApplyInsets();
        }

        if (floatingActionButton != null) {
            floatingActionButton.setVisibility(isAdvisory ? View.VISIBLE : View.GONE);
        }

        toolbar.setVisibility(currentId == R.id.nav_eula ? View.GONE : View.VISIBLE);
        if (isRestrictedDestination) {
            // The EULA intentionally has no navigation away before it is accepted.
            toolbar.setNavigationIcon(null);
        }

        final NavigationView navigationView = mainBinding.navView;
        if (navigationView != null) {
            navigationView.setVisibility(isRestrictedDestination ? View.GONE : View.VISIBLE);
        }

        final DrawerLayout drawerLayout = activity.findViewById(R.id.drawer_layout);
        if (navigationView != null && drawerLayout != null) {
            if (isRestrictedDestination) {
                drawerLayout.closeDrawer(GravityCompat.START, false);
                drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            } else {
                drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            }
        }

        mainBinding.appBarMain.getRoot().requestApplyInsets();
        activity.invalidateOptionsMenu();
    }
}
