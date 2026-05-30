package com.example.currencycalc.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Switch
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.currencycalc.R

class SettingsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        val switchTheme = view.findViewById<Switch>(R.id.switchTheme)
        val spinnerCurrency = view.findViewById<Spinner>(R.id.spinnerDefaultCurrency)

        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)

        // Setup Switch
        switchTheme.isChecked = prefs.getBoolean("isDarkMode", false)
        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("isDarkMode", isChecked).apply()
            if (isChecked) AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }

        // Setup Spinner
        val currencies = arrayOf("USD", "EUR", "PLN", "GBP") // Add more as needed
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCurrency.adapter = adapter

        val currentDefault = prefs.getString("defaultCurrency", "USD")
        spinnerCurrency.setSelection(currencies.indexOf(currentDefault))

        // Save on selection logic can be handled via a "Save" button or listener
        // Simplified: Save when leaving fragment
        return view
    }

    override fun onPause() {
        super.onPause()
        val spinnerCurrency = view?.findViewById<Spinner>(R.id.spinnerDefaultCurrency)
        val prefs = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        prefs.edit().putString("defaultCurrency", spinnerCurrency?.selectedItem.toString()).apply()
    }
}