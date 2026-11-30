package com.petegym.companion

import android.app.Application

/** One app-owned state/writer for both the Activity and native rest service. */
class GymApplication : Application() {
    val controller: GymController by lazy { GymController(this) }
}
