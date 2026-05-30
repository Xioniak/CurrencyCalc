package com.example.currencycalc.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.currencycalc.R

class RatesAdapter(private val rates: List<Pair<String, Double>>) : RecyclerView.Adapter<RatesAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvCurrencyName)
        val rate: TextView = view.findViewById(R.id.tvCurrencyRate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_rate, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.name.text = rates[position].first
        // Formatowanie do 4 miejsc po przecinku
        holder.rate.text = String.format("%.4f", rates[position].second)
    }

    override fun getItemCount() = rates.size
}