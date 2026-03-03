package com.example.myapplication

import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class IABActivity : AppCompatActivity() {

    private var adView: AdView ? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iabactivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        MobileAds.initialize(this) {}

        adView = AdView(this)

        // Tính adWidth (full width màn hình - margin nếu có)
        val displayMetrics = resources.displayMetrics
        val adWidthPixels = displayMetrics.widthPixels.toFloat()
        val density = displayMetrics.density
        val adWidth = (adWidthPixels / density).toInt()  // Hoặc hardcode 320-360 nếu muốn

        // Inline Adaptive: Height biến thiên, lớn hơn anchored
        val adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(this, adWidth)
        // Nếu muốn giới hạn max height (ví dụ 300dp để tránh quá to):
        // val adSize = AdSize.getInlineAdaptiveBannerAdSize(adWidth, 300)

        adView?.adUnitId = "ca-app-pub-3940256099942544/9214589741"  // Test Inline Adaptive
        adView?.setAdSize(adSize)

        findViewById<FrameLayout>(R.id.ad_container).addView(adView)

        val adRequest = AdRequest.Builder().build()
        adView?.loadAd(adRequest)

    }

    // Lifecycle giống trước
    override fun onPause() {
        adView?.pause()
        super.onPause()
    }

    override fun onResume() {
        adView?.resume()
        super.onResume()
    }

    override fun onDestroy() {
        adView?.destroy()
        adView = null
        super.onDestroy()
    }
}