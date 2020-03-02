package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Notifications_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Notifications;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class Activity_Notifications_Company extends AppCompatActivity {

    private RecyclerView rvNotifications;
    private Adapter_Notifications_Company adapter_notificationsCompany;
    private List<Model_Notifications> model_notificationsList;
    private String companyKey, companyName;
    private DatabaseReference reqRef;
    private ValueEventListener addValueEventListener;
    private ItemTouchHelper itemTouchHelper;

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__notifications);


        Intent intent = getIntent();
        companyKey = intent.getStringExtra("companyKey");
        companyName = intent.getStringExtra("CompanyName");


        Toast.makeText(this, "As Admin", Toast.LENGTH_SHORT).show();
        model_notificationsList = new ArrayList<>();

        rvNotifications = findViewById(R.id.rvNotifications);
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        adapter_notificationsCompany = new Adapter_Notifications_Company(model_notificationsList);
        rvNotifications.setAdapter(adapter_notificationsCompany);

        adapter_notificationsCompany.setOnITEMCLICK(new Adapter_Notifications_Company.onItemClick() {
            @Override
            public void onAcceptClick(int position, View view) {

                Toast.makeText(Activity_Notifications_Company.this, "Manage Requests", Toast.LENGTH_SHORT).show();
                Intent intent_to_manage_requests = new Intent(Activity_Notifications_Company.this, Activity_Manage_User_Requests.class);
                intent_to_manage_requests.putExtra("CompanyKey", companyKey);
                intent_to_manage_requests.putExtra("CompanyName", companyName);
                startActivity(intent_to_manage_requests);


            }
        });


        Log.d("compnaykeyyy", companyKey + "  ::ckey");
        if (!companyKey.isEmpty()) {
            reqRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Company").child(companyKey);
            attachListener();
            createSwipeToDelete();
        } else {
            Toast.makeText(this, "Unable to Retrieve Notifications", Toast.LENGTH_SHORT).show();
        }

    }


    private void createSwipeToDelete() {


        itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                new RecyclerViewSwipeDecorator.Builder(Activity_Notifications_Company.this, c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                        //.addBackgroundColor(ContextCompat.getColor(MainActivity.this, R.color.colorPrimary))
                        .addSwipeLeftLabel("Details")
                        .addSwipeRightLabel("Delete")
                        .addSwipeLeftActionIcon(R.drawable.ic_info_black_24dp)
                        .addSwipeRightActionIcon(R.drawable.ic_delete_sweep_black_24dp)
                        .setIconHorizontalMargin(20)
                        .create()
                        .decorate();

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull final RecyclerView.ViewHolder viewHolder, int direction) {

                switch (direction) {


                    case ItemTouchHelper.LEFT: //details
                        Model_Notifications model_notifications = model_notificationsList.get(viewHolder.getAdapterPosition());

                        AlertDialog alertDialog = new AlertDialog.Builder(Activity_Notifications_Company.this)
                                .setCancelable(false)
                                .setTitle(model_notifications.getTitle())
                                .setMessage(model_notifications.getBody())
                                .setPositiveButton("CANCEL", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        adapter_notificationsCompany.notifyDataSetChanged();
                                    }
                                })

                                .create();
                        alertDialog.show();

                        break;


                    case ItemTouchHelper.RIGHT: //delete
                        try {
                            Log.d("kkkkkk", reqRef + " ::::::::ref");
                            Log.d("kkkkkk", model_notificationsList.get(viewHolder.getAdapterPosition()).getNotificationKey() + " ::::::::keyyynotifiction");

                            reqRef.child(model_notificationsList.get(viewHolder.getAdapterPosition()).getNotificationKey()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {

                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_Notifications_Company.this, "Deleted", Toast.LENGTH_SHORT).show();
                                        attachListener();
                                        adapter_notificationsCompany.notifyDataSetChanged();
                                    } else {
                                        Toast.makeText(Activity_Notifications_Company.this, "Error \n" + task.getException(), Toast.LENGTH_SHORT).show();
                                        adapter_notificationsCompany.notifyDataSetChanged();
                                      attachListener();
                                    }
                                }
                            });
                        } catch (Exception io) {
                            io.printStackTrace();
                            adapter_notificationsCompany.notifyDataSetChanged();
                            Toast.makeText(Activity_Notifications_Company.this, "Error \n" + io.getMessage(), Toast.LENGTH_SHORT).show();

                        }

                        break;


                }

            }
        });
        itemTouchHelper.attachToRecyclerView(rvNotifications);
    }


    private void attachListener() {
        model_notificationsList.clear();
        addValueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChildren()) {
                    Log.d("taggggg", dataSnapshot + " :::snapshot1");


                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                        Log.d("taggggg", snapshot + " :::snapshot2");
                        if (snapshot.hasChildren()) {
                            Log.d("taggggg", snapshot + " :::snapshot3");

                            Model_Notifications model_notifications = new Model_Notifications();

                            model_notifications.setTitle(snapshot.child("title").getValue(String.class));
                            model_notifications.setNotificationKey(snapshot.child("notificationKey").getValue(String.class));
                            model_notifications.setBody(snapshot.child("body").getValue(String.class));
                            model_notifications.setFlag(snapshot.child("flag").getValue(String.class));
                            model_notifications.setFromKey(snapshot.child("fromKey").getValue(String.class));

//                            checkRequestStatus(model_notifications, companyKey);


                            model_notificationsList.add(model_notifications);
                            adapter_notificationsCompany.notifyDataSetChanged();
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        };


        reqRef.orderByKey().addValueEventListener(addValueEventListener);


    }


    ///    updated no required yet......
    private void checkRequestStatus(final Model_Notifications model_notifications, String companyKey) {
        Log.d("mytttttt", "companykey::" + companyKey + " :::fromkey: " + model_notifications.getFromKey());

        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Company").child(companyKey).child("Developers").child(model_notifications.getFromKey()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                Log.d("mytttttt", dataSnapshot + " :::datasnapshot");
                if (dataSnapshot.exists()) {

                    String status = dataSnapshot.getValue(String.class);
                    if (status.equals("Added")) {

                        Log.d("myttttttt", model_notifications.isFlag() + "   added");
                        model_notifications.setFlag("added");
                    } else {
                        model_notifications.setFlag("denied");
                        Log.d("myttttttt", model_notifications.isFlag() + "   not added");

                    }
                }

                Log.d("myttttttt", model_notifications.isFlag() + "   ::::::::: final");
                model_notificationsList.add(model_notifications);
                adapter_notificationsCompany.notifyDataSetChanged();

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });


    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        reqRef.removeEventListener(addValueEventListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        MainActivity.redCircleNotification.setVisibility(View.GONE);
        MainActivity.alertCountNotification = 0;
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.switch_menu_sub_admin, menu);
//        MenuItem item = menu.findItem(R.id.myswitch);
//        item.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
//            @Override
//            public boolean onMenuItemClick(MenuItem item) {
//                Toast.makeText(Activity_Notifications_Company.this, "Clicked", Toast.LENGTH_SHORT).show();
//                return false;
//
//            }
//        });

        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {

        final MenuItem alertMenuItem = menu.findItem(R.id.myswitch);
        alertMenuItem.setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                Toast.makeText(Activity_Notifications_Company.this, "clicked", Toast.LENGTH_SHORT).show();
                return false;
            }
        });

        return super.onPrepareOptionsMenu(menu);
    }
}
