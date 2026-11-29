package com.example.agenfree;

import android.os.Bundle;
import android.content.Intent;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.core.view.GravityCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.agenfree.database.SessionManager;
import com.example.agenfree.databinding.ActivityMainBinding;

import org.json.JSONObject;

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
        handleIntent(getIntent());

        try {

            JSONObject session = SessionManager.getSession(this);

            if (session == null) {
                Intent intent = new Intent(MainActivity.this, FirstAccess.class);
                startActivity(intent);
                finish();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }


        // Clica no perfil do usuário e muda de Activity
        binding.profileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Profile.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDrawerVisibility();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && intent.getBooleanExtra("OPEN_CALENDAR", false)) {
            binding.bottomNavigation.setSelectedItemId(R.id.menu_calendar);
        }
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
        if (binding.navigationView != null) {
            binding.navigationView.btnNavMyService.setOnClickListener(v -> {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                Intent intent = new Intent(MainActivity.this, MyService.class);
                startActivity(intent);
            });

            binding.navigationView.btnNavConfig.setOnClickListener(v -> {
                binding.drawerLayout.closeDrawer(GravityCompat.START);
                Intent intent = new Intent(MainActivity.this, Config.class);
                startActivity(intent);
            });
        }

        updateDrawerVisibility();
    }

    private void updateDrawerVisibility() {
        if (binding != null && binding.navigationView != null) {
            boolean isFreelancer = AppData.getInstance().freelancer;
            binding.navigationView.btnNavMyService.setVisibility(isFreelancer ? View.VISIBLE : View.GONE);
        }
    }
}
