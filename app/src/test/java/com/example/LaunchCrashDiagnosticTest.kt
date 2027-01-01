package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.data.api.B2bLeadItem
import com.example.data.api.LocationPingRecord
import com.example.data.api.MeResponse
import com.example.data.api.SafeMoshiFactory
import com.example.data.api.UserProfile
import com.example.data.local.SessionStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.test.core.app.ApplicationProvider
import android.app.Application

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaunchCrashDiagnosticTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `launch MainActivity and wait for idle`() {
        composeTestRule.waitForIdle()
        Thread.sleep(300)
        composeTestRule.waitForIdle()
    }

    @Test
    fun `parse UserProfile and MeResponse with SafeMoshiFactory`() {
        val moshi = SafeMoshiFactory.build()
        val meAdapter = moshi.adapter(MeResponse::class.java).lenient()
        val raw = """
            {
              "success": true,
              "user": {
                "id": "42",
                "user_code": "ML-DLR-001",
                "full_name": "Test User",
                "email": "test@example.com",
                "phone": "9876543210",
                "role": "Dealer",
                "parent_distributor_id": null,
                "blood_group": null,
                "dob": null,
                "profile_photo_url": null,
                "latitude": null,
                "longitude": null,
                "last_seen_at": null
              }
            }
        """.trimIndent()
        val parsed = meAdapter.fromJson(raw)
        requireNotNull(parsed)
        requireNotNull(parsed.user)

        val leadAdapter = moshi.adapter(B2bLeadItem::class.java).lenient()
        val leadRaw = """{"id": 1, "deal_amount": null, "routing_label": null, "company_name": null, "notes": null}"""
        val parsedLead = leadAdapter.fromJson(leadRaw)
        requireNotNull(parsedLead)

        val pingAdapter = moshi.adapter(LocationPingRecord::class.java).lenient()
        val pingRaw = """{"id": 1, "latitude": null, "longitude": null, "last_seen_at": null}"""
        val parsedPing = pingAdapter.fromJson(pingRaw)
        requireNotNull(parsedPing)
    }

    @Test
    fun `sessionStore reads and writes cleanly`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = SessionStore(app)
        val initial = store.sessionFlow.first()
        requireNotNull(initial)
        store.setAppLanguage("hi")
        val hi = store.sessionFlow.first()
        require(hi.appLanguage == "hi")
        store.saveSession("tok_123", "2028-01-01", UserProfile(id = 7, fullName = "Demo", email = "demo@x.com"))
        val saved = store.sessionFlow.first()
        require(saved.token == "tok_123")
    }
}
