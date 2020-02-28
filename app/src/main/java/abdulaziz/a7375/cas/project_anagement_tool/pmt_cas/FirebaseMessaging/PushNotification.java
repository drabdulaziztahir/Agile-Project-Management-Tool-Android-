package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FirebaseMessaging;

import android.util.Log;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import static com.facebook.FacebookSdk.getApplicationContext;

public class PushNotification {


    final static String FCM_API = "https://fcm.googleapis.com/fcm/send";
    final static String serverKey = "key=" + "AAAAP4cxXGQ:APA91bFmm2aNaCVgys2BbHIAPxdlUjY07DRsYATXEsr6KuHphkL-IE0BqlmpJqMqyCr5ncE3L85RYXdzL3bKhinI9y1raYTe-XNguLW4CZfoArXdexDX2ka_7v8SaZ6kzS7OyQu-PA9X";
    final static String contentType = "application/json";
    final static String TAG = "NOTIFICATION_TAG";
    static boolean result = false;

    public static boolean sendPushNotificationByandTo(String title, String body, String toDeviceTokeId) {


        JSONObject notification = new JSONObject();
        JSONObject notifcationBody = new JSONObject();

        try {
            notifcationBody.put("title", title);
            notifcationBody.put("message", body);

            notification.put("to", toDeviceTokeId);
            notification.put("data", notifcationBody);

        } catch (JSONException e) {

            Log.d(TAG, e.getMessage() + " :::: exception");
        }
        return sendNotification(notification);
    }

    private static boolean sendNotification(JSONObject notification) {


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(FCM_API, notification, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                Log.d(TAG, "on responce ::: " + response  );
                result = true;
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.i(TAG, "onErrorResponse: Didn't work");
                result = false;
            }
        }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("Authorization", serverKey);
                params.put("Content-Type", contentType);
                return params;
            }
        };
        MySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjectRequest);


        return result;

    }


}
