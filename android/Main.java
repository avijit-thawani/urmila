package org.urmila.nudge;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.widget.*;
import android.view.*;

public class Main extends Activity {
    LinearLayout column;
    TextView state,detail;
    Button start,test;
    CheckBox enable;
    Handler handler=new Handler(Looper.getMainLooper());
    int dp(int n) {return Math.round(n*getResources().getDisplayMetrics().density);}
    <T extends TextView> T add(T v,String label,int size,int color,int gap) {
        v.setText(label);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setAllCaps(false);
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
        params.topMargin=dp(gap);
        column.addView(v,params);
        return v;
    }
    void box(View v,int color) {
        GradientDrawable shape=new GradientDrawable();
        shape.setCornerRadius(dp(16));
        shape.setColor(color);
        v.setBackground(shape);
        v.setPadding(dp(16),dp(16),dp(16),dp(16));
    }
    public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff101c2a);
        column=new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(24),dp(42),dp(24),dp(48));
        scroll.addView(column);
        setContentView(scroll);
        state=add(new TextView(this),"MONITOR ONLY",13,0xff87ebc8,12);
        add(new TextView(this),"Urmila",34,Color.WHITE,8).setTypeface(Typeface.DEFAULT_BOLD);
        detail=add(new TextView(this),"",18,Color.WHITE,22);
        detail.setLineSpacing(dp(8),1);
        box(detail,0xff20344a);
        enable=add(new CheckBox(this),"Nudge when snoring on back",16,Color.WHITE,20);
        add(new TextView(this),"3 minutes together · 45 min apart · up to 3 nudges per session",15,0xffb9c9d8,8);
        start=add(new Button(this),"Start night",18,0xff101c2a,22);
        box(start,0xff87ebc8);
        test=add(new Button(this),"Test watch buzz",16,Color.WHITE,12);
        box(test,0xff294158);
        add(new TextView(this),"Open Urmila on your Pebble. Keep the phone uncovered by the bed. Audio stays in memory.",15,0xffb9c9d8,18);
        enable.setSaveEnabled(false);
        start.setOnClickListener(v->{
            if (Night.active!=null) {
                stopService(new Intent(this,Night.class));
                enable.setChecked(false);
            } else if (checkSelfPermission("android.permission.RECORD_AUDIO")!=0) {
                requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);
            } else begin();
        });
        test.setOnClickListener(v->{
            Session s=Night.active;
            Toast.makeText(this,s!=null && s.test(SystemClock.elapsedRealtime())?"Test requested":"Start monitoring and wait for an angle",Toast.LENGTH_SHORT).show();
        });
    }
    void begin() {
        startForegroundService(new Intent(this,Night.class).putExtra("armed",enable.isChecked()));
    }
    public void onRequestPermissionsResult(int code,String[] p,int[] grant) {
        if (code==1 && grant.length>0 && grant[0]==0) begin();
    }
    Runnable refresh=new Runnable() {
        public void run() {
            Session s=Night.active;
            if (s!=null) enable.setChecked(s.armed);
            enable.setEnabled(s==null);
            state.setText(s==null?"IDLE":s.armed?"NUDGES ON":"MONITOR ONLY");
            detail.setText(s==null?Night.message:s.status(SystemClock.elapsedRealtime()));
            start.setText(s==null?"Start night":"Stop night");
            handler.postDelayed(this,1000);
        }
    };
    protected void onResume() { super.onResume(); refresh.run(); }
    protected void onPause() { handler.removeCallbacks(refresh); super.onPause(); }
}
