package com.example.lab13;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // 建立 BroadcastReceiver 物件
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // 接收廣播後，解析 Intent 取得字串訊息
            if (intent.getExtras() != null) {
                TextView tvMsg = findViewById(R.id.tvMsg);
                tvMsg.setText(intent.getExtras().getString("msg"));
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button btnMusic = findViewById(R.id.btnMusic);
        Button btnNew = findViewById(R.id.btnNew);
        Button btnSport = findViewById(R.id.btnSport);

        btnMusic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                register("music");
            }
        });

        btnNew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                register("new");
            }
        });

        btnSport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                register("sport");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 解除註冊廣播接收器
        unregisterReceiver(receiver);
    }

    private void register(String channel) {
        // 建立 IntentFilter 物件來指定接收的頻道
        IntentFilter intentFilter = new IntentFilter(channel);
        // 註冊廣播接收器
        // 如果是 Android 13 以上的版本，則需要加上 RECEIVER_EXPORTED
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, intentFilter, RECEIVER_EXPORTED);
        } else {
            registerReceiver(receiver, intentFilter);
        }
        // 建立 Intent 物件，使其夾帶頻道資料，並啟動 MyService 服務
        Intent i = new Intent(this, MyService.class);
        i.putExtra("channel", channel);
        startService(i);
    }
}
