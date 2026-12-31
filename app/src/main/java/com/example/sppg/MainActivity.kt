package com.example.sppg

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.sppg.session.SessionManager

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — GERBANG SESI HANYA 14 BARIS!
 * ========================================================================================
 * KENAPA tidak memanggil setContentView(R.layout.activity_main)?
 * Karena MainActivity hanya mengecek token lalu langsung pindah layar & finish() dalam 1 ms!
 * Tidak perlu membuat/inflate layout activity_main.xml saat lomba.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = if (SessionManager(this).isLoggedIn()) DashboardActivity::class.java else LoginActivity::class.java
        startActivity(Intent(this, target))
        finish()
    }
}
