package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.os.Bundle;
import android.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

public class Main2Activity extends AppCompatActivity {
    ViewPager viewPager;
    PagerAdapter pagerAdapter;
    public int NUM_PAGES = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        viewPager = findViewById(R.id.view_pager);
        pagerAdapter = new MyPagerAdapter(getSupportFragmentManager());
        //pagerAdapter = new MySingleAdapter(getSupportFragmentManager());
        //mPagerAdapter = new MyPagerAdapter(getSupportFragmentManager());
        viewPager.setAdapter(pagerAdapter);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.setupWithViewPager(viewPager);

    }

    public class MySingleAdapter extends FragmentStatePagerAdapter {
        public MySingleAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            return new Fragment_BackLogs();
        }

        @Override
        public int getCount() {
            return 1;
        }
    }


    public class MyPagerAdapter extends FragmentStatePagerAdapter {

        public MyPagerAdapter(@NonNull FragmentManager fm) {
            super(fm);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            switch (position) {
                case 0:
                    return new Fragment_BackLogs();
                case 1:
                    return new Fragment_Sprint();
                default:
                    return new Fragment_Developers();
            }
        }

        @Override
        public int getCount() {
            return NUM_PAGES;
        }
    }
}
