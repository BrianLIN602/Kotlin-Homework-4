package com.example.lab14;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

// 實作 OnMapReadyCallback
public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length > 0 && requestCode == 0) {
            // 檢查是否所有權限都已經被允許
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                // 重新讀取地圖
                loadMap();
            } else {
                // 結束應用程式
                finish();
            }
        }
    }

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
        // 讀取地圖
        loadMap();
    }

    // 實作 onMapReady，當地圖準備好時會呼叫此方法
    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        // 是否允許精確位置權限
        boolean isAccessFineLocationGranted =
                ActivityCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;
        // 是否允許粗略位置權限
        boolean isAccessCoarseLocationGranted =
                ActivityCompat.checkSelfPermission(
                        this, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (isAccessFineLocationGranted && isAccessCoarseLocationGranted) {
            // 顯示目前位置與目前位置的按鈕
            map.setMyLocationEnabled(true);
            // 加入標記
            MarkerOptions marker = new MarkerOptions();
            marker.position(new LatLng(25.033611, 121.565000));
            marker.title("台北101");
            marker.draggable(true);
            map.addMarker(marker);

            marker.position(new LatLng(25.047924, 121.517081));
            marker.title("台北車站");
            marker.draggable(true);
            map.addMarker(marker);

            // 繪製線段
            PolylineOptions polylineOpt = new PolylineOptions();
            polylineOpt.add(new LatLng(25.033611, 121.565000));
            polylineOpt.add(new LatLng(25.032435, 121.534905));
            polylineOpt.add(new LatLng(25.047924, 121.517081));
            polylineOpt.color(Color.BLUE);
            Polyline polyline = map.addPolyline(polylineOpt);
            polyline.setWidth(10f);

            // 移動視角
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(25.035, 121.54), 13f));
        } else {
            // 請求權限
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 0
            );
        }
    }

    // 讀取地圖
    private void loadMap() {
        // 取得 SupportMapFragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        // 使用非同步的方式取得地圖
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }
}
