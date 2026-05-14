package com.setu.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.setu.app.data.AppDatabase
import com.setu.app.data.Contact
import com.setu.app.data.PreferencesManager
import com.setu.app.service.EmergencyManager
import com.setu.app.service.ShakeDetectorService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SetuViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = PreferencesManager(app)
    private val db = AppDatabase.get(app)
    private val emergency = EmergencyManager.get(app)

    val userName: StateFlow<String> = prefs.userName.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val onboarded: StateFlow<Boolean> = prefs.onboarded.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val isVolunteer: StateFlow<Boolean> = prefs.volunteerMode.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val protectionEnabled: StateFlow<Boolean> = prefs.protectionEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val contacts: StateFlow<List<Contact>> = db.contactDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recentAlerts = db.alertDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val emergencyState: StateFlow<EmergencyManager.State> = emergency.state

    fun completeOnboarding(name: String, isVolunteer: Boolean) {
        viewModelScope.launch {
            prefs.setUserName(name)
            prefs.setVolunteerMode(isVolunteer)
            prefs.setOnboarded(true)
        }
    }

    fun addContact(name: String, phone: String, relation: String) {
        if (contacts.value.size >= 5) return
        viewModelScope.launch {
            db.contactDao().insert(Contact(name = name, phone = phone, relation = relation))
        }
    }

    fun deleteContact(contact: Contact) {
        viewModelScope.launch { db.contactDao().delete(contact) }
    }

    fun setVolunteerMode(value: Boolean) {
        viewModelScope.launch { prefs.setVolunteerMode(value) }
    }

    fun setProtectionEnabled(value: Boolean) {
        viewModelScope.launch { prefs.setProtectionEnabled(value) }
        if (value) {
            ShakeDetectorService.start(getApplication())
        } else {
            ShakeDetectorService.stop(getApplication())
        }
    }

    fun raiseSos() = emergency.raise(EmergencyManager.TriggerSource.BUTTON)
    fun cancelSos() = emergency.cancel()
    fun acknowledgeSos() = emergency.acknowledge()
}
