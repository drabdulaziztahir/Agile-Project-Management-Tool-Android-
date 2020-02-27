package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging.MySingleton;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class TestToSendPushNotificaton extends AppCompatActivity {

    String tokenn;

    final String FCM_API = "https://fcm.googleapis.com/fcm/send";
    final String serverKey = "key=" + "AAAAP4cxXGQ:APA91bFmm2aNaCVgys2BbHIAPxdlUjY07DRsYATXEsr6KuHphkL-IE0BqlmpJqMqyCr5ncE3L85RYXdzL3bKhinI9y1raYTe-XNguLW4CZfoArXdexDX2ka_7v8SaZ6kzS7OyQu-PA9X";
    final String contentType = "application/json";
    final String TAG = "NOTIFICATION_TAG";
    String NOTIFICATION_TITLE = "title";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_to_send_push_notificaton);
        FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(this, new OnSuccessListener<InstanceIdResult>() {
            @Override
            public void onSuccess(InstanceIdResult instanceIdResult) {

                tokenn = instanceIdResult.getToken();
                Log.d(TAG, tokenn + " :::token");

            }
        });

    }


    public void sendNotification(View view) {

        String msg = "hello from test";
        String NOTIFICATION_MESSAGE = msg;

        String TOKEN = tokenn;
        Log.d(TAG, "token in sending::::  " + TOKEN);

        JSONObject notification = new JSONObject();
        JSONObject notifcationBody = new JSONObject();

        try {
            notifcationBody.put("title", NOTIFICATION_TITLE);
            notifcationBody.put("message", NOTIFICATION_MESSAGE);

            notification.put("to", TOKEN);
            notification.put("data", notifcationBody);

        } catch (JSONException e) {

            Log.d(TAG, e.getMessage() + " :::: exception");
        }
        sendNoti(notification);

    }

    private void sendNoti(JSONObject notification) {

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(FCM_API, notification, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "on responce ::: " + response);


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(TestToSendPushNotificaton.this, "Request error", Toast.LENGTH_LONG).show();
                Log.i(TAG, "onErrorResponse: Didn't work");
            }
        }){
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("Authorization", serverKey);
                params.put("Content-Type", contentType);
                return params;
            }
        };
        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjectRequest);
    }


}
