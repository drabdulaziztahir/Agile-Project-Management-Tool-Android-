package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;

public class Activity_Show_Image_Full_Screen extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show__image__full__screen);

        String imageUrl = getIntent().getStringExtra("imageUrl");
        PhotoView photoView = (PhotoView) findViewById(R.id.photo_view);
        Glide.with(this).load(imageUrl).into(photoView);

    }
}
