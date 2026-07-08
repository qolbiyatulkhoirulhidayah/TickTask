package com.ticktask.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ticktask.app.R
import com.ticktask.app.activities.MainActivity
import com.ticktask.app.adapters.NotificationAdapter
import com.ticktask.app.database.DatabaseHelper

class NotificationFragment : Fragment() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var llEmptyState: LinearLayout
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: NotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notification, container, false)

        rvNotifications = view.findViewById(R.id.rv_notifications)
        llEmptyState = view.findViewById(R.id.ll_empty_state)
        val btnBack = view.findViewById<ImageView>(R.id.btn_back)

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
            // Tampilkan navbar lagi saat kembali
            (activity as? MainActivity)?.showBottomNav()
        }

        dbHelper = DatabaseHelper(requireContext())

        rvNotifications.layoutManager = LinearLayoutManager(context)
        adapter = NotificationAdapter(requireContext(), dbHelper.getAllNotifications())
        rvNotifications.adapter = adapter

        updateUI()

        return view
    }

    override fun onResume() {
        super.onResume()
        // Sembunyikan navbar saat fragment terlihat
        (activity as? MainActivity)?.hideBottomNav()
        refreshNotifications()
    }

    override fun onStop() {
        super.onStop()
        // Tampilkan navbar saat fragment tidak terlihat
        (activity as? MainActivity)?.showBottomNav()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Pastikan navbar muncul saat fragment dihancurkan
        (activity as? MainActivity)?.showBottomNav()
    }

    private fun refreshNotifications() {
        val list = dbHelper.getAllNotifications()
        adapter.updateData(list)
        updateUI()
    }

    private fun updateUI() {
        val count = adapter.itemCount
        if (count == 0) {
            rvNotifications.visibility = View.GONE
            llEmptyState.visibility = View.VISIBLE
        } else {
            rvNotifications.visibility = View.VISIBLE
            llEmptyState.visibility = View.GONE
        }
    }
}