package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.databinding.ActivityMainBinding
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class MainActivity : AppCompatActivity() {

    // ad banner
    private var adView: AdView? = null

    // ad full screen
    private var interstitialAd: InterstitialAd? = null

    // ad RewardedAd
    private var rewardedAd: RewardedAd? = null
    private val TAG = "RewardedAd"

    // ad native
    private var currentNativeAd: NativeAd? = null
    private var binding: ActivityMainBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // KHỞI TẠO ADS SDK TRÊN MAIN THREAD, GỌI SỚM
        MobileAds.initialize(this@MainActivity) { initializationStatus ->
            Log.d("AdMobDebug", "MobileAds initialized: $initializationStatus")
            // Sau khi init xong -> preload Interstitial ngay
            loadInterstitialAd()
        }

        // Optional: Force test mode cho mọi request (giúp test ads ổn định hơn)
        val testDeviceIds = listOf(AdRequest.DEVICE_ID_EMULATOR) // thêm device thật nếu cần
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setTestDeviceIds(testDeviceIds)
                .build()
        )

        binding?.adsmod?.setOnClickListener {
            loadAdmod()  // Anchored Adaptive
        }

        binding?.adsmodIASB?.setOnClickListener {
            loadAdmodIASB()  // Inline Adaptive
        }

        binding?.adsmodUCB?.setOnClickListener {
            loadAdmodUCB()  // Collapsible
        }

        binding?.btnShowInterstitialAd?.setOnClickListener {
            showInterstitialOnButtonClick()
        }

        binding?.btnShowRewarded?.setOnClickListener {
            showRewardedAd()
        }

        binding?.btnShowNativeAd?.setOnClickListener {
            loadAndShowNativeAd()
        }

        // Load banner mặc định
        loadAdmod()

        // Preload Interstitial ngay (đã gọi trong init callback, nhưng gọi thêm cho chắc)
        loadInterstitialAd()


        loadRewardedAd()
    }

    private fun loadInterstitialAd() {
        if (interstitialAd != null) return // tránh load duplicate

        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this@MainActivity,
            "ca-app-pub-3940256099942544/1033173712", // test Interstitial
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Log.d("AdMobDebug", "Interstitial loaded successfully!")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                    Log.e("AdMobDebug", "Interstitial failed to load: ${error.message} (Code: ${error.code})")
                    // Code 3 = no fill (thường tạm thời), Code 0/1 = internal/network error
                }
            }
        )
    }

    fun showInterstitialOnButtonClick() {
        interstitialAd?.let { ad ->
            Log.d("AdMobDebug", "Trying to show Interstitial...")
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d("AdMobDebug", "Interstitial dismissed")
                    interstitialAd = null
                    loadInterstitialAd() // preload mới ngay lập tức
                    // Thêm logic app nếu cần (next screen, etc.)
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e("AdMobDebug", "Failed to show Interstitial: ${error.message} (Code: ${error.code})")
                    interstitialAd = null
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d("AdMobDebug", "Interstitial showed full screen")
                }

                override fun onAdImpression() {
                    Log.d("AdMobDebug", "Interstitial impression recorded")
                }
            }
            ad.show(this@MainActivity)
        } ?: run {
            Log.w("AdMobDebug", "Interstitial not ready yet -> loading now...")
            loadInterstitialAd()
            // Optional: Toast.makeText(this, "Quảng cáo đang tải, thử lại sau vài giây", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadRewardedAd() {
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            this,
            "ca-app-pub-3940256099942544/5224354917",  // ← thay bằng Ad unit ID thật khi release
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Ad failed to load: ${adError.message}")
                    rewardedAd = null
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "Ad was loaded.")
                    rewardedAd = ad
                }
            }
        )
    }

    private fun showRewardedAd() {
        rewardedAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    // Quảng cáo đóng → load lại quảng cáo mới
                    rewardedAd = null
                    loadRewardedAd()
                }

                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                    Log.d(TAG, "Ad failed to show: ${adError.message}")
                    rewardedAd = null
                    loadRewardedAd()
                }

                override fun onAdShowedFullScreenContent() {
                    // Quảng cáo đang hiển thị
                }
            }

            // Hiển thị quảng cáo và xử lý thưởng
            ad.show(this) { rewardItem ->
                // Người dùng xem hết → nhận thưởng
                val rewardAmount = rewardItem.amount
                val rewardType = rewardItem.type
                Toast.makeText(this, "Nhận thưởng: $rewardAmount $rewardType", Toast.LENGTH_SHORT).show()

                // Thực hiện logic thưởng ở đây, ví dụ:
                // coin += rewardAmount.toInt()
                // update UI...
            }
        } ?: run {
            Toast.makeText(this, "Quảng cáo chưa sẵn sàng, thử lại sau vài giây", Toast.LENGTH_SHORT).show()
            loadRewardedAd()  // thử load lại nếu chưa có
        }
    }

    private fun loadAndShowNativeAd() {
        // Xóa ad cũ nếu đang có
        currentNativeAd?.destroy()
        binding?.nativeAdContainer?.removeAllViews()
        binding?.nativeAdContainer?.visibility = View.VISIBLE

        val adLoader = AdLoader.Builder(this, "ca-app-pub-3940256099942544/2247696110") // Test ID Native Advanced
            .forNativeAd { nativeAd ->
                currentNativeAd = nativeAd

                // Inflate layout native
                val adView = layoutInflater.inflate(R.layout.native_ad_layout, null) as NativeAdView

                // Bind dữ liệu vào view
                populateUnifiedNativeAdView(nativeAd, adView)

                // Thêm vào container
                binding?.nativeAdContainer?.addView(adView)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e("NativeAd", "Load failed: ${error.message} (Code: ${error.code})")
                    binding?.nativeAdContainer?.visibility = View.GONE
                    // Optional: Toast.makeText(this@MainActivity, "Không tải được native ad", Toast.LENGTH_SHORT).show()
                }

                override fun onAdImpression() {
                    Log.d("NativeAd", "Ad impression recorded")
                }
            })
            .build()

        val adRequest = AdRequest.Builder().build()
        adLoader.loadAd(adRequest)
    }

    private fun populateUnifiedNativeAdView(nativeAd: NativeAd, adView: NativeAdView) {
        // Headline
        adView.headlineView = adView.findViewById(R.id.ad_headline)
        (adView.headlineView as? TextView)?.text = nativeAd.headline

        // Body
        adView.bodyView = adView.findViewById(R.id.ad_body)
        (adView.bodyView as? TextView)?.text = nativeAd.body ?: ""
        adView.bodyView?.visibility = if (nativeAd.body.isNullOrEmpty()) View.GONE else View.VISIBLE

        // Call to action
        adView.callToActionView = adView.findViewById(R.id.ad_call_to_action)
        (adView.callToActionView as? Button)?.text = nativeAd.callToAction

        // Icon
        adView.iconView = adView.findViewById(R.id.ad_app_icon)
        if (nativeAd.icon != null) {
            (adView.iconView as? ImageView)?.setImageDrawable(nativeAd.icon?.drawable)
            adView.iconView?.visibility = View.VISIBLE
        } else {
            adView.iconView?.visibility = View.GONE
        }

        // Media (ảnh/video)
        adView.mediaView = adView.findViewById(R.id.ad_media)

        // Advertiser
        adView.advertiserView = adView.findViewById(R.id.ad_advertiser)
        (adView.advertiserView as? TextView)?.text = nativeAd.advertiser
        adView.advertiserView?.visibility = if (nativeAd.advertiser.isNullOrEmpty()) View.GONE else View.VISIBLE

        // Quan trọng: Gắn native ad vào view để xử lý click
        adView.setNativeAd(nativeAd)
    }

    // Phần banner giữ nguyên, không sửa
    private fun loadAdmod() {
        destroyCurrentAd()
        adView = AdView(this)
        val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, 360)
        adView?.adUnitId = "ca-app-pub-3940256099942544/9214589741"  // TEST Adaptive Banner
        adView?.setAdSize(adSize)
        binding?.adContainer?.addView(adView)
        val adRequest = AdRequest.Builder().build()
        adView?.loadAd(adRequest)
    }

    private fun loadAdmodIASB() {
        destroyCurrentAd()
        adView = AdView(this)
        val displayMetrics = resources.displayMetrics
        val adWidthPixels = displayMetrics.widthPixels.toFloat()
        val density = displayMetrics.density
        val adWidth = (adWidthPixels / density).toInt()
        val adSize = AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(this, adWidth)
        adView?.adUnitId = "ca-app-pub-3940256099942544/9214589741"
        adView?.setAdSize(adSize)
        binding?.adContainer?.addView(adView)
        val adRequest = AdRequest.Builder().build()
        adView?.loadAd(adRequest)
    }

    private fun loadAdmodUCB() {
        destroyCurrentAd()
        adView = AdView(this)
        val adSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, 360)
        adView?.adUnitId = "ca-app-pub-3940256099942544/9214589741"
        adView?.setAdSize(adSize)
        val extras = Bundle()
        extras.putString("collapsible", "bottom")
        val adRequest = AdRequest.Builder()
            .addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            .build()
        binding?.adContainer?.addView(adView)
        adView?.loadAd(adRequest)
    }

    private fun destroyCurrentAd() {
        adView?.destroy()
        binding?.adContainer?.removeAllViews()
        adView = null
    }

    override fun onPause() {
        adView?.pause()
        super.onPause()
    }

    override fun onResume() {
        adView?.resume()
        super.onResume()
    }

    override fun onDestroy() {
        destroyCurrentAd()
        binding = null
        interstitialAd = null // clear ref
        currentNativeAd?.destroy()
        super.onDestroy()
    }
}