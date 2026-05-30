package com.example.currencycalc.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.currencycalc.R
import com.example.currencycalc.api.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RatesFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_rates, container, false)
        recyclerView = view.findViewById(R.id.recyclerViewRates)
        recyclerView.layoutManager = LinearLayoutManager(context)

        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val baseCurrency = prefs.getString("defaultCurrency", "USD") ?: "USD"

        fetchRates(baseCurrency)
        return view
    }

    private fun fetchRates(base: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = ApiClient.api.getLatestRates(base)
                val rateList = response.rates.toList() // Converts Map to List of Pairs
                withContext(Dispatchers.Main) {
                    recyclerView.adapter = RatesAdapter(rateList)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error fetching rates", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}