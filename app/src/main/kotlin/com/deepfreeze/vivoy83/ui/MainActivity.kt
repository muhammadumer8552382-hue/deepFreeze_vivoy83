package com.deepfreeze.vivoy83.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.deepfreeze.vivoy83.core.AppScanner
import com.deepfreeze.vivoy83.core.DeviceCapabilityInspector
import com.deepfreeze.vivoy83.core.FreezeEngine
import com.deepfreeze.vivoy83.databinding.ActivityMainBinding
import com.deepfreeze.vivoy83.model.AppEntry
import com.deepfreeze.vivoy83.model.FreezeStatus
import com.deepfreeze.vivoy83.storage.FreezePreferences

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: FreezePreferences
    private lateinit var scanner: AppScanner
    private lateinit var freezeEngine: FreezeEngine
    private lateinit var adapter: AppListAdapter

    private var allApps: List<AppEntry> = emptyList()
    private val selectedPackages = linkedSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = FreezePreferences(this)
        scanner = AppScanner(this, prefs)
        freezeEngine = FreezeEngine(this, prefs)

        bindDeviceSummary()
        setupList()
        setupControls()
        refreshApps()
    }

    private fun bindDeviceSummary() {
        val caps = DeviceCapabilityInspector.inspect(this)
        binding.deviceSummary.text =
            "${caps.manufacturer} ${caps.model} · Android ${caps.androidVersion} (API ${caps.sdkInt}) · ${caps.primaryAbi}"
    }

    private fun setupList() {
        adapter = AppListAdapter(selectedPackages) { app, checked ->
            if (!app.isEligibleForRestriction) return@AppListAdapter
            if (checked) selectedPackages.add(app.packageName)
            else selectedPackages.remove(app.packageName)
            updateActionCounts()
        }
        binding.appRecycler.layoutManager = LinearLayoutManager(this)
        binding.appRecycler.adapter = adapter
    }

    private fun setupControls() {
        binding.searchInput.doAfterTextChanged { query ->
            val term = query?.toString().orEmpty().trim().lowercase()
            val filtered = if (term.isEmpty()) allApps else {
                allApps.filter {
                    it.label.lowercase().contains(term) ||
                        it.packageName.lowercase().contains(term)
                }
            }
            adapter.submitList(filtered)
        }

        binding.btnFreezeSelected.setOnClickListener {
            val first = selectedPackages.firstOrNull()
            if (first == null) {
                Toast.makeText(this, "Select at least one eligible app.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            freezeEngine.launchBackgroundBatteryStep(first)
            Toast.makeText(
                this,
                "Apply background restriction in Settings, then confirm inside Deep Freeze.",
                Toast.LENGTH_LONG
            ).show()
        }

        binding.btnUnfreezeSelected.setOnClickListener {
            if (selectedPackages.isEmpty()) {
                Toast.makeText(this, "Select restricted apps to unfreeze.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            selectedPackages.forEach { freezeEngine.recordUnfreeze(it) }
            selectedPackages.clear()
            refreshApps()
            Toast.makeText(this, "Marked active. Restore settings in App Info.", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshApps() {
        allApps = scanner.scanInstalledApps(includeSystemApps = false)
        adapter.submitList(allApps)

        val restricted = allApps.count {
            it.status == FreezeStatus.FROZEN ||
                it.status == FreezeStatus.RESTRICTED ||
                it.status == FreezeStatus.PARTIALLY_RESTRICTED
        }
        val active = allApps.count { it.status == FreezeStatus.ACTIVE }
        binding.statsSummary.text = "Total: ${allApps.size} · Restricted: $restricted · Active: $active"
        updateActionCounts()
    }

    private fun updateActionCounts() {
        val count = selectedPackages.size
        binding.btnFreezeSelected.text = if (count > 0) "FREEZE SELECTED ($count)" else "FREEZE SELECTED"
    }
}
