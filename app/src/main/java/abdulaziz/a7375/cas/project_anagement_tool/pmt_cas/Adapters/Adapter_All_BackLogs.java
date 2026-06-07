package abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Adapters;

import android.content.Context;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.Activity_All_Companies;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.Activities.MainActivity;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.BottomSheets.Bottom_Sheet_Assignee;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBase.MyFireBase;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_BackLog;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.FireBaseModels.Model_Comments;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.R;
import abdulaziz.a7375.cas.project_anagement_tool.pmt_cas.UtilityClasses.ItemTouchHelperAdapter;
import de.hdodenhof.circleimageview.CircleImageView;

public class Adapter_All_BackLogs extends RecyclerView.Adapter<Adapter_All_BackLogs.All_BackLogs_ViewHolder> implements ItemTouchHelperAdapter, Bottom_Sheet_Assignee.ItemClickListener {
    private List<Model_BackLog> list_backlogs;
    private Context context;
    DatabaseReference mRef = FirebaseDatabase.getInstance().getReference("PMT_CAS");
    OnBackLogListener mOnBackLogListener;
    private ItemTouchHelper mTouchHelper;
    public static HashMap<String, String> mapDeveloperImageUrls = new HashMap<>();

    public void setTouchHelper(ItemTouchHelper touchHelper) {
        this.mTouchHelper = touchHelper;
    }

    public Adapter_All_BackLogs(List<Model_BackLog> list_backlogs, OnBackLogListener OnBackLogListener) {
        this.list_backlogs = list_backlogs;
        this.mOnBackLogListener = OnBackLogListener;
    }

    public static void setDeveloperImages(HashMap<String, String> map) {
        mapDeveloperImageUrls = map;
    }

    @NonNull
    @Override
    public All_BackLogs_ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        return new All_BackLogs_ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rv_show_all_backlogs, parent, false), mOnBackLogListener);
    }

    @Override
    public void onBindViewHolder(@NonNull final All_BackLogs_ViewHolder holder, final int position) {
        final Model_BackLog backLog = list_backlogs.get(position);

        holder.tvName.setText(backLog.getBackLogName());
        holder.tvDescription.setText(backLog.getDescription());
        holder.tvStatus.setText(backLog.getCurrentStatus());


        if (backLog.getAssignee_id() != null) {

            mRef.child("Users").child("Developers").child(backLog.getAssignee_id()).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.hasChildren()) {
                        Log.d("mytagjjjj", "::: " + dataSnapshot.child("developerThumbnail").getValue().toString());
                        //  Log.d("mytagjjjj",getImage(dataSnapshot.child("developerThumbnail").getValue().toString()));
                        if (!dataSnapshot.child("developerThumbnail").getValue().toString().equals("")) {

                            Glide.with(context)
                                    .load(dataSnapshot.child("developerThumbnail").getValue().toString())
                                    .apply(RequestOptions.placeholderOf(R.drawable.person).error(R.drawable.ic_error_outline_black_24dp))
                                    .into((holder.iv_assignee));

                        } else {
                            //no thumbanil of developer
                            holder.iv_assignee.setImageResource(R.drawable.person);

                        }

                        holder.iv_assignee.setBorderColor(context.getResources().getColor(R.color.colorPrimary));

                    }


                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });


        } else {
            holder.iv_assignee.setImageResource(R.drawable.person);
            holder.iv_assignee.setBorderColor(context.getResources().getColor(R.color.colorRed));
        }

        //------------Download thumbnail and set here---------------
        //model__backLog.getAssignee_thumbnail();
        //holder.iv_assignee.setImageResource();
        //holder.tvSerial.setText(String.valueOf(model__backLog.getBackLogId()));

        holder.ivExpand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Log.d("aaaaaaaaaaaaa", "Is Selected" + backLog.isExpanded());
                backLog.setExpanded(!backLog.isExpanded());
                holder.comments_container.setVisibility(backLog.isExpanded() ? View.VISIBLE : View.GONE);

                if (backLog.isExpanded())
                    holder.comments_container.setVisibility(View.VISIBLE);
                else
                    holder.comments_container.setVisibility(View.GONE);

            }
        });

        if (backLog.getCurrentStatus().equals("Todo")){
            holder.tv_status_indicator.setBackgroundColor(context.getResources().getColor(R.color.todoTask));
        }else if (backLog.getCurrentStatus().equals("Done")){
            holder.tv_status_indicator.setBackgroundColor(context.getResources().getColor(R.color.doneTask));
        }else{
            holder.tv_status_indicator.setBackgroundColor(context.getResources().getColor(R.color.inProgressTask));
        }


    }

    public String getImage(String developerKey) {
        return mapDeveloperImageUrls.get(developerKey);
    }

    @Override
    public int getItemCount() {
        return list_backlogs.size();
    }

    @Override
    public void onItemMove(int fromPosition, int toPosition) {
        Toast.makeText(context, "On Item Move", Toast.LENGTH_SHORT).show();
        Log.d("aaaaaaaaaaaaaa", "Item moved form " + fromPosition + "TO " + toPosition);
    }

    @Override
    public void onItemSwiped(int position, int direction) {
        Log.d("aaaaaaaaaaaaaa", "Item Swiped form " + position + "Direction " + direction);
    }

    //On Assignee Click Listener
    @Override
    public void onItemClick(String itemId) {
        Toast.makeText(context, itemId + "", Toast.LENGTH_SHORT).show();

    }

    class All_BackLogs_ViewHolder extends RecyclerView.ViewHolder {

        GestureDetector gestureDetector;
        OnBackLogListener mOnBackLogListener;
        TextView tvName, tvDescription, tvStatus,tv_status_indicator;
        EditText etcomment;
        ImageView ivExpand;
        Button btnPost;
        View comments_container;
        CircleImageView iv_assignee;

        All_BackLogs_ViewHolder(@NonNull View itemView, final OnBackLogListener listener) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_backlog_name);
            tvDescription = itemView.findViewById(R.id.tv_backlog_description);
            tvStatus = itemView.findViewById(R.id.tv_backlog_status);
            tv_status_indicator = itemView.findViewById(R.id.tv_status_indicator);
            ivExpand = itemView.findViewById(R.id.iv_toogle_expanded);
            comments_container = itemView.findViewById(R.id.expanded_comment_container);
            iv_assignee = itemView.findViewById(R.id.iv_assignee);
            etcomment = itemView.findViewById(R.id.row_rv_et_comment);
            btnPost = itemView.findViewById(R.id.btnPost);


            this.mOnBackLogListener = listener;

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    mOnBackLogListener.onBackLogClick(getAdapterPosition());
                }
            });

            if (!Activity_All_Companies.isCurrentUserAdmin) {
                iv_assignee.setOnClickListener(null);
                ivExpand.setVisibility(View.GONE);
            } else {
                iv_assignee.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        mOnBackLogListener.onAssigneeClick(list_backlogs.get(getAdapterPosition()).getBackLogId(), getAdapterPosition());
                    }
                });
                ivExpand.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        mOnBackLogListener.onBackLogClick(getAdapterPosition());
                    }
                });
                btnPost.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (list_backlogs.get(getAdapterPosition()).getAssignee_id() != null) {
                            if (!list_backlogs.get(getAdapterPosition()).getAssignee_id().isEmpty()) {
                                final String commentText = etcomment.getText().toString();
                                if (!commentText.isEmpty()) {
                                    btnPost.setEnabled(false);

                                    Calendar c = Calendar.getInstance();
                                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm");
                                    String date = simpleDateFormat.format(c.getTime());

                                    DatabaseReference reference = MyFireBase.getCommentRefOnBackLog(list_backlogs.get(getAdapterPosition()).getBackLogId());
                                    String commentId = reference.push().getKey();

                                    Model_Comments comments = new Model_Comments();
                                    comments.setComment(commentText);
                                    comments.setCommentedById(Activity_All_Companies.currentUserKey);
                                    comments.setId(commentId);
                                    comments.setPostedDate(date);
                                    comments.setTaskAssignedToId(list_backlogs.get(getAdapterPosition()).getAssignee_id());

                                    reference.child(commentId).setValue(comments).addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if (task.isSuccessful()) {
                                                Toast.makeText(context, "Comment Posted Successfully", Toast.LENGTH_SHORT).show();

                                                String title = "COMMENT RECEIVED";
                                                String body = "you received a new comment " + "''" + commentText + "''" + " on backLog " + list_backlogs.get(getAdapterPosition()).getBackLogName() + " in project " + MainActivity.projectName + " of company " + MainActivity.companyName;
                                                MainActivity.sendNotificationToDeveloper(title, body, list_backlogs.get(getAdapterPosition()).getAssignee_id());
                                                btnPost.setEnabled(true);
                                                etcomment.setText("");
                                                comments_container.setVisibility(View.GONE);
                                            }
                                        }
                                    });
                                }
                            } else {
                                Toast.makeText(context, "First assign task to someone.", Toast.LENGTH_SHORT).show();
                            }
                        }

                    }
                });

            }


            //            itemView.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    Model_BackLog model_backLog = list_backlogs.get(getAdapterPosition());
