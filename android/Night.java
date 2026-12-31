package org.urmila.nudge;

import android.app.*;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.*;
import android.os.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class Night extends Service {
    static volatile Session active;
    static volatile String message="Ready to monitor";
    private volatile boolean live;
    private volatile ServerSocket server;
    private PowerManager.WakeLock lock;
    private Session session;
    private String result="Session ended";

    public IBinder onBind(Intent i) { return null; }

    public int onStartCommand(Intent intent,int flags,int id) {
        if (live) return START_NOT_STICKY;
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("night","Monitoring",NotificationManager.IMPORTANCE_LOW));
        PendingIntent show=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
        startForeground(1,new Notification.Builder(this,"night").setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("Urmila is listening").setContentText("Tap to return and stop")
            .setContentIntent(show).setOngoing(true).build());
        lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Urmila:Night");
        lock.acquire(10*3600000L);
        live=true;
        session=new Session(intent.getBooleanExtra("armed",false));
        active=session;
        message="Starting microphone";
        new Thread(this::serve,"Watch").start();
        new Thread(this::listen,"Detector").start();
        return START_NOT_STICKY;
    }

    private void fail(String why) {
        if (live) { result=why; stopSelf(); }
    }

    private boolean powerOK() {
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (b==null) return false;
        int temperature=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
        int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
        int scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,100);
        return temperature>=0 && temperature<400 && level*100>25*scale
            && getSystemService(PowerManager.class).getCurrentThermalStatus()<PowerManager.THERMAL_STATUS_SEVERE;
    }

    private void listen() {
        AudioRecord mic=null;
        try (InputStream in=getAssets().open("snore.bin")) {
            Snore model=new Snore(in);
            int hz=48000;
            int channel=AudioFormat.CHANNEL_IN_MONO, fmt=AudioFormat.ENCODING_PCM_16BIT;
            mic=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,hz,channel,fmt,
                Math.max(4*hz,AudioRecord.getMinBufferSize(hz,channel,fmt)));
            mic.startRecording();
            if (mic.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING) throw new IOException();
            short[] pcm=new short[60*hz];
            long end=SystemClock.elapsedRealtime()+10*3600000L;
            int at=0;
            while (live && SystemClock.elapsedRealtime()<end) {
                if (at==0 && !powerOK()) { fail("Stopped for battery or temperature"); return; }
                int n=mic.read(pcm,at,Math.min(hz,pcm.length-at));
                if (n<=0) throw new IOException();
                at+=n;
                if (at==pcm.length) {
                    double score=model.score(pcm);
                    if (live) session.minute(SystemClock.elapsedRealtime(),score,model.cut);
                    at=0;
                }
            }
            fail("Ten-hour session ended");
        } catch (Exception e) { fail("Could not read microphone or detector"); }
        finally { if (mic!=null) mic.release(); }
    }

    // Local relay only. No recording, file API or remote settings endpoint.
    private String line(InputStream in) throws IOException {
        StringBuilder b=new StringBuilder();
        for (int i=0;i<2048;i++) {
            int c=in.read();
            if (c<0) throw new EOFException();
            if (c=='\n') return b.toString();
            if (c!='\r') b.append((char)c);
        }
        throw new IOException("Header too long");
    }

    private void serve() {
        try (ServerSocket ss=new ServerSocket(48719,4,InetAddress.getByName("127.0.0.1"))) {
            server=ss;
            while (live) {
                try (Socket s=ss.accept()) {
                    s.setSoTimeout(1500);
                    InputStream in=new BufferedInputStream(s.getInputStream());
                    String first=line(in);
                    if (first==null || !first.matches("POST /pose/-?[0-9]{1,5}/-?[0-9]{1,5}/[0-9]{1,10} HTTP/1[.][01]")) continue;
                    int count=0;
                    while (count<40 && !line(in).isEmpty()) count++;
                    if (!live || count==40) continue;
                    String[] v=first.split(" ")[1].split("/");
                    int reply=session.pose(SystemClock.elapsedRealtime(),Integer.parseInt(v[2]),Integer.parseInt(v[3]),Integer.parseInt(v[4]));
                    String body=String.valueOf(reply);
                    String header="HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nConnection: close\r\nContent-Length: "+body.length()+"\r\n\r\n";
                    s.getOutputStream().write((header+body).getBytes(StandardCharsets.US_ASCII));
                } catch (IOException | NumberFormatException ignored) { if (ss.isClosed()) break; }
            }
        } catch (IOException e) { fail("Watch relay unavailable"); }
    }

    public void onDestroy() {
        live=false;
        if (session!=null) {
            String summary=session.status(SystemClock.elapsedRealtime());
            message=summary.substring(summary.indexOf('\n')+1)+"\n"+result;
        }
        active=null;
        try { if (server!=null) server.close(); } catch (IOException ignored) {}
        if (lock!=null && lock.isHeld()) lock.release();
        super.onDestroy();
    }
}
