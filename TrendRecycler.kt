package com.example.projectapplication2

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.projectapplication2.databinding.ItemForecastBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TrendRecycler(private val dataset: List<TimelineItem>) :
    RecyclerView.Adapter<TrendRecycler.ItemHolder>() {

    class ItemHolder(val widget: ItemForecastBinding) : RecyclerView.ViewHolder(widget.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemHolder {
        val binding = ItemForecastBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ItemHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemHolder, position: Int) {
        val node = dataset[position]
        
        val clock = SimpleDateFormat("HH:mm", Locale.getDefault())
        val day = SimpleDateFormat("EEE", Locale.getDefault())
        val instant = Date(node.dt * 1000)
        
        holder.widget.trendMoment.text = "${day.format(instant)}\n${clock.format(instant)}"
        holder.widget.trendDegree.text = "${node.main.temp.toInt()}°"
        
        val iconHash = node.weather.firstOrNull()?.icon
        holder.widget.trendVisual.load("https://openweathermap.org/img/wn/$iconHash@2x.png")
    }

    override fun getItemCount(): Int = dataset.size
}
