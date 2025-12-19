package in.atgo.deliveryboy.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.deliveryboy.R;
import in.atgo.deliveryboy.databinding.ActivityHomeBinding;
import in.atgo.deliveryboy.databinding.ActivityInfoBinding;
import in.atgo.deliveryboy.utils.SessionManager;


public class InfoActivity extends AppCompatActivity {

    SessionManager sessionManager;

    ActivityInfoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getSupportActionBar().hide();
        sessionManager = new SessionManager(this);

        if (sessionManager.getBooleanData("rlogin")) {
            startActivity(new Intent(InfoActivity.this, HomeActivity.class));
            finish();
        }

        binding.btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(InfoActivity.this, LoginActivity.class));
            finish();
        });
    }
}
