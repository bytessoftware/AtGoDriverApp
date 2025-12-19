package in.atgo.deliveryboy.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import in.atgo.deliveryboy.R;
import in.atgo.deliveryboy.databinding.ActivityOrderDeliverDetailsBinding;
import in.atgo.deliveryboy.databinding.ActivityProfileBinding;
import in.atgo.deliveryboy.model.Area;
import in.atgo.deliveryboy.model.AreaD;
import in.atgo.deliveryboy.model.LoginUser;
import in.atgo.deliveryboy.model.User;
import in.atgo.deliveryboy.retrofit.APIClient;
import in.atgo.deliveryboy.retrofit.GetResult;
import in.atgo.deliveryboy.utils.SessionManager;
import in.atgo.deliveryboy.utils.Utiles;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import in.atgo.deliveryboy.fregment.ProfileFragment;
import retrofit2.Call;

public class ProfileActivity extends AppCompatActivity implements GetResult.MyListener {


    String areaSelect;
    List<AreaD> areaDS = new ArrayList<>();
    SessionManager sessionManager;
    User user;

    ActivityProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(ProfileActivity.this);
        user = sessionManager.getUserDetails("");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Edit Profile");
        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                areaSelect = areaDS.get(position).getId();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        binding.txtSave.setOnClickListener(v -> {
            if (validation()) {
                updateUser();
            }
        });

        getArea();
        setcountaint(user);
    }

    private void setcountaint(User user) {
        binding.edUsername.setText("" + user.getName());
        binding.edAddress.setText("" + user.getaddress());
        binding.edEmail.setText("" + user.getEmail());
        binding.edAlternatmob.setText("" + user.getMobile());
        binding.edPassword.setText("" + user.getPassword());
    }

    private void getArea() {
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getArea((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    private void updateUser() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("name", binding.edUsername.getText().toString());
            jsonObject.put("email", binding.edEmail.getText().toString());
            jsonObject.put("mobile", binding.edAlternatmob.getText().toString());
            jsonObject.put("password", binding.edPassword.getText().toString());
            jsonObject.put("aid", areaSelect);
            jsonObject.put("address", binding.edAddress.getText().toString());
            jsonObject.put("imei", Utiles.getIMEI(ProfileActivity.this));
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().updateProfile((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        Log.e("response", "-->" + result);
        try {
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                LoginUser response = gson.fromJson(result.toString(), LoginUser.class);
                Toast.makeText(ProfileActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equals("true")) {
                    sessionManager.setUserDetails("", response.getUser());
                    sessionManager.setIntData("dcharge", response.getdCharge());
                    listener.onrefaress();
                    finish();
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Area area = gson.fromJson(result.toString(), Area.class);
                areaDS = area.getData();
                List<String> Arealist = new ArrayList<>();
                for (int i = 0; i < areaDS.size(); i++) {
                    if (areaDS.get(i).getStatus().equalsIgnoreCase("1")) {
                        Arealist.add(areaDS.get(i).getName());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Arealist);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinner.setAdapter(dataAdapter);
                int spinnerPosition = dataAdapter.getPosition(user.getArea());
                binding.spinner.setSelection(spinnerPosition);
            }
        } catch (Exception e) {
            e.toString();
        }
    }


    public static ProfileFragment listener;


    public boolean validation() {
        if (binding.edUsername.getText().toString().isEmpty()) {
            binding.edUsername.setError("Enter Name");
            return false;
        }
        if (binding.edAddress.getText().toString().isEmpty()) {
            binding.edAddress.setError("Enter Addres");
            return false;
        }

        if (binding.edEmail.getText().toString().isEmpty() || !isEmailValid(binding.edEmail.getText().toString())) {
            binding.edEmail.setError("Enter Valid Email");
            return false;
        }
        if (binding.edAlternatmob.getText().toString().isEmpty()) {
            binding.edAlternatmob.setError("Enter Valid mobile");
            return false;
        }
        return true;
    }

    public static boolean isEmailValid(String email) {
        boolean isValid = false;
        String expression = "^[\\w\\.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$";
        CharSequence inputStr = email;

        Pattern pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(inputStr);
        if (matcher.matches()) {
            isValid = true;
        }
        return isValid;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {// app icon in action bar clicked; go home
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
