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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Random;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Notifications_Admin_sub_Admin;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_Notifications_For_Developers;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private final String ADMIN_CHANNEL_ID = "admin_channel";
//    private boolean isCurrentUserAdmin = MainActivity.isCurrentUserAdmin;
//    private boolean isCurrenUserSubAdmin = MainActivity.isCurrentUserSubAdmin;
//    private String currentCompanyKey = MainActivity.currentCompanyKey;

    Intent intent;

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);



        Log.d("NOTIFICATION_TAG", remoteMessage.getData().get("title") + "  ::received");
        Log.d("NOTIFICATION_TAG", remoteMessage.getData().get("message") + "  ::received");

        Log.d("NOTIFICATION_TAG", FirebaseAuth.getInstance().getUid() + " ::current user id");
        SharedPreferences preferences = getSharedPreferences(getString(R.string.Shared_Preferences), MODE_PRIVATE);
        String currentUserId = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_User), "");
        boolean isCurrentUserAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Admin), false);
        boolean isCurrentUserSubAdmin = preferences.getBoolean(getString(R.string.Shared_Preferences_Key_Is_Current_User_Sub_Admin), false);
        String currentCompanyKey = preferences.getString(getString(R.string.Shared_Preferences_Key_Get_Current_Company_ID), "");


        if ((isCurrentUserAdmin || isCurrentUserSubAdmin)) {
            intent = new Intent(this, Activity_Notifications_Admin_sub_Admin.class);
            Log.d("NOTIFICATION_TAG", "as developer in firebase meassging service");
            intent.putExtra("companyKey", currentCompanyKey);
        } else {
            intent = new Intent(this, Activity_Notifications_For_Developers.class);
            Log.d("NOTIFICATION_TAG", "as developer in firebase meassging service");
        }


        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        int notificationID = new Random().nextInt(3000);

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            setupChannels(notificationManager);
        }

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT);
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
                .setSound(notificationSoundUri);

        if (!currentCompanyKey.equals("")) {
            notificationBuilder.setContentIntent(pendingIntent);
        }


//Set notification color to match your app color template
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            notificationBuilder.setColor(getResources().getColor(R.color.colorPrimaryDark));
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
    }
}
