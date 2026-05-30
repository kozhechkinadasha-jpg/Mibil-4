package com.example.kozhechkinadariaandreevna

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

interface FragmentHost {
    fun openInfoFragment()
}

class MainActivity : AppCompatActivity(), FragmentHost {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    override fun openInfoFragment() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, InfoFragment())
            .addToBackStack(null)
            .commit()
    }
}
