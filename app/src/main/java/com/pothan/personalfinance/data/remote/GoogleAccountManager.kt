package com.pothan.personalfinance.data.remote

import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.api.services.drive.DriveScopes

class GoogleAccountManager(
    private val context: Context
) {

    companion object {
        private const val DRIVE_SCOPE =
            DriveScopes.DRIVE_FILE
    }

    private val googleSignInOptions: GoogleSignInOptions =
        GoogleSignInOptions.Builder(
            GoogleSignInOptions.DEFAULT_SIGN_IN
        )
            .requestEmail()
            .requestScopes(
                Scope(DRIVE_SCOPE)
            )
            .build()

    private val googleSignInClient =
        GoogleSignIn.getClient(
            context,
            googleSignInOptions
        )

    /**
     * Returns the Google Sign-In intent.
     */
    fun signInIntent(): Intent {
        return googleSignInClient.signInIntent
    }

    /**
     * Returns the currently signed-in Google account.
     */
    fun getSignedInAccount(): GoogleSignInAccount? {
        return GoogleSignIn
            .getLastSignedInAccount(context)
    }

    /**
     * Returns the currently signed-in email.
     */
    fun getSignedInEmail(): String? {
        return getSignedInAccount()?.email
    }

    /**
     * Returns true when a Google account is already connected.
     */
    fun isSignedIn(): Boolean {
        return getSignedInAccount() != null
    }

    /**
     * Reads the Google Sign-In result.
     */
    fun handleSignInResult(
        data: Intent?
    ): GoogleSignInAccount {

        if (data == null) {
            throw IllegalStateException(
                "Google sign-in returned no data."
            )
        }

        return try {

            GoogleSignIn
                .getSignedInAccountFromIntent(data)
                .getResult(
                    ApiException::class.java
                )

        } catch (exception: ApiException) {

            throw IllegalStateException(
                getReadableSignInError(
                    exception.statusCode
                ),
                exception
            )
        }
    }

    /**
     * Signs out the currently connected Google account.
     *
     * The callback is called after sign-out finishes.
     */
    fun signOut(
        onComplete: (() -> Unit)? = null
    ) {

        googleSignInClient
            .signOut()
            .addOnCompleteListener {
                onComplete?.invoke()
            }
    }

    /**
     * Revokes the app's Google account access.
     *
     * Use this only when you want to remove the granted access,
     * not just temporarily disconnect the account.
     */
    fun revokeAccess(
        onComplete: (() -> Unit)? = null
    ) {

        googleSignInClient
            .revokeAccess()
            .addOnCompleteListener {
                onComplete?.invoke()
            }
    }

    /**
     * Converts Google status codes into readable messages.
     */
    private fun getReadableSignInError(
        statusCode: Int
    ): String {

        return when (statusCode) {

            GoogleSignInStatusCodes.SIGN_IN_CANCELLED ->
                "Google sign-in was cancelled."

            GoogleSignInStatusCodes.SIGN_IN_FAILED ->
                "Google sign-in failed. Please try again."

            GoogleSignInStatusCodes.SIGN_IN_REQUIRED ->
                "Please connect your Google account."

            CommonStatusCodes.DEVELOPER_ERROR ->
                "Google configuration error. Check the package name, SHA-1, and OAuth client."

            CommonStatusCodes.NETWORK_ERROR ->
                "Network error. Check your internet connection."

            CommonStatusCodes.INTERNAL_ERROR ->
                "Google sign-in encountered an internal error."

            else ->
                "Google sign-in error. Code: $statusCode"
        }
    }
}