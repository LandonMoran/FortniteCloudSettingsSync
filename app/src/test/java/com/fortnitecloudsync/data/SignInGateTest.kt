package com.fortnitecloudsync.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The signed-in screens open only for a session Epic proved, and a first run never says a
 * sign-in ended. Both rules come from the Python app:
 *
 * * `FortniteCloudApp.after_authenticate` enables its cloud buttons only when
 *   `exchange_code_login` returned `success`, and `EpicGamesAuth.verify_token` is the call
 *   that proves a token.
 * * `FortniteCloudApp.create_ui` starts with "Ready. Please login with your Epic Games
 *   account."; there is no "your sign-in has ended" line anywhere in the Python.
 */
class SignInGateTest {

    private val ended = "Your Epic sign-in has ended. Please sign in again."

    @Test
    fun a_first_run_with_no_saved_sign_in_says_nothing() {
        // Python: no saved token exists, so nothing is said about a sign-in ending.
        assertNull(SignInGate.failureSentence(hadSavedSignIn = false, failure = ended))
    }

    @Test
    fun a_saved_sign_in_that_ended_is_said_once() {
        assertEquals(ended, SignInGate.failureSentence(hadSavedSignIn = true, failure = ended))
    }

    @Test
    fun a_saved_sign_in_that_still_works_says_nothing() {
        assertNull(SignInGate.failureSentence(hadSavedSignIn = true, failure = null))
    }

    @Test
    fun the_signed_in_screens_need_a_restored_and_verified_session() {
        assertTrue(SignInGate.proved(restored = true, verified = true))
        assertFalse("restored but Epic did not confirm it", SignInGate.proved(true, false))
        assertFalse("nothing restored", SignInGate.proved(false, true))
        assertFalse(SignInGate.proved(false, false))
    }
}
