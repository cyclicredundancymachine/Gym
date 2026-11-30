package com.petegym.companion

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.petegym.companion.ai.buildPlanningRequest
import com.petegym.companion.core.WorkoutPlanning
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlanningRequestTest {
    @Test fun planningUsesTextOnlyNonStoredStructuredRequest() {
        val body = buildPlanningRequest("test-model", "Synthetic workout request", WorkoutPlanning.schema)
        assertFalse(body.getValue("store").jsonPrimitive.boolean)
        assertTrue(body.getValue("stream").jsonPrimitive.boolean)
        assertEquals("workout_proposal", body.getValue("text").jsonObject.getValue("format").jsonObject.getValue("name").jsonPrimitive.content)
        val content = body.getValue("input").jsonArray.single().jsonObject.getValue("content").jsonArray
        assertEquals(1, content.size); assertEquals("input_text", content.single().jsonObject.getValue("type").jsonPrimitive.content)
    }
}
