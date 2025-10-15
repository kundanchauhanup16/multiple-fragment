package com.example.sharedpreference

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    lateinit var nameEDT: EditText
    lateinit var submit: Button
    lateinit var result: TextView
    lateinit var first: TextView
    lateinit var second: TextView
    lateinit var third: TextView
    lateinit var main: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nameEDT = findViewById(R.id.nameEDT)
        submit = findViewById(R.id.submit)
        result = findViewById(R.id.result)
        first = findViewById(R.id.first)
        second = findViewById(R.id.second)
        third = findViewById(R.id.third)
        main = findViewById(R.id.main)

        // 🔹 Using coroutine for background data saving
        submit.setOnClickListener {
            val name: String = nameEDT.text.toString()

            lifecycleScope.launch(Dispatchers.IO) {
                val sharedPreferences = getSharedPreferences("kundan", MODE_PRIVATE)
                val editor = sharedPreferences.edit()
                editor.putString("name", name)
                editor.apply()

                // Simulate delay for demo
                delay(500)

                // Switch back to Main thread for UI updates
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@MainActivity,
                        "Data saved successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    result.text = name
                }
            }
        }

        // 🔹 Loading data using coroutine
        lifecycleScope.launch(Dispatchers.IO) {
            val sharedPreferences = getSharedPreferences("kundan", MODE_PRIVATE)
            val store = sharedPreferences.getString("name", "No name found")
            withContext(Dispatchers.Main) {
                result.text = store
            }
        }

        // 🔹 Fragments click listeners
        first.setOnClickListener {
            lifecycleScope.launch {
                delay(200) // optional small delay for effect
                loadFrag(FirstFragment())
            }
        }

        second.setOnClickListener {
            lifecycleScope.launch {
                loadFrag(SecondFragment())
            }
        }

        third.setOnClickListener {
            lifecycleScope.launch {
                loadFrag(ThirdFragment())
            }
        }
    }

    fun loadFrag(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.main, fragment)
        transaction.commit()
    }
}
