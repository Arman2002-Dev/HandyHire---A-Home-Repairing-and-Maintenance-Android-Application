package com.example.handyhire;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {


    private ImageView appLog;
    private View topV1, topV2, topV3;
    private View bottomV1, bottomV2, bottomV3;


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


        View decoreView = getWindow().getDecorView();
        decoreView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
        | View.SYSTEM_UI_FLAG_IMMERSIVE);


        appLog = findViewById(R.id.logo);

        topV1 = findViewById(R.id.topView1);
        topV2 = findViewById(R.id.topView2);
        topV3 = findViewById(R.id.topView3);

        bottomV1 = findViewById(R.id.bottomView1);
        bottomV2 = findViewById(R.id.bottomView2);
        bottomV3 = findViewById(R.id.bottomView3);

        Animation logoAnimation = AnimationUtils.loadAnimation(MainActivity.this,R.anim.zoom_animation_file);

        Animation topAnimation1 = AnimationUtils.loadAnimation(MainActivity.this, R.anim.top_view_animation);
        Animation topAnimation2 = AnimationUtils.loadAnimation(MainActivity.this, R.anim.top_view_animation);
        Animation topAnimation3 = AnimationUtils.loadAnimation(MainActivity.this, R.anim.top_view_animation);

        Animation bottomAnimation1 = AnimationUtils.loadAnimation(MainActivity.this, R.anim.bottom_view_animation);
        Animation bottomAnimation2 = AnimationUtils.loadAnimation(MainActivity.this, R.anim.bottom_view_animation);
        Animation bottomAnimation3 = AnimationUtils.loadAnimation(MainActivity.this, R.anim.bottom_view_animation);

        topV1.startAnimation(topAnimation1);
        bottomV1.startAnimation(bottomAnimation1);

        topAnimation1.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {

                topV2.setVisibility(View.VISIBLE);
                bottomV2.setVisibility(View.VISIBLE);

                topV2.startAnimation(topAnimation2);
                bottomV2.startAnimation(bottomAnimation2);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        topAnimation2.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                topV3.setVisibility(View.VISIBLE);
                bottomV3.setVisibility(View.VISIBLE);

                topV3.startAnimation(topAnimation3);
                bottomV3.startAnimation(bottomAnimation3);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        topAnimation3.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                appLog.setVisibility(View.VISIBLE);
                appLog.startAnimation(logoAnimation);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });

        logoAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                startActivity(new Intent(getApplicationContext(), Login.class));
                finish();
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
    }
}