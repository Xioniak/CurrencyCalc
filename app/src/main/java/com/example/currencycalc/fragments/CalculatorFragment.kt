package com.example.currencycalc.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.currencycalc.R
import com.example.currencycalc.api.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CalculatorFragment : Fragment() {

    private lateinit var tvInput: TextView
    private lateinit var tvResult: TextView
    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner

    private var inputString = "" // Przechowuje wpisywaną kwotę

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_calculator, container, false)

        tvInput = view.findViewById(R.id.tvInput)
        tvResult = view.findViewById(R.id.tvResult)
        spinnerFrom = view.findViewById(R.id.spinnerFrom)
        spinnerTo = view.findViewById(R.id.spinnerTo)
        val btnConvert = view.findViewById<Button>(R.id.btnConvert)
        val btnClear = view.findViewById<Button>(R.id.btnClear)

        setupSpinners()
        setupNumpad(view)

        btnClear.setOnClickListener {
            inputString = ""
            tvInput.text = "0"
            tvResult.text = "0.00"
        }

        btnConvert.setOnClickListener {
            performConversion()
        }

        return view
    }

    private fun setupSpinners() {
        val currencies = arrayOf("USD", "EUR", "PLN", "GBP", "JPY", "CHF", "CAD", "AUD")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Ustawienie domyślnych wartości - z USD na PLN
        spinnerFrom.setSelection(currencies.indexOf("USD"))
        spinnerTo.setSelection(currencies.indexOf("PLN"))
    }

    private fun setupNumpad(view: View) {
        // Tablica ID przycisków od 0 do 9 zdefiniowanych w Twoim XML
        val numberIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        for (id in numberIds) {
            view.findViewById<Button>(id)?.setOnClickListener { btn ->
                val number = (btn as Button).text.toString()
                appendNumber(number)
            }
        }
    }

    private fun appendNumber(number: String) {
        if (inputString.length >= 10) return // Zabezpieczenie przed zbyt dużą liczbą
        inputString += number
        tvInput.text = inputString
    }

    private fun performConversion() {
        if (inputString.isEmpty()) return

        val fromCurrency = spinnerFrom.selectedItem.toString()
        val toCurrency = spinnerTo.selectedItem.toString()
        val amountToConvert = inputString.toDoubleOrNull() ?: 0.0

        if (fromCurrency == toCurrency) {
            tvResult.text = String.format("%.2f", amountToConvert)
            return
        }

        // Informacja o ładowaniu
        tvResult.text = "Calculating..."

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Pobieranie kursów z API dla waluty początkowej
                val response = ApiClient.api.getLatestRates(fromCurrency)

                // Pobieranie odpowiedniego mnożnika docelowego z mapy kursów
                val rate = response.rates[toCurrency]

                withContext(Dispatchers.Main) {
                    if (rate != null) {
                        val finalResult = amountToConvert * rate
                        tvResult.text = String.format("%.2f", finalResult)
                    } else {
                        tvResult.text = "Error"
                        Toast.makeText(context, "Currency not supported by API", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    tvResult.text = "Error"
                    Toast.makeText(context, "Network error. Check connection.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}