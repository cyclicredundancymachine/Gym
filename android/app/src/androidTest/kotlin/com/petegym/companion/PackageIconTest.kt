package com.petegym.companion

import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PackageIconTest {
    @Test fun packageConsumersReceiveRasterArtworkAndLauncherKeepsAdaptiveIcon() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val pm = context.packageManager
        val app = pm.getApplicationInfo(context.packageName, 0)
        assertTrue(app.icon in setOf(R.mipmap.ic_app, R.mipmap.ic_app_round))
        assertTrue(pm.getApplicationIcon(app) is BitmapDrawable)
        val activity = pm.getActivityInfo(ComponentName(context, MainActivity::class.java), 0)
        assertEquals(R.mipmap.ic_launcher, activity.icon)
        assertTrue(activity.loadIcon(pm) is AdaptiveIconDrawable)
        val bitmap = (pm.getApplicationIcon(app) as BitmapDrawable).bitmap
        val colors = mutableSetOf<Int>()
        var mint = 0
        var electricBlue = 0
        for (y in 0 until bitmap.height) for (x in 0 until bitmap.width) {
            val pixel = bitmap.getPixel(x,y)
            colors.add(pixel)
            if (Color.alpha(pixel) > 200) {
                if (Color.green(pixel) > 210 && Color.red(pixel) > 70 && Color.blue(pixel) in 140..245) mint++
                if (Color.blue(pixel) > 180 && Color.red(pixel) < 80 && Color.green(pixel) < 210) electricBlue++
            }
        }
        assertTrue("Custom package artwork must contain multiple colors", colors.size > 20)
        assertTrue("Package icon must use predominantly mint artwork, not stale electric blue", mint > electricBlue && mint > bitmap.width * bitmap.height / 20)
    }
}
