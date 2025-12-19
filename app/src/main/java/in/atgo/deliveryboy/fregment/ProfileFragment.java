package in.atgo.deliveryboy.fregment;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import in.atgo.deliveryboy.R;
import in.atgo.deliveryboy.activity.InfoActivity;
import in.atgo.deliveryboy.activity.ProfileActivity;
import in.atgo.deliveryboy.databinding.FragmentProfileBinding;
import in.atgo.deliveryboy.model.Ostatus;
import in.atgo.deliveryboy.model.RestResponse;
import in.atgo.deliveryboy.model.User;
import in.atgo.deliveryboy.retrofit.APIClient;
import in.atgo.deliveryboy.retrofit.GetResult;
import in.atgo.deliveryboy.utils.CustPrograssbar;
import in.atgo.deliveryboy.utils.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

import retrofit2.Call;

public class ProfileFragment extends Fragment implements GetResult.MyListener {

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    SessionManager sessionManager;
    User user;
    CustPrograssbar custPrograssbar;

    FragmentProfileBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        ProfileActivity.listener = this;
        sessionManager = new SessionManager(getActivity());
        custPrograssbar = new CustPrograssbar();
        user = sessionManager.getUserDetails("");
        binding.edUsername.setText("" + user.getName());
        binding.edEmail.setText("" + user.getEmail());
        binding.edPhone.setText("" + user.getMobile());

        if (sessionManager.getBooleanData("status")) {
            binding.txtStatus.setText("Avaliable");
            binding.switch1.setChecked(true);
        } else {
            binding.switch1.setChecked(false);
            binding.txtStatus.setText("Not Avaliable");
        }
        binding.switch1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    status("1");
                    binding.txtStatus.setText("Avaliable");
                } else {
                    status("0");
                    binding.txtStatus.setText("Not Avaliable");

                }
            }
        });

        binding.imgEdit.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ProfileActivity.class));
        });

        binding.imgLogout.setOnClickListener(v -> {
            AlertDialog myDelete = new AlertDialog.Builder(getActivity())
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout")
                    .setIcon(R.drawable.ic_logout)

                    .setPositiveButton("Logout", new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface dialog, int whichButton) {
                            //your deleting code
                            dialog.dismiss();
                            sessionManager.logoutUser();
                            status("0");
                            binding.txtStatus.setText("Not Avaliable");
                            startActivity(new Intent(getActivity(), InfoActivity.class));
                            getActivity().finish();
                        }

                    })
                    .setNegativeButton("cancel", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {

                            dialog.dismiss();

                        }
                    })
                    .create();
            myDelete.show();
        });

        orderStatus();
        return view;
    }

    private void status(String key) {
        custPrograssbar.PrograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("status", key);
            JsonParser jsonParser = new JsonParser();

            Call<JsonObject> call = APIClient.getInterface().getStatus((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void orderStatus() {
        custPrograssbar.PrograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("rid", user.getId());

            JsonParser jsonParser = new JsonParser();

            Call<JsonObject> call = APIClient.getInterface().orderStatus((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.ClosePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                if (response.getResult().equalsIgnoreCase("true")) {
                    sessionManager.setBooleanData("status", binding.switch1.isChecked());
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Ostatus ostatus = gson.fromJson(result.toString(), Ostatus.class);
                binding.txtComplet.setText("" + ostatus.getOrderData().getTotalCompleteOrder());
                binding.txtSale.setText(sessionManager.getStringData(SessionManager.currncy) + " " + ostatus.getOrderData().getTotalSale());
                binding.txtCencel.setText("" + ostatus.getOrderData().getTotalRejectOrder());
                if (ostatus.getOrderData().getRiderStatus().equalsIgnoreCase("1")) {
                    binding.switch1.setChecked(true);
                    sessionManager.setBooleanData("status", true);
                } else {
                    binding.switch1.setChecked(false);
                    sessionManager.setBooleanData("status", false);
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

   /* @OnClick(R.id.img_logout)
    public void onClick() {

    }*/

    public void onrefaress() {
        if (user != null && sessionManager != null) {
            user = sessionManager.getUserDetails("");
            binding.edUsername.setText("" + user.getName());
            binding.edEmail.setText("" + user.getEmail());
            binding.edPhone.setText("" + user.getMobile());
        }

    }

    @Override
    public void onResume() {
        super.onResume();


    }
}
