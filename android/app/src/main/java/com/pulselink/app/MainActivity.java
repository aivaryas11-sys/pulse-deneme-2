package com.pulselink.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.*;
import android.view.View;
import android.graphics.Color;

public class MainActivity extends Activity {
    EditText address, code;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box=new LinearLayout(this); box.setOrientation(1); box.setPadding(32,48,32,24); box.setBackgroundColor(Color.rgb(16,19,29));
        TextView title=new TextView(this); title.setText("PulseLink"); title.setTextSize(30); title.setTextColor(Color.rgb(139,233,253)); box.addView(title);
        TextView sub=new TextView(this); sub.setText("Bilgisayar bağlantısı"); sub.setTextColor(Color.WHITE); box.addView(sub);
        address=new EditText(this); address.setSingleLine(); address.setHint("http://192.168.1.x:8765"); box.addView(address);
        code=new EditText(this); code.setSingleLine(); code.setHint("6 haneli eşleştirme kodu"); box.addView(code);
        Button start=new Button(this); start.setText("Arka plan titreşimini başlat"); box.addView(start);
        Button stop=new Button(this); stop.setText("Servisi durdur"); box.addView(stop);
        TextView note=new TextView(this); note.setTextColor(Color.LTGRAY); note.setText("Telefon ve bilgisayar aynı Wi-Fi ağında olmalı."); box.addView(note);
        start.setOnClickListener(v -> {
            Intent i=new Intent(this,HapticService.class);
            i.putExtra("address",address.getText().toString().trim());
            i.putExtra("code",code.getText().toString().trim());
            startForegroundService(i);
        });
        stop.setOnClickListener(v -> stopService(new Intent(this,HapticService.class)));
        setContentView(box);
    }
}
