package com.nvrsk.worktimer.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.nvrsk.worktimer.firestore.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isInitializing: Boolean = true,
    val isSigningIn: Boolean = false,
    val isSignedIn: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()
    private val auth = Firebase.auth

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser = _currentUser.asStateFlow()

    var firestoreRepository: FirestoreRepository? = null
        private set

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user

        if (user != null) {
            if (firestoreRepository == null) {
                firestoreRepository = FirestoreRepository(user.uid)
                // TODO: запустить начальную загрузку данных
            }
        } else {
            firestoreRepository = null
        }

        _uiState.update { it.copy(
            isSignedIn = user != null,
            isInitializing = false,
            isSigningIn = false
        )}
    }


    init {
        auth.addAuthStateListener(authStateListener)
    }

    fun signOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isInitializing = true) }
            try {
                authRepository.signOut()
            } catch (e: Exception) {
                _uiState.update { it.copy(isInitializing = false, errorMessage = e.message) }
            }
        }
    }

    fun signInWithBottomSheet(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSigningIn = true, errorMessage = null) }
            try {
                authRepository.signInWithBottomSheet(context)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } finally {
                _uiState.update { it.copy(isSigningIn = false) }
            }
        }
    }

    fun signInWithButton(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSigningIn = true, errorMessage = null) }
            try {
                authRepository.signInButton(context)
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } finally {
                _uiState.update { it.copy(isSigningIn = false) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
        firestoreRepository = null
    }
}