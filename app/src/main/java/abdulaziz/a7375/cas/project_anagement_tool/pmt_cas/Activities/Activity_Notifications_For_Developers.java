package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Notifications_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters.Adapter_Notifications_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Notifications;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

import static abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity.projectName;

public class Activity_Notifications_For_Developers extends AppCompatActivity {


    RecyclerView rvNotificationsDevelopers;
    Adapter_Notifications_Developers adapter_notifications;
    List<Model_Notifications> notificationsList;
    ValueEventListener valueEventListener;
    DatabaseReference developerNotificationRef = FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Notifications").child("Users").child("Developers");
    private ItemTouchHelper itemTouchHelper;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__notifications__for__developers);
        getSupportActionBar().setTitle(projectName);

        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        rvNotificationsDevelopers = findViewById(R.id.rv_act_notification_developers);
        rvNotificationsDevelopers.setLayoutManager(new LinearLayoutManager(this));
        rvNotificationsDevelopers.setHasFixedSize(true);
        notificationsList = new ArrayList<>();

//        adapter_notifications = new Adapter_Notifications_Developers(notificationsList);
//        rvNotificationsDevelopers.setAdapter(adapter_notifications);
//        adapter_notifications.notifyDataSetChanged();


        listenToNotifications(currentUserId);

        if (!currentUserId.equals("")) {
            createSwipeToDelete();
        }

    }


    private void createSwipeToDelete() {


        itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                new RecyclerViewSwipeDecorator.Builder(Activity_Notifications_For_Developers.this, c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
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

                        Model_Notifications model_notifications = notificationsList.get(viewHolder.getAdapterPosition());
                        AlertDialog alertDialog = new AlertDialog.Builder(Activity_Notifications_For_Developers.this)
                                .setCancelable(false)
                                .setTitle(model_notifications.getTitle())
                                .setMessage(model_notifications.getBody())
                                .setPositiveButton("CANCEL", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        adapter_notifications.notifyDataSetChanged();
                                    }
                                })
                                .create();
                        alertDialog.show();

                        break;


                    case ItemTouchHelper.RIGHT: //delete

                        AlertDialog alertDialog2 = new AlertDialog.Builder(Activity_Notifications_For_Developers.this)
                                .setCancelable(false)
                                .setTitle("Are you sure to delete this notification")
                                .setPositiveButton("Confirm Delete", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {

                                        developerNotificationRef.child(currentUserId).child(notificationsList.get(viewHolder.getAdapterPosition()).getNotificationKey()).removeValue().addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {

                                                if (task.isSuccessful()) {
                                                    Toast.makeText(Activity_Notifications_For_Developers.this, "Deleted", Toast.LENGTH_SHORT).show();
                                                    notificationsList.remove(viewHolder.getAdapterPosition());
                                                    adapter_notifications.notifyDataSetChanged();
                                                } else {
                                                    Toast.makeText(Activity_Notifications_For_Developers.this, "Error \n" + task.getException(), Toast.LENGTH_SHORT).show();
                                                    adapter_notifications.notifyDataSetChanged();
                                                }
                                            }
                                        });
                                    }
                                })
                                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        dialog.dismiss();
                                        adapter_notifications.notifyDataSetChanged();
                                    }
                                })
                                .create();
                        alertDialog2.show();


                        break;


                }

            }
        });
        itemTouchHelper.attachToRecyclerView(rvNotificationsDevelopers);
    }


    private void listenToNotifications(String uid) {

        valueEventListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChildren()) {

                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {

                        Model_Notifications model_notifications = new Model_Notifications();
                        model_notifications.setTitle(snapshot.child("title").getValue(String.class));
                        model_notifications.setBody(snapshot.child("body").getValue(String.class));
                        //     model_notifications.setFlag(snapshot.child("flag").getValue(boolean.class));
                        model_notifications.setNotificationKey(snapshot.child("notificationKey").getValue(String.class));
                        notificationsList.add(model_notifications);
// adapter_notifications.notifyDataSetChanged();
                    }


                    Collections.reverse(notificationsList);
                    adapter_notifications = new Adapter_Notifications_Developers(notificationsList);
                    rvNotificationsDevelopers.setAdapter(adapter_notifications);


                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        };
        developerNotificationRef.child(uid).orderByKey().addListenerForSingleValueEvent(valueEventListener);
    }//end on create

    @Override
    protected void onResume() {
        super.onResume();
        MainActivity.redCircleNotification.setVisibility(View.GONE);
        MainActivity.alertCountNotification = 0;
    }
}