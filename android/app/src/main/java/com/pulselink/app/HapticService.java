package com.pulselink.app;

import android.app.*;
import android.content.*;
import android.os.*;
import android.net.Uri;
import android.os.VibrationEffect;
import android.os.Vibrator;
import org.json.JSONObject;
import java.net.*;
import java.io.*;

public class HapticService extends Service {
    volatile boolean alive=false, lastRunning=false;
    Thread worker; Vibrator vibrator; String address, code; int lastRevision=-1;
    @Override public void onCreate(){ super.onCreate(); vibrator=(Vibrator)getSystemService(VIBRATOR_SERVICE); }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        address=intent.getStringExtra("address"); code=intent.getStringExtra("code");
        createChannel(); startForeground(7, new Notification.Builder(this,"pulselink").setContentTitle("PulseLink aktif").setContentText("Bilgisayardan komut bekleniyor").setSmallIcon(android.R.drawable.ic_dialog_info).build());
        alive=true; worker=new Thread(this::loop); worker.start(); return START_STICKY;
    }
    void createChannel(){ if(Build.VERSION.SDK_INT>=26){ NotificationChannel c=new NotificationChannel("pulselink","PulseLink",NotificationManager.IMPORTANCE_LOW); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c); } }
    JSONObject getState() throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(address+"/state").openConnection();
        c.setConnectTimeout(2500);
        c.setReadTimeout(2500);
        try {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
                String line = r.readLine();
                if (line == null) throw new IOException("Sunucudan boş yanıt alındı");
                return new JSONObject(line);
            }
        } finally {
            c.disconnect();
        }
    }
    void loop(){
        while(alive){
            try {
                JSONObject j=getState(); boolean run=j.optBoolean("running"); int rev=j.optInt("revision");
                if(run){ long[] p=new long[j.getJSONArray("pattern").length()]; for(int i=0;i<p.length;i++) p[i]=j.getJSONArray("pattern").getLong(i);
                    if(vibrator!=null && vibrator.hasVibrator() && (rev!=lastRevision || !lastRunning)){
                        vibrator.cancel(); vibrator.vibrate(VibrationEffect.createWaveform(p,0));
                    }
                } else if(lastRunning && vibrator!=null) vibrator.cancel();
                lastRunning=run; lastRevision=rev;
            } catch(Exception e){ if(vibrator!=null) vibrator.cancel(); lastRunning=false; }
            try{Thread.sleep(700);}catch(InterruptedException e){break;}
        }
        if(vibrator!=null) vibrator.cancel();
    }
    @Override public void onDestroy(){ alive=false; if(worker!=null)worker.interrupt(); if(vibrator!=null)vibrator.cancel(); super.onDestroy(); }
    @Override public android.os.IBinder onBind(Intent i){return null;}
}
