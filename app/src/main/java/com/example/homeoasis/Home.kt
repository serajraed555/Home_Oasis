package com.example.homeoasis

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import me.relex.circleindicator.CircleIndicator3

class Home : AppCompatActivity() {
    private var titlesList = mutableListOf<String>()
    private var descList = mutableListOf<String>()
    private var imagesList = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        val viewPager2 = findViewById<ViewPager2>(R.id.view_pager_onboarding)
        val indicator = findViewById<CircleIndicator3>(R.id.indicator_onboarding)
        val nextButton = findViewById<Button>(R.id.btn_next_onboarding)

        postToList()
        
        viewPager2.adapter = ViewPagerAdapter(titlesList, descList, imagesList)
        viewPager2.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        indicator.setViewPager(viewPager2)

        // إضافة تأثير حركي أنيق عند التنقل
        viewPager2.setPageTransformer { page, position ->
            page.apply {
                val r = 1 - Math.abs(position)
                page.scaleY = 0.85f + r * 0.15f
                page.alpha = 0.5f + r * 0.5f
            }
        }

        // مراقبة تغيير الصفحة لتحديث نص الزر
        viewPager2.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == titlesList.size - 1) {
                    nextButton.text = "ابدأ الآن"
                } else {
                    nextButton.text = "التالي"
                }
            }
        })

        nextButton.setOnClickListener {
            val current = viewPager2.currentItem
            if (current < titlesList.size - 1) {
                viewPager2.setCurrentItem(current + 1, true)
            } else {
                // الانتقال لواجهة الرئيسية بعد الانتهاء
                val intent = Intent(this, HomeDashboard::class.java)
                startActivity(intent)
                finish()
            }
        }
    }

    private fun addToList(title: String, description: String, image: Int) {
        titlesList.add(title)
        descList.add(description)
        imagesList.add(image)
    }

    private fun postToList() {
        addToList(
            getString(R.string.a1),
            getString(R.string.a2),
            R.drawable.pot1
        )
        addToList(
            getString(R.string.a3),
            getString(R.string.a4),
            R.drawable.pot3
        )
        addToList(
            getString(R.string.a5),
            getString(R.string.a6),
            R.drawable.pot2
        )
    }
}
