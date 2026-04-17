package com.example.iestpffaacompras

import android.app.Application
import com.example.iestpffaacompras.data.AppDatabase
import com.example.iestpffaacompras.data.ComprasRepository

class ComprasApplication : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { ComprasRepository(database) }
}
