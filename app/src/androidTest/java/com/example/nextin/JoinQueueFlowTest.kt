package com.example.nextin

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.nextin.data.model.QueueStatus
import com.example.nextin.data.repository.LocalQueueRepository
import com.example.nextin.data.sample.SampleBusinessData
import com.example.nextin.ui.customer.JoinQueueScreen
import com.example.nextin.ui.theme.NextInTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class JoinQueueFlowTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun enteringNameAndPartySizeCreatesWaitingEntry() {
        val business = SampleBusinessData.businesses
            .first { it.id == "olive-ember" }
            .copy(queueOpen = true)
        val repository = LocalQueueRepository(listOf(business))

        compose.setContent {
            NextInTheme {
                JoinQueueScreen(
                    business = business,
                    estimatedWaitMinutes = null,
                    waitingCount = 0,
                    savedName = "",
                    hasActiveEntry = false,
                    busy = false,
                    error = null,
                    onJoin = { name, size ->
                        repository.join(business.id, "test-customer", name, size)
                    },
                    onMyQueue = {},
                    onBack = {}
                )
            }
        }

        // Match the button because the title also says "Join queue".
        val joinButton = compose.onNode(hasText("Join queue") and hasClickAction())
        joinButton.assertIsNotEnabled()

        compose.onNode(hasSetTextAction())
            .performScrollTo()
            .performTextInput("Alex")

        compose.onNodeWithContentDescription("2 people")
            .performScrollTo()
            .performClick()

        joinButton.performScrollTo().performClick()

        compose.runOnIdle {
            val entry = repository.state.value.entries.single()
            assertEquals(business.id, entry.businessId)
            assertEquals("Alex", entry.name)
            assertEquals(2, entry.partySize)
            assertEquals(QueueStatus.WAITING, entry.status)
        }
    }
}