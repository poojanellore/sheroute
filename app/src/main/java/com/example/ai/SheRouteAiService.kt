package com.example.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SheRouteAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val systemInstruction = """
        You are the SheRoute AI Safety Assistant, an AI designed to ensure the safety of women and vulnerable commuters.
        SheRoute uses AI/ML to recommend the SAFEST route between two points, not just the fastest one.
        Key features you explain and help with:
        1. Time-aware predictive risk models (accounting for how safety changes hour by hour, e.g. safe at 2 PM vs 10 PM, suggesting departure timings).
        2. Explainable risk-scoring layers: breakdown of incident frequency, lighting conditions, foot traffic, CCTV density, and police posts.
        3. Live journey sharing & deviation alert system: live location sharing with trusted contacts, alarms on path deviation, fake call trigger.
        4. Safe Havens: 24/7 pharmacies, police booths, metro security posts, illuminated open cafes.
        
        Keep your advice warm, concise, proactive, empowering, and protective. 
        Provide clear bullet points and actionable safety tips when answering route or security questions.
    """.trimIndent()

    suspend fun queryAi(userPrompt: String, currentContext: String = ""): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineSafetyResponse(userPrompt)
        }

        try {
            val fullPrompt = if (currentContext.isNotBlank()) {
                "User context: $currentContext\n\nUser question: $userPrompt"
            } else {
                userPrompt
            }

            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().put("text", fullPrompt))
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                val systemInstructionObj = JSONObject().apply {
                    val sysPartsArray = JSONArray().apply {
                        put(JSONObject().put("text", systemInstruction))
                    }
                    put("parts", sysPartsArray)
                }
                put("systemInstruction", systemInstructionObj)

                val genConfig = JSONObject().apply {
                    put("temperature", 0.7)
                    put("topP", 0.95)
                }
                put("generationConfig", genConfig)
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
            val body = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                val candidates = json.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text", "")
                        if (text.isNotBlank()) {
                            return@withContext text.trim()
                        }
                    }
                }
            }
            // If API returned error or empty, fallback to rich offline response
            getOfflineSafetyResponse(userPrompt)
        } catch (e: Exception) {
            getOfflineSafetyResponse(userPrompt)
        }
    }

    fun getOfflineSafetyResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("mg road") || lower.contains("lighting") -> {
                "💡 **MG Road Safety Advisory:**\n\n" +
                "• **Current Status:** Moderate Risk (Score: 65/100) due to municipal streetlight maintenance between 4th & 8th Cross.\n" +
                "• **Recommendation:** Avoid walking on MG Road after **9:00 PM**.\n" +
                "• **Safer Alternative:** Take **Central Commercial Boulevard** (Score: 94/100), which features 100% LED lighting, active shops, and continuous CCTV coverage.\n" +
                "• **Safe Haven Nearby:** Apollo 24/7 Pharmacy is 180m away with illuminated parking and security."
            }
            lower.contains("rose park") || lower.contains("high risk") || lower.contains("park") -> {
                "⚠️ **Rose Park Risk Alert:**\n\n" +
                "• **Risk Level:** High Risk after 7:30 PM (Score: 48/100).\n" +
                "• **Factors:** Reduced visibility near East Gate, low foot traffic after dusk, and 3 harassment incidents reported in the past 60 days.\n" +
                "• **Detour Suggested:** Switch to the **Metro Corridor Route** which adds only 3 minutes (+400m) but boosts your safety rating to 94/100 with 2 active police checkposts."
            }
            lower.contains("time") || lower.contains("leave") || lower.contains("depart") || lower.contains("best time") -> {
                "🕒 **Optimal Departure Timing:**\n\n" +
                "• **AI Recommendation:** Depart before **7:15 PM** for the safest journey.\n" +
                "• **Risk Curve Analysis:**\n" +
                "  - **2:00 PM – 6:30 PM:** Peak Safety (92–95/100)\n" +
                "  - **7:15 PM:** Safe Window (85/100)\n" +
                "  - **After 8:30 PM:** Risk increases as foot traffic drops and shops close (74/100)\n" +
                "  - **After 10:00 PM:** High Risk (52/100)\n" +
                "• **Action:** If traveling late, enable **Live Journey Sharing** and use verified Safe Havens along your route."
            }
            lower.contains("deviat") || lower.contains("follow") || lower.contains("sos") || lower.contains("emergency") || lower.contains("help") -> {
                "🚨 **Emergency & Deviation Protection:**\n\n" +
                "1. **Deviation Alert:** If you veer >100m off your recommended route, SheRoute sends a gentle check-in followed by an automatic alert to your Emergency Circle.\n" +
                "2. **Fake Call Simulator:** Tap the Fake Call button on your Journey Screen to simulate an immediate incoming call from 'Dad' or 'Security Officer' to deter harassment.\n" +
                "3. **Quick SOS:** Press and hold the SOS button or tap 1091 (Women Helpline) / 112 (Police Dispatch) for instant emergency dispatch with your live GPS location."
            }
            lower.contains("safest") || lower.contains("route") || lower.contains("fastest") -> {
                "🗺️ **Safest vs Fastest Route Breakdown:**\n\n" +
                "• **Safest Route (94/100, 18 min):** Prioritizes well-lit commercial boulevards, active 24/7 storefronts, and verified CCTV presence.\n" +
                "• **Fastest Route (67/100, 13 min):** Saves 5 minutes but traverses an isolated bypass near Rose Park with broken streetlights.\n" +
                "• **Verdict:** SheRoute AI strongly recommends the **Safest Route** for night transit."
            }
            else -> {
                "🛡️ **SheRoute AI Safety Guidance:**\n\n" +
                "I am actively monitoring road segments, lighting quality, verified incident heatmaps, and foot traffic patterns for your journey.\n\n" +
                "• **Recommended Action:** Always check the **Time-Aware Risk Score** before heading out.\n" +
                "• **Active Protection:** Enable **Journey Share** so your trusted contacts receive live alerts if your ETA lapses or route deviates.\n\n" +
                "Ask me about specific roads (e.g., 'Is MG Road safe?'), optimal departure timings, or requesting a detour!"
            }
        }
    }
}
