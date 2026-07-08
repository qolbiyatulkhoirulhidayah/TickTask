package com.ticktask.app.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import com.ticktask.app.R

class SettingsFragment : Fragment() {

    private lateinit var btnBack: ImageView
    private lateinit var swNotification: SwitchCompat
    private lateinit var tvReminder: TextView
    private lateinit var tvTheme: TextView
    private lateinit var swAutoSave: SwitchCompat
    private lateinit var tvLanguage: TextView
    private lateinit var btnSave: Button

    private lateinit var sharedPref: SharedPreferences

    private val reminderOptions = arrayOf("1 hari sebelumnya", "2 hari sebelumnya", "3 hari sebelumnya", "1 minggu sebelumnya")
    private val themeOptions = arrayOf("Light", "Dark", "System")
    private val languageOptions = arrayOf("Indonesia", "English")

    private var currentReminderPos = 0
    private var currentThemePos = 0
    private var currentLangPos = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        btnBack = view.findViewById(R.id.btn_back)
        swNotification = view.findViewById(R.id.sw_notification)
        tvReminder = view.findViewById(R.id.tv_reminder)
        tvTheme = view.findViewById(R.id.tv_theme)
        swAutoSave = view.findViewById(R.id.sw_autosave)
        tvLanguage = view.findViewById(R.id.tv_language)
        btnSave = view.findViewById(R.id.btn_save_settings)

        sharedPref = requireContext().getSharedPreferences("ticktask_settings", Context.MODE_PRIVATE)

        loadSettings()

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        tvReminder.setOnClickListener {
            showReminderDialog()
        }

        tvTheme.setOnClickListener {
            showThemeDialog()
        }

        tvLanguage.setOnClickListener {
            showLanguageDialog()
        }

        btnSave.setOnClickListener {
            saveAllSettings()
        }

        return view
    }

    private fun loadSettings() {
        swNotification.isChecked = sharedPref.getBoolean("notifications", true)

        currentReminderPos = sharedPref.getInt("reminder_position", 0)
        tvReminder.text = reminderOptions[currentReminderPos]

        currentThemePos = sharedPref.getInt("theme_position", 0)
        tvTheme.text = themeOptions[currentThemePos]
        applyTheme(currentThemePos)

        swAutoSave.isChecked = sharedPref.getBoolean("auto_save", true)

        currentLangPos = sharedPref.getInt("language_position", 0)
        tvLanguage.text = languageOptions[currentLangPos]
    }

    private fun showReminderDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Waktu pengingat")
            .setSingleChoiceItems(reminderOptions, currentReminderPos) { _, which ->
                currentReminderPos = which
                tvReminder.text = reminderOptions[which]
            }
            .setPositiveButton("Pilih") { _, _ -> }
            .show()
    }

    private fun showThemeDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Tema")
            .setSingleChoiceItems(themeOptions, currentThemePos) { _, which ->
                currentThemePos = which
                tvTheme.text = themeOptions[which]
                previewTheme(which)
            }
            .setPositiveButton("Pilih") { _, _ -> }
            .show()
    }

    private fun showLanguageDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Bahasa")
            .setSingleChoiceItems(languageOptions, currentLangPos) { _, which ->
                currentLangPos = which
                tvLanguage.text = languageOptions[which]
            }
            .setPositiveButton("Pilih") { _, _ -> }
            .show()
    }

    private fun previewTheme(themePosition: Int) {
        when (themePosition) {
            0 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            1 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            2 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    private fun applyTheme(themePosition: Int) {
        when (themePosition) {
            0 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            1 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            2 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }

    private fun saveAllSettings() {
        val editor = sharedPref.edit()

        editor.putBoolean("notifications", swNotification.isChecked)
        editor.putInt("reminder_position", currentReminderPos)
        editor.putInt("theme_position", currentThemePos)
        applyTheme(currentThemePos)
        editor.putBoolean("auto_save", swAutoSave.isChecked)
        editor.putInt("language_position", currentLangPos)

        editor.apply()

        Toast.makeText(requireContext(), "Pengaturan berhasil disimpan!", Toast.LENGTH_SHORT).show()
        requireActivity().recreate()
    }

    override fun onResume() {
        super.onResume()
        loadSettings()
    }
}