//
////                    Intent intent = new Intent(context, Activity_Show_BackLog_detail.class);
////                    intent.putExtra("name", model_backLog.getName());
////                    intent.putExtra("description", model_backLog.getDescription());
////                    intent.putExtra("status",model_backLog.getCurrentStatus());
////                    //intent.putExtra("backlog_id", model_backLog.);
//                    //  context.startActivity(intent);
//                }
//            });
//
//            itemView.setOnTouchListener(new View.OnTouchListener() {
//                @Override
//                public boolean onTouch(View v, MotionEvent event) {
//                    gestureDetector.onTouchEvent(event);
//                    return true;
//                }
//            });
//
//            gestureDetector = new GestureDetector(context, new GestureDetector.OnGestureListener() {
//                @Override
//                public boolean onDown(MotionEvent e) {
//                    Toast.makeText(context, "On Down Called", Toast.LENGTH_SHORT).show();
//                    return true;
//                }
//
//                @Override
//                public void onShowPress(MotionEvent e) {
//                    Toast.makeText(context, "On Show Press Called", Toast.LENGTH_SHORT).show();
//                }
//
//                @Override
//                public boolean onSingleTapUp(MotionEvent e) {
//                    mOnBackLogListener.onBackLogClick(getAdapterPosition());
//                    Toast.makeText(context, "On Sinle tapUp Called", Toast.LENGTH_SHORT).show();
//                    return true;
//                }
//
//                @Override
//                public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
//                    Toast.makeText(context, "On Scroll called", Toast.LENGTH_SHORT).show();
//                    return true;
//                }
//
//                @Override
//                public void onLongPress(MotionEvent e) {
//                    mTouchHelper.startDrag(All_BackLogs_ViewHolder.this);
//                }
//
//                @Override
//                public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
//                    return false;
//                }
//            });
        }
    }

    public interface OnBackLogListener {
        void onBackLogClick(int position);

        void onAssigneeClick(String backLogId, int position);
    }
}

