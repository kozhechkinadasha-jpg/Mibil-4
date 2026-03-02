package com.example.fominapolinaalekseevna

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SecondActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val fioTextView = findViewById<TextView?>(R.id.fioTextView)
        val groupTextView = findViewById<TextView?>(R.id.groupTextView)
        val ageTextView = findViewById<TextView?>(R.id.ageTextView)
        val markTextView = findViewById<TextView?>(R.id.markTextView)

        val arguments = getIntent().getExtras()
        val fio: String? = arguments!!.get("fio").toString()
        val group: String? = arguments!!.get("group").toString()
        val age: String? = arguments!!.get("age").toString()
        val mark: String? = arguments!!.get("mark").toString()

        fioTextView.setText(fio)
        groupTextView.setText(group)
        ageTextView.setText(age)
        markTextView.setText(mark)
    }
}