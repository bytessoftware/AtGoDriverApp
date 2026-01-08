package in.atgo.deliveryboy.fregment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import in.atgo.deliveryboy.R;
import in.atgo.deliveryboy.databinding.DeliveriItemBinding;
import in.atgo.deliveryboy.databinding.FragmentDeliveryBinding;
import in.atgo.deliveryboy.databinding.FragmentNotificationBinding;
import in.atgo.deliveryboy.databinding.NotificationItemBinding;
import in.atgo.deliveryboy.model.Noti;
import in.atgo.deliveryboy.model.NotiItem;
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

import java.util.List;

import retrofit2.Call;


public class NotificationFragment extends Fragment implements GetResult.MyListener {


    public NotificationFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;

    FragmentNotificationBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNotificationBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        LinearLayoutManager recyclerLayoutManager = new LinearLayoutManager(getActivity());
        binding.recycleDelivery.setLayoutManager(recyclerLayoutManager);

        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(getActivity());
        user = sessionManager.getUserDetails("");
        getNotification();
        return view;
    }

    private void getNotification() {
        custPrograssbar.PrograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            JsonParser jsonParser = new JsonParser();

            Call<JsonObject> call = APIClient.getInterface().getNoti((JsonObject) jsonParser.parse(jsonObject.toString()));
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {

        try {
            custPrograssbar.ClosePrograssBar();
            Gson gson = new Gson();
            Noti noti = gson.fromJson(result.toString(), Noti.class);
            if (noti.getResult().equalsIgnoreCase("true")) {
                if (noti.getData().size() == 0) {
                    binding.txtNodata.setVisibility(View.VISIBLE);
                } else {
                    NotificationAdepter myOrderAdepter = new NotificationAdepter(noti.getData());
                    binding.recycleDelivery.setAdapter(myOrderAdepter);
                }
            } else {
                binding.txtNodata.setVisibility(View.VISIBLE);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class NotificationAdepter extends RecyclerView.Adapter<NotificationAdepter.ViewHolder> {

        private List<NotiItem> pendinglist;

        public NotificationAdepter(List<NotiItem> pendinglist) {
            this.pendinglist = pendinglist;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent,
                                             int viewType) {
            NotificationItemBinding itemBinding = NotificationItemBinding.inflate(
                    LayoutInflater.from(parent.getContext()),
                    parent,
                    false
            );

            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder,
                                     int position) {
            Log.e("position", "" + position);
            NotiItem order = pendinglist.get(position);
            holder.binding.txtTitel.setText("" + order.getMsg());
            holder.binding.txtDate.setText(order.getDate());

        }

        @Override
        public int getItemCount() {
            return pendinglist.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            NotificationItemBinding binding;

            public ViewHolder(NotificationItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
