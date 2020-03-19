package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging;


import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Objects;
import java.util.Random;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Notifications_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Notifications_For_Developers_and_Projects;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private final String ADMIN_CHANNEL_ID = "admin_channel";


    SharedPreferences preferences;
    private boolean isCurrentUserAdmin;
    private boolean isCurrentUserSubAdmin;
    NotificationManager notificationManager;
    private String currentCompanyKey;
    Intent intent;
    PendingIntent pendingIntent;
    private String currentCompanyName;

    int notificationID;


    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);


        Log.d("NOTIFICATION_TAG", remoteMessage.getData().get("title") + "  ::received");
        Log.d("NOTIFICATION_TAG", remoteMessage.getData().get("message") + "  ::received");

        Log.d("NOTIFICATION_TAG", FirebaseAuth.getInstance().getUid() + " ::current user id");

        preferences = getSharedPreferences(getString(R.string.Shared_Preferences), MODE_PRIVATE);
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        isCurrentUserSubAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
        currentCompanyKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), "");
        currentCompanyName = preferences.getString(getString(R.string.Shared_Preferences_Key_CURRENT_COMPANY_NAME), "");

        notificationID = new Random().nextInt(3000);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            setupChannels(notificationManager);
        }


        notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);


        //icon of app
        Bitmap largeIcon = BitmapFactory.decodeResource(getResources(),
                R.drawable.ic_notifications_black_24dp);

        Uri notificationSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, ADMIN_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications_black_24dp)
                .setLargeIcon(largeIcon)
                .setContentTitle(remoteMessage.getData().get("title"))
                .setContentText(remoteMessage.getData().get("message"))
                .setAutoCancel(true)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(remoteMessage.getData().get("message")))
                .setSound(notificationSoundUri);


        //intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//        if ((isCurrentUserAdmin || isCurrentUserSubAdmin)&& !currentCompanyKey.equals("")) {
//            if (remoteMessage.getData().get("title").contains("JOIN REQUEST")) {
//                intent = new Intent(this, Activity_Notifications_Company.class);
//                intent.putExtra("CompanyKey", currentCompanyKey);
//                intent.putExtra("CompanyName", currentCompanyName);
//            } else {
//                intent = new Intent(this, Activity_Notifications_For_Developers_and_Projects.class);
//                intent.putExtra("isForProjects", true);
//            }
//            notificationBuilder.setContentIntent(pendingIntent);
//
//        } else {
//
//            intent = new Intent(this, Activity_Notifications_For_Developers_and_Projects.class);
//            intent.putExtra("isForProjects", false);
//        }
//        pendingIntent = PendingIntent.getActivity(this, 0, intent,
//                PendingIntent.FLAG_ONE_SHOT);


//Set notification color to match your app color template
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            notificationBuilder.setColor(getResources().getColor(R.color.colorPrimary));
        }
        notificationManager.notify(notificationID, notificationBuilder.build());
    }


    @RequiresApi(api = Build.VERSION_CODES.O)
    private void setupChannels(NotificationManager notificationManager) {
        CharSequence adminChannelName = "New notification";
        String adminChannelDescription = "Device to device notification";

        NotificationChannel adminChannel;
        adminChannel = new NotificationChannel(ADMIN_CHANNEL_ID, adminChannelName, NotificationManager.IMPORTANCE_HIGH);
        adminChannel.setDescription(adminChannelDescription);
        adminChannel.enableLights(true);
        adminChannel.setLightColor(Color.RED);
        adminChannel.enableVibration(true);
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(adminChannel);
        }
    }


    @Override
    public void onNewToken(@NonNull String s) {
        super.onNewToken(s);

        preferences = getSharedPreferences(getString(R.string.Shared_Preferences), MODE_PRIVATE);
        isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        isCurrentUserSubAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
        currentCompanyKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), "");

        if (FirebaseAuth.getInstance().getUid() != null) {
            if (isCurrentUserAdmin) {
                updateToken("Admin", s);
            } else if (isCurrentUserSubAdmin) {
                updateToken("SubAdmins", s);
            } else {
                updateToken("Developers", s);
            }
        }
    }

    private void updateToken(final String RefKey, String token) {
        FirebaseDatabase.getInstance().getReference("PMT_CAS").child("Users").child(RefKey).child(Objects.requireNonNull(FirebaseAuth.getInstance().getUid())).child("deviceTokenId").setValue(token).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Log.d("mytag", RefKey + " token refreshed");
                }
            }
        });

    }
}
