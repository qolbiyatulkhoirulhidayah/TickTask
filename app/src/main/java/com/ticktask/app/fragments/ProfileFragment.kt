package com.ticktask.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.firebase.auth.FirebaseAuth
import com.ticktask.app.R
import com.ticktask.app.database.DatabaseHelper

class ProfileFragment : Fragment() {

    private lateinit var ivAvatar: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvActiveCount: TextView
    private lateinit var tvCompletedCount: TextView
    private lateinit var tvOverdueCount: TextView
    private lateinit var llSettings: View
    private lateinit var llHelp: View
    private lateinit var llLogout: View
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var ivNotificationProfile: ImageView

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        ivAvatar = view.findViewById(R.id.iv_avatar)
        tvName = view.findViewById(R.id.tv_name)
        tvEmail = view.findViewById(R.id.tv_email)
        tvActiveCount = view.findViewById(R.id.tv_active_count)
        tvCompletedCount = view.findViewById(R.id.tv_completed_count)
        tvOverdueCount = view.findViewById(R.id.tv_overdue_count)
        llSettings = view.findViewById(R.id.ll_settings)
        llHelp = view.findViewById(R.id.ll_help)
        llLogout = view.findViewById(R.id.ll_logout)
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_profile)
        ivNotificationProfile = view.findViewById(R.id.iv_notification_profile)

        dbHelper = DatabaseHelper(requireContext())

        loadUserData()
        loadStatistics()

        swipeRefreshLayout.setOnRefreshListener {
            loadUserData()
            loadStatistics()
            swipeRefreshLayout.isRefreshing = false
        }

        ivNotificationProfile.setOnClickListener {
            val fragment = NotificationFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        llSettings.setOnClickListener {
            val fragment = SettingsFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        llHelp.setOnClickListener {
            val fragment = HelpFragment()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        llLogout.setOnClickListener {
            logout()
        }

        return view
    }

    private fun loadUserData() {
        val firebaseUser = FirebaseAuth.getInstance().currentUser

        if (firebaseUser != null) {
            val email = firebaseUser.email ?: ""

            // Coba ambil dari database lokal
            val userFromDb = dbHelper.getUser(email)

            if (userFromDb != null && userFromDb.name.isNotEmpty()) {
                // Data dari database
                val name = formatName(userFromDb.name)
                tvName.text = name
                tvEmail.text = userFromDb.email

                // Update foto jika ada
                if (userFromDb.photo.isNotEmpty()) {
                    val resId = resources.getIdentifier(userFromDb.photo, "drawable", requireContext().packageName)
                    if (resId != 0) {
                        ivAvatar.setImageResource(resId)
                    } else {
                        setDefaultAvatar(email)
                    }
                } else {
                    setDefaultAvatar(email)
                }
            } else {
                // Data dari Firebase Auth (fallback)
                val firebaseName = firebaseUser.displayName ?: email.substringBefore("@")
                val formattedName = formatName(firebaseName)

                tvName.text = formattedName
                tvEmail.text = email

                // Simpan ke database agar tidak hilang
                dbHelper.saveUser(
                    email = email,
                    name = formattedName,
                    photo = ""
                )

                setDefaultAvatar(email)
            }
        } else {
            // User tidak login
            tvName.text = "User"
            tvEmail.text = "user@email.com"
            ivAvatar.setImageResource(R.drawable.ic_profile)
        }
    }

    private fun formatName(name: String): String {
        // Jika nama mengandung "qolbiyatulkhoirulhidayah" atau mengandung "qolbi"
        val lowerName = name.lowercase()
        return if (lowerName.contains("qolbi")) {
            "Qolbi"
        } else {
            // Format nama: split by . atau _ atau spasi, capitalize each
            val parts = name.split(".", "_", " ")
            if (parts.size > 1) {
                parts.joinToString(" ") { part ->
                    if (part.isNotEmpty()) {
                        part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    } else ""
                }
            } else {
                name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        }
    }

    private fun setDefaultAvatar(email: String) {
        if (email.contains("qolbi", ignoreCase = true)) {
            ivAvatar.setImageResource(R.drawable.qolbi)
        } else {
            ivAvatar.setImageResource(R.drawable.ic_profile)
        }
    }

    private fun loadStatistics() {
        tvActiveCount.text = dbHelper.getActiveTasksCount().toString()
        tvCompletedCount.text = dbHelper.getCompletedTasksCount().toString()
        tvOverdueCount.text = dbHelper.getOverdueTasksCount().toString()
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        val intent = android.content.Intent(requireContext(), com.ticktask.app.activities.LoginActivity::class.java)
        intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
        loadStatistics()
    }
}