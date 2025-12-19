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
import in.atgo.deliveryboy.activity.OrderPendingDetailsActivity;
import in.atgo.deliveryboy.databinding.FragmentNotificationBinding;
import in.atgo.deliveryboy.databinding.FragmentPenddingBinding;
import in.atgo.deliveryboy.databinding.NotificationItemBinding;
import in.atgo.deliveryboy.databinding.PendingItemBinding;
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
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;

import static in.atgo.deliveryboy.utils.SessionManager.currncy;


public class PendingFragment extends Fragment implements GetResult.MyListener, OrderPendingDetailsActivity.PenddingFragment {
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    List<PendingOrderItem> pendinglistMain = new ArrayList<>();
    PendingAdepter myOrderAdepter;

    public PendingFragment() {
        // Required empty public constructor
    }

    FragmentPenddingBinding binding;

    public static PendingFragment newInstance(String param1, String param2) {
        PendingFragment fragment = new PendingFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentPenddingBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        OrderPendingDetailsActivity.listener = this;
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(getActivity());
        user = sessionManager.getUserDetails("");
        LinearLayoutManager recyclerLayoutManager = new LinearLayoutManager(getActivity());
        binding.recyclePending.setLayoutManager(recyclerLayoutManager);
//        Crashlytics.getInstance().setDebugMode(true);
        getPendingOrder();
        return view;
    }
    private void getPendingOrder() {
        custPrograssbar.PrograssCreate(getActivity());
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("rid", user.getId());
            JsonParser jsonParser = new JsonParser();
            Call<JsonObject> call = APIClient.getInterface().getOlist((JsonObject) jsonParser.parse(jsonObject.toString()));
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
                        binding.recyclePending.setVisibility(View.GONE);
                    } else {
                        pendinglistMain = pendingOrder.getOrderData();
                        myOrderAdepter = new PendingAdepter(pendinglistMain);
                        binding.recyclePending.setAdapter(myOrderAdepter);
                    }
                } else {
                    binding.txtNodata.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
    }
    @Override
    public void onClickItem(String s, PendingOrderItem orderItem) {

        for (int i = 0; i < pendinglistMain.size(); i++) {
            if (pendinglistMain.get(i).getOrderid().equalsIgnoreCase(orderItem.getOrderid())) {
                if (s.equalsIgnoreCase("reject")) {
                    pendinglistMain.remove(i);
                    myOrderAdepter.notifyDataSetChanged();
                } else {
                    orderItem.setStatus("processing");
                    pendinglistMain.set(i, orderItem);
                    myOrderAdepter.notifyDataSetChanged();
                }
                break;  // uncomment to get the first instance
            }
        }
    }
    public class PendingAdepter extends RecyclerView.Adapter<PendingAdepter.ViewHolder> {
        private List<PendingOrderItem> pendinglist;

        public PendingAdepter(List<PendingOrderItem> pendinglist) {
            this.pendinglist = pendinglist;
        }
        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent,
                                             int viewType) {
            PendingItemBinding itemBinding = PendingItemBinding.inflate(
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
//            String[] descriptionData = {"Pending", "Processing", "Confirm"};

            List<String> descriptionData = Arrays.asList(
                    "Pending",
                    "Processing",
                    "Confirm"
            );


            PendingOrderItem order = pendinglist.get(position);
            holder.binding.txtOderid.setText("OrderID #" + order.getOrderid());
            holder.binding.txtDateandstatus.setText(order.getStatus() + " on " + order.getOdate());
            holder.binding.txtType.setText("" + order.getPMethod());
            holder.binding.txtPricetotla.setText(sessionManager.getStringData(currncy) + " " + order.getTotal());


            if(order.getStatus().equalsIgnoreCase("Pending")){
                holder.binding.timeView.go(0, true);
//                holder.binding.timeView.setCurrentStateNumber(StateProgressBar.StateNumber.ONE);
            }else if(order.getStatus().equalsIgnoreCase("")){
                holder.binding.timeView.go(1, true);
//                holder.binding.timeView.setCurrentStateNumber(StateProgressBar.StateNumber.TWO);
            }

//            holder.timeView.checkStateCompleted(true);

//            holder.timeView.setStateDescriptionData(descriptionData);

            holder.binding.timeView.setSteps(descriptionData);
            holder.binding.timeView.go(1, true);   // animate = true

            holder.binding.lvlClick.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(getActivity(), OrderPendingDetailsActivity.class).putExtra("MyClass", order).putParcelableArrayListExtra("MyList", order.getProductinfo()));
                }
            });
        }

        @Override
        public int getItemCount() {
            return pendinglist.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {

            PendingItemBinding binding;

            public ViewHolder(PendingItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
