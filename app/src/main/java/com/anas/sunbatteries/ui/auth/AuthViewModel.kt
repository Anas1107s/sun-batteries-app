package com.anas.sunbatteries.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.anas.sunbatteries.data.local.LocalDatabaseHelper
import com.anas.sunbatteries.data.local.UserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel(private val dbHelper: LocalDatabaseHelper) : ViewModel() {

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        null
    }

    private val _authState = MutableStateFlow<AuthState>(
        run {
            val user = auth?.currentUser
            if (user != null) AuthState.Success(user) else AuthState.Idle
        }
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _validationErrors = MutableStateFlow(ValidationError())
    val validationErrors: StateFlow<ValidationError> = _validationErrors.asStateFlow()

    private val _localUser = MutableStateFlow<UserEntity?>(dbHelper.getUserProfile())
    val localUser: StateFlow<UserEntity?> = _localUser.asStateFlow()

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
    private val phoneRegex = Regex("^[+]?[0-9]{10,15}\$")

    init {
        val currentUser = auth?.currentUser
        if (currentUser != null) {
            syncUserProfileWithFirestore(currentUser)
        }
    }

    private fun syncUserProfileWithFirestore(user: com.google.firebase.auth.FirebaseUser) {
        val firestore = try { com.google.firebase.firestore.FirebaseFirestore.getInstance() } catch (e: Exception) { null }
        if (firestore != null) {
            firestore.collection("users").document(user.uid).get()
                .addOnSuccessListener { doc ->
                    val name = doc.getString("name") ?: user.displayName ?: "User"
                    val email = doc.getString("email") ?: user.email ?: ""
                    val phoneNumber = doc.getString("phoneNumber") ?: "Not provided"
                    val address = doc.getString("address") ?: "Not provided"

                    val finalRecord = UserEntity(
                        uid = user.uid,
                        name = name,
                        email = email,
                        phoneNumber = phoneNumber,
                        address = address
                    )
                    dbHelper.insertUserProfile(finalRecord)
                    _localUser.value = finalRecord

                    if (!doc.exists()) {
                        val userProfileMap = hashMapOf(
                            "uid" to user.uid,
                            "name" to name,
                            "email" to email,
                            "phoneNumber" to phoneNumber,
                            "address" to address,
                            "isOnline" to true,
                            "lastSeen" to System.currentTimeMillis()
                        )
                        firestore.collection("users").document(user.uid).set(userProfileMap)
                    }
                }
        }
    }

    fun logIn(email: String, password: String) {
        if (!validateLoginInputs(email, password)) return

        val authInstance = auth
        if (authInstance == null) {
            _authState.value = AuthState.Error("Firebase Auth is not initialized.")
            return
        }

        _authState.value = AuthState.Loading
        authInstance.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    if (user != null) {
                        syncUserProfileWithFirestore(user)
                        logLoginActivity(user.uid, user.email ?: "", user.displayName ?: "User", "login")
                        setUserOnlineStatus(user.uid, true)
                        _authState.value = AuthState.Success(user)
                    } else {
                        _authState.value = AuthState.Error("Sign in returned no user.")
                    }
                } else {
                    _authState.value = AuthState.Error(task.exception?.localizedMessage ?: "Login failed. Please check your credentials.")
                }
            }
    }

    fun signUp(name: String, email: String, phoneNumber: String, address: String, password: String, confirmPass: String) {
        if (!validateSignUpInputs(name, email, phoneNumber, address, password, confirmPass)) return

        val authInstance = auth
        if (authInstance == null) {
            _authState.value = AuthState.Error("Firebase Auth is not initialized.")
            return
        }

        _authState.value = AuthState.Loading
        authInstance.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    if (firebaseUser != null) {
                        // 1. Save profile details to Firebase Cloud Firestore immediately
                        val firestore = try { com.google.firebase.firestore.FirebaseFirestore.getInstance() } catch(e: Exception) { null }
                        if (firestore != null) {
                            val userProfileMap = hashMapOf(
                                "uid" to firebaseUser.uid,
                                "name" to name,
                                "email" to email,
                                "phoneNumber" to phoneNumber.trim(),
                                "address" to address.trim(),
                                "isOnline" to true,
                                "lastSeen" to System.currentTimeMillis()
                            )
                            firestore.collection("users").document(firebaseUser.uid).set(userProfileMap)
                        }

                        // 2. Save profile details locally to SQLite Database immediately
                        val localRecord = UserEntity(
                            uid = firebaseUser.uid,
                            name = name,
                            email = email,
                            phoneNumber = phoneNumber.trim(),
                            address = address.trim()
                        )
                        dbHelper.insertUserProfile(localRecord)
                        _localUser.value = localRecord

                        // 3. Log registration as a login event
                        logLoginActivity(firebaseUser.uid, email, name, "register")

                        // 4. Trigger email verification automatically
                        try {
                            firebaseUser.sendEmailVerification()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        // 5. Update display name in background (fire-and-forget)
                        val profileUpdates = UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()
                        firebaseUser.updateProfile(profileUpdates)

                        // 6. Transition to success state immediately
                        _authState.value = AuthState.Success(firebaseUser)
                    } else {
                        _authState.value = AuthState.Error("Failed to retrieve user after sign up.")
                    }
                } else {
                    _authState.value = AuthState.Error(task.exception?.localizedMessage ?: "Registration failed.")
                }
            }
    }

    fun signOut() {
        val currentUid = auth?.currentUser?.uid
        val currentEmail = auth?.currentUser?.email ?: ""
        val currentName = auth?.currentUser?.displayName ?: "User"
        auth?.signOut()
        if (currentUid != null) {
            logLoginActivity(currentUid, currentEmail, currentName, "logout")
            setUserOnlineStatus(currentUid, false)
        }
        dbHelper.clearUserProfile()
        _localUser.value = null
        _authState.value = AuthState.Idle
        _validationErrors.value = ValidationError()
    }

    private fun logLoginActivity(uid: String, email: String, name: String, eventType: String) {
        val firestore = try { com.google.firebase.firestore.FirebaseFirestore.getInstance() } catch (e: Exception) { null }
        firestore?.collection("login_activity")?.add(
            hashMapOf(
                "uid" to uid,
                "email" to email,
                "name" to name,
                "event" to eventType,
                "timestamp" to System.currentTimeMillis(),
                "device" to android.os.Build.MODEL
            )
        )
    }

    private fun setUserOnlineStatus(uid: String, online: Boolean) {
        val firestore = try { com.google.firebase.firestore.FirebaseFirestore.getInstance() } catch (e: Exception) { null }
        // Use set with merge=true so this works even if the document doesn't exist yet
        firestore?.collection("users")?.document(uid)?.set(
            mapOf(
                "isOnline" to online,
                "lastSeen" to System.currentTimeMillis()
            ),
            com.google.firebase.firestore.SetOptions.merge()
        )
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Idle
        }
    }

    fun continueAsGuest() {
        _authState.value = AuthState.Guest
    }

    fun saveUserProfileAddress(name: String, email: String, phone: String, address: String) {
        val currentUid = when (val state = _authState.value) {
            is AuthState.Success -> state.user.uid
            AuthState.Guest -> "guest_uid"
            else -> "guest_uid"
        }
        val userRecord = UserEntity(
            uid = currentUid,
            name = name.ifBlank { "Guest User" },
            email = email.ifBlank { "guest@example.com" },
            phoneNumber = phone,
            address = address
        )
        dbHelper.insertUserProfile(userRecord)
        _localUser.value = userRecord

        val firestore = try { com.google.firebase.firestore.FirebaseFirestore.getInstance() } catch(e: Exception) { null }
        if (firestore != null && currentUid != "guest_uid") {
            val updates = mapOf(
                "name" to name,
                "phoneNumber" to phone,
                "address" to address
            )
            firestore.collection("users").document(currentUid).update(updates)
        }
    }



    private fun validateLoginInputs(email: String, password: String): Boolean {
        val emailError = when {
            email.isBlank() -> "Email cannot be empty"
            !emailRegex.matches(email.trim()) -> "Invalid email address format"
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Password cannot be empty"
            else -> null
        }

        _validationErrors.value = ValidationError(
            emailError = emailError,
            passwordError = passwordError
        )

        return !_validationErrors.value.hasError
    }

    private fun validateSignUpInputs(
        name: String,
        email: String,
        phoneNumber: String,
        address: String,
        password: String,
        confirmPass: String
    ): Boolean {
        val nameError = when {
            name.isBlank() -> "Name cannot be empty"
            else -> null
        }
        val emailError = when {
            email.isBlank() -> "Email cannot be empty"
            !emailRegex.matches(email.trim()) -> "Invalid email address format"
            else -> null
        }
        val phoneError = when {
            phoneNumber.isBlank() -> "Phone number cannot be empty"
            !phoneRegex.matches(phoneNumber.trim()) -> "Invalid phone format (must be 10-15 digits)"
            else -> null
        }
        val addressError = when {
            address.isBlank() -> "Address cannot be empty"
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Password cannot be empty"
            password.length < 6 -> "Password must be at least 6 characters"
            !password.any { it.isUpperCase() } -> "Must have at least one uppercase letter"
            !password.any { it.isDigit() } -> "Must have at least one number"
            !password.any { !it.isLetterOrDigit() } -> "Must have at least one special character"
            else -> null
        }
        val confirmPasswordError = when {
            confirmPass.isBlank() -> "Please confirm your password"
            password != confirmPass -> "Passwords do not match"
            else -> null
        }

        _validationErrors.value = ValidationError(
            nameError = nameError,
            emailError = emailError,
            phoneError = phoneError,
            addressError = addressError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError
        )

        return !_validationErrors.value.hasError
    }
}

class AuthViewModelFactory(private val dbHelper: LocalDatabaseHelper) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(dbHelper) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
