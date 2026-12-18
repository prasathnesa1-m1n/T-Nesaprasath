package com.example.data.remote

import com.example.data.model.DailyWeather
import com.example.data.model.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class WeatherService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()
) {
    /**
     * Fetches real-time agricultural weather and 5-day rain forecast from Open-Meteo API
     * (free, genuine meteorological endpoint requiring no API key).
     */
    suspend fun fetchWeather(
        latitude: Double,
        longitude: Double,
        locationLabel: String
    ): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,weather_code,wind_speed_10m" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max" +
                "&timezone=auto&forecast_days=5"

            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Weather API HTTP ${response.code}")
                    )
                }
                val body = response.body?.string()
                    ?: return@withContext Result.failure(IllegalStateException("Empty weather body"))
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val daily = root.getJSONObject("daily")

                val temp = current.optDouble("temperature_2m", 30.0)
                val wind = current.optDouble("wind_speed_10m", 8.0)
                val code = current.optInt("weather_code", 0)

                val dates = daily.getJSONArray("time")
                val maxTemps = daily.getJSONArray("temperature_2m_max")
                val minTemps = daily.getJSONArray("temperature_2m_min")
                val rainProbs = daily.getJSONArray("precipitation_probability_max")
                val rainSums = daily.getJSONArray("precipitation_sum")
                val codes = daily.getJSONArray("weather_code")

                val forecast = mutableListOf<DailyWeather>()
                for (i in 0 until dates.length()) {
                    forecast.add(
                        DailyWeather(
                            date = dates.getString(i),
                            maxTempC = maxTemps.optDouble(i, 32.0),
                            minTempC = minTemps.optDouble(i, 23.0),
                            rainProbabilityPct = rainProbs.optInt(i, 0),
                            rainMm = rainSums.optDouble(i, 0.0),
                            weatherCode = codes.optInt(i, 0)
                        )
                    )
                }

                val todayRainProb = forecast.firstOrNull()?.rainProbabilityPct ?: 0
                val rainAlert = todayRainProb >= 55 || forecast.take(2).any { it.rainMm >= 8.0 }

                val advisoryEn = when {
                    rainAlert -> "Rain Alert ($todayRainProb% chance): Heavy moisture may soften soil. Consider rescheduling rotavator or harvesting slots."
                    temp >= 37.0 -> "High Heat (${temp.toInt()}°C): Schedule ploughing between 5:30 AM – 10:30 AM to save diesel and keep operators safe."
                    wind >= 25.0 -> "Gusty Winds (${wind.toInt()} km/h): Avoid boom pesticide spraying until wind settles."
                    else -> "Good Field Conditions: Ideal dry window for land ploughing, levelling, and seed drilling."
                }
                val advisoryTa = when {
                    rainAlert -> "மழை எச்சரிக்கை ($todayRainProb% வாய்ப்பு): மண் ஈரப்பதம் அதிகரிக்கலாம். ரோட்டாவேட்டர் அல்லது அறுவடை நேரத்தை மாற்றி அமைக்கவும்."
                    temp >= 37.0 -> "அதிக வெப்பம் (${temp.toInt()}°C): காலை 5:30 – 10:30 மணிக்குள் உழவுப் பணியைத் திட்டமிடுங்கள்."
                    wind >= 25.0 -> "பலத்த காற்று (${wind.toInt()} km/h): மருந்து தெளிப்பதை தற்காலிகமாக ஒத்திவைக்கவும்."
                    else -> "சிறந்த வானிலை: நிலம் உழுதல், சமன் செய்தல் மற்றும் விதைப்புக்கு ஏற்ற நேரம்."
                }

                Result.success(
                    WeatherSnapshot(
                        locationLabel = locationLabel,
                        temperatureC = temp,
                        windSpeedKmh = wind,
                        rainProbabilityPct = todayRainProb,
                        weatherCode = code,
                        rainAlertActive = rainAlert,
                        farmingAdvisoryEn = advisoryEn,
                        farmingAdvisoryTa = advisoryTa,
                        forecast = forecast,
                        isLiveApi = true
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun weatherLabel(code: Int, isTamil: Boolean): String = when (code) {
        0 -> if (isTamil) "தெளிவான வானம்" else "Clear Sky"
        1, 2, 3 -> if (isTamil) "மேகமூட்டம்" else "Partly Cloudy"
        45, 48 -> if (isTamil) "மூடுபனி" else "Foggy"
        51, 53, 55, 61, 63, 65 -> if (isTamil) "மழை" else "Rain"
        80, 81, 82 -> if (isTamil) "கனமழை" else "Rain Showers"
        95, 96, 99 -> if (isTamil) "இடி மின்னல் மழை" else "Thunderstorm"
        else -> if (isTamil) "மிதமான வானிலை" else "Fair Weather"
    }
}
