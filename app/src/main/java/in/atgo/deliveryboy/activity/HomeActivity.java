package in.atgo.deliveryboy.activity;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import in.atgo.deliveryboy.R;
import in.atgo.deliveryboy.databinding.ActivityHomeBinding;
import in.atgo.deliveryboy.fregment.DeliveryFragment;
import in.atgo.deliveryboy.fregment.NotificationFragment;
import in.atgo.deliveryboy.fregment.PendingFragment;
import in.atgo.deliveryboy.fregment.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    private ActivityHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bottomNavigation.setOnNavigationItemSelectedListener(this);
        binding.bottomNavigation.setSelectedItemId(R.id.navigation_pendding);
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(binding.fragmentFrame.getId(), fragment)
                    .commit();
            return true;
        }
        return false;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;

        int id = item.getItemId();

        if (id == R.id.navigation_pendding) {
            fragment = new PendingFragment();

        } else if (id == R.id.navigation_delivery) {
            fragment = new DeliveryFragment();

        } else if (id == R.id.navigation_notifications) {
            fragment = new NotificationFragment();

        } else if (id == R.id.navigation_profile) {
            fragment = new ProfileFragment();
        }

        return loadFragment(fragment);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
