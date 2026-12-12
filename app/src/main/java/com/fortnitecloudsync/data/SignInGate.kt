package com.fortnitecloudsync.data

/**
 * The rules for entering the signed-in screens, taken from the Python app.
 *
 * Python has one `AUTH` object (`AUTH = EpicGamesAuth()`), and `FortniteCloudApp` enables its
 * cloud buttons only after `exchange_code_login` returned success. It also has
 * `verify_token()`, the one call that proves a token still works.
 *
 * The app keeps its sign-in between launches, so it renews silently. This gate is the two
 * rules that keep that renewal honest:
 *
 * * a session counts only when it was restored *and* Epic proved it;
 * * a saved sign-in that ended is said once, and a first run with no saved sign-in says
 *   nothing at all. Python starts with "Ready. Please login with your Epic Games account."
 *   and has no "your sign-in has ended" message.
 */
object SignInGate {

    /** True only when a session was restored and Epic proved it (`verify_token`). */
    fun proved(restored: Boolean, verified: Boolean): Boolean = restored && verified

    /**
     * The sentence to show when a silent restore failed.
     *
     * Null when there was never a saved sign-in, so a first run never says the sign-in ended.
     * When a sign-in was saved and it did not come back, the renewal failure is said.
     */
    fun failureSentence(hadSavedSignIn: Boolean, failure: String?): String? =
        if (hadSavedSignIn) failure else null
}
