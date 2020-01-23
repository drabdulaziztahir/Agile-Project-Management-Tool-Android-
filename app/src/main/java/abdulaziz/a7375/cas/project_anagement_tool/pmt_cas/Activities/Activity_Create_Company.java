package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Attachment;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Company;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import id.zelory.compressor.Compressor;

public class Activity_Create_Company extends AppCompatActivity implements Bottom_Sheet_Attachment.ItemAttachmentClickListener {
    Button btnCreateCompany;
    EditText etCompanyName;
    EditText etCompanyDescrip, etCompanyDomain;
    DatabaseReference companyReference;
    String userPrimaryKey, name, description, domain;
    List<String> reservedDomains;
    ImageView ivAddCompanyImg, ivCompanyImage;

    Bitmap comapnayBitmap = null;
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity__create__company);

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("please wait");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.setCancelable(false);
        progressDialog.create();

        getSupportActionBar().setTitle("Create company");
        //Firebase Instane
        companyReference = MyFireBase.COMPANY_REFERENCE;

        userPrimaryKey = Activity_Show_Companies.currentUserKey;

        reservedDomains = new ArrayList<>();

        companyReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot iterator : dataSnapshot.getChildren()) {

                    String str = iterator.child("CompanyDetails").child("domainUnique").getValue(String.class);
                    reservedDomains.add(str);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });

        //Create company here...
        //And this USER is the admin of this company by default.
        etCompanyName = findViewById(R.id.etCompanyNameCreateComp);
        etCompanyDescrip = findViewById(R.id.etCompanyDescription);
        etCompanyDomain = findViewById(R.id.etUniqueDomain);
        ivAddCompanyImg = findViewById(R.id.imageView4);
        ivCompanyImage = findViewById(R.id.ivCompanyImage);

        ivAddCompanyImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Bottom_Sheet_Attachment bottomSheetAttachment = new Bottom_Sheet_Attachment();
                bottomSheetAttachment.show(getSupportFragmentManager(), "add company image");
            }
        });


        etCompanyDomain.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!reservedDomains.isEmpty()) {
                    Log.d("aaaaaaaaaaaaaaaaaaa", "Reserved domains" + reservedDomains.toString());
                    for (String str : reservedDomains) {
                        //if (str.equals(s.toString())) {
                        //  etCompanyDomain.setError("Domain Already Exists");
                        //}
                    }

                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        btnCreateCompany = findViewById(R.id.btnCreateCompany);
        btnCreateCompany.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                name = etCompanyName.getText().toString();
                description = etCompanyDescrip.getText().toString();
                domain = etCompanyDomain.getText().toString();


                if (!name.isEmpty()) {

                    if (!description.isEmpty()) {

                        if (!reservedDomains.contains(domain)) {

                            progressDialog.show();
                            final Model_Company company = new Model_Company(name, domain, description, userPrimaryKey, "");

                            Log.d("vvvvvvvvvvv", company.getAdminId());
                            companyReference.child(domain).child("CompanyDetails").setValue(company).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(Activity_Create_Company.this, "Company Created Successfully", Toast.LENGTH_SHORT).show();
//                                        Intent intent = new Intent(Activity_Create_Company.this, Activity_Show_Companies.class);
//                                        intent.putExtra("isUserNameInserted", true);
//                                        intent.putExtra("companyKey",domain);
//                                        intent.putExtra("isUserNameInserted",true);
//                                        startActivity(intent);

                                        if (comapnayBitmap != null) {
                                            //upload to fireStorge
                                            ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                            comapnayBitmap.compress(Bitmap.CompressFormat.JPEG, 10, baos);
                                            byte[] data = baos.toByteArray();

                                            final StorageReference mStorageRef = FirebaseStorage.getInstance().getReference("PMT_CAS").child("CompanyLogos").child(domain);
                                            mStorageRef.putBytes(data).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                                                @Override
                                                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {


                                                    mStorageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                                        @Override
                                                        public void onSuccess(Uri uri) {
                                                            String thumbUrl = uri.toString();

                                                            companyReference.child(domain).child("CompanyDetails").child("imageThumb").setValue(thumbUrl).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                                @Override
                                                                public void onSuccess(Void aVoid) {
                                                                    progressDialog.dismiss();
                                                                    Intent intent = new Intent();
                                                                    intent.putExtra("IS_COMPANY_CREATED", true);
                                                                    setResult(RESULT_OK, intent);
                                                                    //close this Activity...
                                                                    finish();
                                                                }
                                                            });
                                                            Log.d("mytagg", thumbUrl + "   added too");
                                                        }
                                                    });
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    Toast.makeText(Activity_Create_Company.this, "Company Logo Add Failed", Toast.LENGTH_SHORT).show();
                                                    progressDialog.dismiss();
                                                }
                                            });


                                        } else {
                                            //no thumb to upload
                                            progressDialog.dismiss();
                                            Intent intent = new Intent();
                                            intent.putExtra("IS_COMPANY_CREATED", true);
                                            setResult(RESULT_OK, intent);
                                            //close this Activity...
                                            finish();

                                        }


                                    } else {
                                        progressDialog.dismiss();
                                        Toast.makeText(Activity_Create_Company.this, "Some Error Occured", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                        } else {//Domain Already Exists..
                            etCompanyDomain.setError("Domain Already Exists");
                            Toast.makeText(Activity_Create_Company.this, "Domain Must be Unique", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        //Description Empty..
                        etCompanyDescrip.setError("Empty Description");
                        Toast.makeText(Activity_Create_Company.this, "Empty Description", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    //Name Empty..
                    etCompanyName.setError("Empty Name");
                    Toast.makeText(Activity_Create_Company.this, "Empty Name", Toast.LENGTH_SHORT).show();

                }
            }//On CLick

        });//Create Company Click Listener..

    }//On Create


    /// to add company Image
    @Override
    public void onAttachmentItemClick(String item) {

    }

    //comapny image
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            Log.d("bitmappp", "request code ok");
            Bitmap bitmap = null;
            switch (requestCode) {
                case Bottom_Sheet_Attachment.REQUEST_CODE_CAMERA:
                    Log.d("bitmappp", "bitmap camera");
                    bitmap = (Bitmap) data.getExtras().get("data");
                    break;
                case Bottom_Sheet_Attachment.REQUEST_CODE_GALLERY:
                    Log.d("bitmappp", "bitmap gallary");
                    Uri imageUri = data.getData();
                    try {
                        bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
                    } catch (IOException e) {
                        e.printStackTrace();
                        //       progressDialog.setMessage(e.getLocalizedMessage());
                    }
                    break;
                case Bottom_Sheet_Attachment.REQUEST_CODE_PICK_FILE:
                    Toast.makeText(this, "not yet implemented this feature", Toast.LENGTH_SHORT).show();
                    break;
            }

            if (bitmap != null) {
                comapnayBitmap = bitmap;
                ivCompanyImage.setImageBitmap(comapnayBitmap);
            }


        }
    }
}