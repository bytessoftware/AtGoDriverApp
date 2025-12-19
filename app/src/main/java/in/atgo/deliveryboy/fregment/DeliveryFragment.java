package in.atgo.deliveryboy.fregment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import in.atgo.deliveryboy.R;
import in.atgo.deliveryboy.activity.OrderDeliverDetailsActivity;
import in.atgo.deliveryboy.databinding.DeliveriItemBinding;
import in.atgo.deliveryboy.databinding.FragmentDeliveryBinding;
import in.atgo.deliveryboy.databinding.FragmentProfileBinding;
import in.atgo.deliveryboy.model.PendingOrder;
import in.atgo.deliveryboy.model.PendingOrderItem;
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

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;

import static in.atgo.deliveryboy.utils.SessionManager.currncy;


public class DeliveryFragment extends Fragment implements GetResult.MyListener {

    public DeliveryFragment() {
        // Required empty public constructor
    }

    public static DeliveryFragment newInstance(String param1, String param2) {
        DeliveryFragment fragment = new DeliveryFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    List<PendingOrderItem> pendinglistMain = new ArrayList<>();
    PendingAdepter myOrderAdepter;

    FragmentDeliveryBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentDeliveryBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        LinearLayoutManager recyclerLayoutManager = new LinearLayoutManager(getActivity());
        binding.recycleDelivery.setLayoutManager(recyclerLayoutManager);

        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(getActivity());
        user = sessionManager.getUserDetails("");

        getCumpletOrder();
        return view;
    }

    private void getCumpletOrder() {
        custPrograssbar.PrograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("rid", user.getId());
            JsonParser jsonParser = new JsonParser();

            Call<JsonObject> call = APIClient.getInterface().getComplete((JsonObject) jsonParser.parse(jsonObject.toString()));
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
            if (callNo.equalsIgnoreCase("1")) {

                Gson gson = new Gson();
                PendingOrder pendingOrder = gson.fromJson(result.toString(), PendingOrder.class);
                if (pendingOrder.getResult().equalsIgnoreCase("true")) {
                    binding.txtItmecount.setText(pendingOrder.getOrderData().size() + " Orders");
                    if (pendingOrder.getOrderData().size() == 0) {
                        binding.txtNodata.setVisibility(View.VISIBLE);
                    } else {
                        pendinglistMain = pendingOrder.getOrderData();
                        myOrderAdepter = new PendingAdepter(pendinglistMain);
                        binding.recycleDelivery.setAdapter(myOrderAdepter);
                    }
                } else {
                    binding.txtNodata.setVisibility(View.VISIBLE);
                }


            }

        } catch (Exception e) {
            e.toString();
        }
    }

    public class PendingAdepter extends RecyclerView.Adapter<PendingAdepter.ViewHolder> {
        private List<PendingOrderItem> pendinglist;

        public PendingAdepter(List<PendingOrderItem> pendinglist) {
            this.pendinglist = pendinglist;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

            DeliveriItemBinding itemBinding = DeliveriItemBinding.inflate(
                    LayoutInflater.from(parent.getContext()),
                    parent,
                    false
            );

            return new ViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(PendingAdepter.ViewHolder holder,
                                     int position) {
            Log.e("position", "" + position);
            PendingOrderItem order = pendinglist.get(position);
            holder.binding.txtOderid.setText("OrderID #" + order.getOrderid());
            holder.binding.txtDateandstatus.setText(order.getStatus() + " on " + order.getOdate());
            holder.binding.txtType.setText("" + order.getPMethod());
            holder.binding.txtPricetotla.setText(sessionManager.getStringData(currncy) + " " + order.getTotal());
            holder.binding.lvlClick.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(getActivity(), OrderDeliverDetailsActivity.class).putExtra("MyClass", order).putParcelableArrayListExtra("MyList", order.getProductinfo()));
                }
            });
        }

        @Override
        public int getItemCount() {
            return pendinglist.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            DeliveriItemBinding binding;

            public ViewHolder(DeliveriItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
