package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    Toolbar toolbar;
    BottomNavigationView bottomNavigationView;
    FrameLayout frameLayout;
    FragmentManager fragmentManager;
    FragmentTransaction fragmentTransaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitle("PMT_CAS");
        ActionBar actionBar =getSupportActionBar();
        bottomNavigationView= findViewById(R.id.bottomNavigationView);
        //frameLayout = findViewById(R.id.fragment_container);

        fragmentManager = getSupportFragmentManager();
        fragmentTransaction = fragmentManager.beginTransaction();

        Fragment_BackLogs fragment_backLogs = new Fragment_BackLogs();
        //FragmentShowAllDoctors doctors = new FragmentShowAllDoctors();
        fragmentTransaction.add(R.id.fragment_container, fragment_backLogs);
        fragmentTransaction.commit();

        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                Log.d("aaaaaaaaaaaaa", "Selection" + menuItem.getItemId());

                switch (menuItem.getItemId()) {
                    case R.id.item_backlogs:
                        //bottomNavigationView.setSelectedItemId(R.id.item_backlogs);
                        Toast.makeText(MainActivity.this, "BackLogs", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_BackLogs fragment_backLogs = new Fragment_BackLogs();
                        fragmentTransaction.replace(R.id.fragment_container, fragment_backLogs, "BackLogs");
                        fragmentTransaction.commit();

                        break;
                    case R.id.item_sprint:
                        //bottomNavigationView.setSelectedItemId(R.id.item_sprint);
                        Toast.makeText(MainActivity.this, "Sprint", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Sprint fragment_sprint = new Fragment_Sprint();
                        fragmentTransaction.replace(R.id.fragment_container, fragment_sprint, "Sprint");
                        fragmentTransaction.commit();

                        break;
                    case R.id.item_developers:
                        //bottomNavigationView.setSelectedItemId(R.id.item_developers);
                        Toast.makeText(MainActivity.this, "Developers", Toast.LENGTH_SHORT).show();
                        fragmentTransaction = fragmentManager.beginTransaction();
                        Fragment_Developers fragment_developers = new Fragment_Developers();
                        fragmentTransaction.replace(R.id.fragment_container, fragment_developers, "Developers");
                        fragmentTransaction.commit();
                        break;
                    default:
                        Toast.makeText(MainActivity.this, "None selected", Toast.LENGTH_SHORT).show();


                }
                return true;
            }
        });

    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.item_tab_view){
            startActivity(new Intent(MainActivity.this, Main2Activity.class));
        }
        return true;
    }
}