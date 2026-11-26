package com.example.agenfree;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.core.view.GravityCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.agenfree.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavHostFragment navHostFragment;
    private NavController navController;

    private ActionBarDrawerToggle toggle;

    public Boolean testStirng = Boolean.FALSE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initNavigations();
        initDrawer();

        if (AppData.getInstance().fakeToken == false) {
            Intent intent = new Intent(MainActivity.this, FirstAccess.class);
            startActivity(intent);
            finish();
        }

        // Clica no perfil do usuário e muda de Activity
        binding.profileBtn.setOnClickListener(v -> {
            if (AppData.getInstance().fakeToken == true) {
                Intent intent = new Intent(MainActivity.this, Profile.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(MainActivity.this, Login.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDrawerVisibility();
    }

    // Configuração da navegação inferior
    private void initNavigations() {
        navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment);

        assert navHostFragment != null;

        navController = navHostFragment.getNavController();

        NavigationUI.setupWithNavController(
                binding.bottomNavigation,
                navController
        );
    }

    // Configuração do menu lateral
    private void initDrawer() {

        binding.btnMenu.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));

        toggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                R.string.drawer_open,
                R.string.drawer_close
        );

        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Configura os cliques dos botões estilizados no menu lateral
        View headerView = binding.navigationView.getHeaderView(0);
        if (headerView != null) {
            View btnMyService = headerView.findViewById(R.id.btnNavMyService);
            if (btnMyService != null) {
                btnMyService.setOnClickListener(v -> {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                    Intent intent = new Intent(MainActivity.this, MyService.class);
                    startActivity(intent);
                });
            }

            View btnConfig = headerView.findViewById(R.id.btnNavConfig);
            if (btnConfig != null) {
                btnConfig.setOnClickListener(v -> {
                    binding.drawerLayout.closeDrawer(GravityCompat.START);
                    Intent intent = new Intent(MainActivity.this, Config.class);
                    startActivity(intent);
                });
            }
        }

        updateDrawerVisibility();
    }

    private void updateDrawerVisibility() {
        if (binding != null && binding.navigationView != null) {
            View headerView = binding.navigationView.getHeaderView(0);
            if (headerView != null) {
                View btnMyService = headerView.findViewById(R.id.btnNavMyService);
                if (btnMyService != null) {
                    boolean isFreelancer = AppData.getInstance().freelancer;
                    btnMyService.setVisibility(isFreelancer ? View.VISIBLE : View.GONE);
                }
            }
        }
    }
}
