package com.example.projectapplication2

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.example.projectapplication2.databinding.ActivityMainBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SkyDashboard : AppCompatActivity() {

    private lateinit var screen: ActivityMainBinding
    private lateinit var skyApi: SkyProvider
    private lateinit var spotter: FusedLocationProviderClient
    
    private val TOKEN = "a697db8e75e0bde3dc2d57099e5f4dd4"

    private val CITY_POOL = arrayOf(
        "Ludhiana", "Amritsar", "Jalandhar", "Patiala", "Bathinda", "Hoshiarpur", "Mohali",
        "Lahore", "Faisalabad", "Multan", "Rawalpindi", "Gujranwala",
        "Delhi", "Mumbai", "Bangalore", "Chennai", "Kolkata", "Hyderabad", "Pune", "Ahmedabad",
        "London", "New York", "Paris", "Tokyo", "Dubai", "Sydney", "Berlin"
    )

    private val authBroker = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { map ->
        if (map[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            fetchDeviceCoords()
        } else {
            initWeatherPull("Ludhiana")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen = ActivityMainBinding.inflate(layoutInflater)
        setContentView(screen.root)

        spotter = LocationServices.getFusedLocationProviderClient(this)

        setupCore()
        setupListView()
        setupSearchBox()

        screen.triggerSearch.setOnClickListener {
            val term = screen.inputSearch.text.toString().trim()
            if (term.isNotEmpty()) {
                initWeatherPull(term)
            }
        }

        commenceSequence()
    }

    private fun commenceSequence() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            authBroker.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
        } else {
            fetchDeviceCoords()
        }
    }

    private fun fetchDeviceCoords() {
        try {
            spotter.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    syncLocalWeather(loc.latitude, loc.longitude)
                } else {
                    initWeatherPull("Ludhiana")
                }
            }
        } catch (e: SecurityException) {
            initWeatherPull("Ludhiana")
        }
    }

    private fun setupSearchBox() {
        val adapter = ArrayAdapter(this, R.layout.custom_dropdown_item, CITY_POOL)
        screen.inputSearch.setAdapter(adapter)
        screen.inputSearch.setOnItemClickListener { parent, _, index, _ ->
            val selection = parent.getItemAtPosition(index).toString()
            initWeatherPull(selection)
        }
    }

    private fun setupCore() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        skyApi = retrofit.create(SkyProvider::class.java)
    }

    private fun setupListView() {
        screen.listDailyTrend.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }

    private fun initWeatherPull(city: String) {
        lifecycleScope.launch {
            try {
                val currentResp = skyApi.getInstant(city, token = TOKEN)
                val trendResp = skyApi.getExtended(city, token = TOKEN)

                if (currentResp.isSuccessful) currentResp.body()?.let { refreshHeroSection(it) }
                if (trendResp.isSuccessful) trendResp.body()?.let { refreshTrendList(it) }
            } catch (e: Exception) {
                Toast.makeText(this@SkyDashboard, "Check Link", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun syncLocalWeather(lat: Double, lon: Double) {
        lifecycleScope.launch {
            try {
                val currentResp = skyApi.getInstantByCoord(lat, lon, token = TOKEN)
                val trendResp = skyApi.getExtendedByCoord(lat, lon, token = TOKEN)

                if (currentResp.isSuccessful) currentResp.body()?.let { refreshHeroSection(it) }
                if (trendResp.isSuccessful) trendResp.body()?.let { refreshTrendList(it) }
            } catch (e: Exception) {
                Toast.makeText(this@SkyDashboard, "Sync Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun refreshHeroSection(data: SkyInfo) {
        screen.labelLocation.text = data.name
        screen.textDegree.text = "${data.main.temp.toInt()}°"
        screen.textWeatherStatus.text = data.weather.firstOrNull()?.description
        screen.valHumidity.text = "${data.main.humidity}%"
        screen.valWind.text = "${data.wind.speed} m/s"

        val iconCode = data.weather.firstOrNull()?.icon
        screen.imgCondition.load("https://openweathermap.org/img/wn/$iconCode@4x.png")
    }

    private fun refreshTrendList(data: TimelineResponse) {
        screen.listDailyTrend.adapter = TrendRecycler(data.list.take(10))
    }
}
