package com.example.dejeku
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.dejeku.adapter.OnBoardingAdapter
import com.example.dejeku.databinding.ActivityOnBoardingBinding
import com.example.dejeku.model.OnBoardingItem
import com.google.android.material.tabs.TabLayoutMediator

class OnBoardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnBoardingBinding

    private lateinit var adapter: OnBoardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        binding = ActivityOnBoardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()

        setupButton()
    }

    private fun setupViewPager() {

        val items = listOf(

            OnBoardingItem(
                R.drawable.img_dry,
                "Dry Skin",
                "Kulit kering memiliki produksi minyak yang rendah sehingga mudah terasa kasar dan membutuhkan pelembap."
            ),

            OnBoardingItem(
                R.drawable.img_normal,
                "Normal Skin",
                "Kulit normal memiliki keseimbangan minyak dan kelembapan sehingga tampak sehat dan tidak mudah bermasalah."
            ),

            OnBoardingItem(
                R.drawable.img_oil,
                "Oily Skin",
                "Kulit berminyak menghasilkan sebum lebih banyak sehingga wajah tampak mengilap dan mudah berjerawat."
            )

        )

        adapter = OnBoardingAdapter(items)

        binding.viewPager.adapter = adapter

        TabLayoutMediator(
            binding.tabIndicator,
            binding.viewPager
        ) { _, _ ->

        }.attach()
    }

    private fun setupButton() {

        binding.btnSkip.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    MainActivity::class.java
                )
            )

            finish()
        }

        binding.btnNext.setOnClickListener {

            if (binding.viewPager.currentItem < adapter.itemCount - 1) {

                binding.viewPager.currentItem += 1

            } else {

                startActivity(
                    Intent(
                        this,
                        MainActivity::class.java
                    )
                )

                finish()
            }

        }

        binding.viewPager.registerOnPageChangeCallback(

            object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {

                override fun onPageSelected(position: Int) {

                    super.onPageSelected(position)

                    if (position == adapter.itemCount - 1) {

                        binding.btnNext.text = "Mulai"

                    } else {

                        binding.btnNext.text = "Next"

                    }

                }

            }

        )

    }

}