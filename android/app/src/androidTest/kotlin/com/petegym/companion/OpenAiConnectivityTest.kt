package com.petegym.companion.ai

import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith

/** Public GETs only. No account storage, tokens, codes, client registration or inference. */
@RunWith(AndroidJUnit4::class)
class OpenAiConnectivityTest {
    @Test fun publicIdentityEndpoints() {
        val cancellation = RequestCancellation(90_000)
        try {
            val result = PublicConnectivity.check(InstrumentationRegistry.getInstrumentation().targetContext, cancellation)
            InstrumentationRegistry.getInstrumentation().sendStatus(0, Bundle().apply {
                putString("stream", "\nPUBLIC_CONNECTIVITY: $result\n")
            })
        } finally { cancellation.finish() }
    }
}
