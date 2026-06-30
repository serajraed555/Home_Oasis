package com.example.homeoasis


import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import androidx.viewpager2.widget.ViewPager2
import me.relex.circleindicator.CircleIndicator3
import android.content.Intent
class Home : AppCompatActivity() {
    private var titlesList = mutableListOf<String>()
    private var descList = mutableListOf<String>()
    private var imagesList = mutableListOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val view_pager2 = findViewById<ViewPager2>(R.id.view_pager2)
        val indicator = findViewById<CircleIndicator3>(R.id.indicator)
        val nextButton = findViewById<Button>(R.id.next)

        postToList()
        view_pager2.adapter = ViewPagerAdapter(titlesList, descList, imagesList)
        view_pager2.orientation = ViewPager2.ORIENTATION_HORIZONTAL

        indicator.setViewPager(view_pager2)
        nextButton.setOnClickListener {
            val current = view_pager2.currentItem
            if (current < 2) {
                view_pager2.setCurrentItem(current + 1, true)
            } else {
                val intent = Intent(this, MainActivity::class.java)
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

        for (i in 1..3) {
            if (i == 1) {
                addToList(
                    getResources().getString(R.string.a1),
                    getResources().getString(R.string.a2),
                    R.drawable.pot1
                )
            } else if (i == 2) {
                addToList(
                    getResources().getString(R.string.a3),
                    getResources().getString(R.string.a4),
                    R.drawable.pot3
                )
            } else if (i == 3) {
                addToList(
                    getResources().getString(R.string.a1),
                    getResources().getString(R.string.a2),
                    R.drawable.pot2
                )
            }


        }

    }
}
