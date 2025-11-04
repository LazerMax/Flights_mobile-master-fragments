package com.example.flights

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FlightsFragment : Fragment() {

    private lateinit var recyclerViewFlights: RecyclerView
    private val flightsList = mutableListOf<Flight>()
    private lateinit var flightsAdapter: FlightsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.activity_flights, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupRecyclerView()
        loadFlightsData()
    }

    private fun initViews(view: View) {
        recyclerViewFlights = view.findViewById(R.id.recyclerViewFlights)
    }

    private fun setupRecyclerView() {
        flightsAdapter = FlightsAdapter(flightsList)
        recyclerViewFlights.layoutManager = LinearLayoutManager(requireContext())
        recyclerViewFlights.adapter = flightsAdapter
    }

    private fun loadFlightsData() {
        flightsList.clear()
        flightsList.addAll(getSampleFlights())
        flightsAdapter.notifyDataSetChanged()
    }

    private fun getSampleFlights(): List<Flight> {
        return listOf(
            Flight("1", "SU-123", "Москва", "Санкт-Петербург", "10:00", "11:30"),
            Flight("2", "SU-456", "Санкт-Петербург", "Сочи", "14:20", "17:00"),
            Flight("3", "SU-789", "Новосибирск", "Москва", "08:45", "11:15"),
            Flight("4", "SU-101", "Екатеринбург", "Краснодар", "12:10", "15:40"),
            Flight("5", "SU-202", "Казань", "Минск", "09:30", "11:00")
        )
    }

    data class Flight(
        val id: String,
        val flightNumber: String,
        val departure: String,
        val destination: String,
        val departureTime: String,
        val arrivalTime: String
    )
}