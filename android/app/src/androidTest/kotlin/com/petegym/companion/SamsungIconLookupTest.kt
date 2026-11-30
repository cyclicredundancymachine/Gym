package com.petegym.companion

import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Diagnostic of the activity-icon API used by Samsung's edge task switcher. */
@RunWith(AndroidJUnit4::class)
class SamsungIconLookupTest {
    @Test fun recordInstalledActivityAndSamsungTrayArtwork() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = context.packageManager
        val component = ComponentName(context, MainActivity::class.java)
        val folder = File(context.cacheDir, "icon-diagnostic").apply { mkdirs() }
        val results = mutableListOf<String>()
        fun record(name: String, icon: Drawable) {
            val bitmap = Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888)
            icon.setBounds(0,0,192,192)
            icon.draw(Canvas(bitmap))
            File(folder,"$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
            results.add("$name=${icon.javaClass.name}")
        }
        record("application",pm.getApplicationIcon(context.packageName))
        record("activity",pm.getActivityIcon(component))
        record("default",pm.defaultActivityIcon)
        try {
            val method = PackageManager::class.java.getMethod("semGetActivityIconForIconTray",ComponentName::class.java,Int::class.javaPrimitiveType)
            record("samsung-tray",method.invoke(pm,component,1) as Drawable)
        } catch (error: ReflectiveOperationException) {
            results.add("samsung-tray-unavailable=${error.javaClass.name}: ${error.message}")
        }
        File(folder,"results.txt").writeText(results.joinToString("\n"))
    }
}
