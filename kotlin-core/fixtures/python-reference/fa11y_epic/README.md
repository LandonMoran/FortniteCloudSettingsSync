# fa11y_epic — where these files come from

`epic_redirect.py` is a copy of FA11y's `lib/utilities/epic_redirect.py`, unchanged.
It reads Epic's answer to the browser sign-in: the small JSON document with
`authorizationCode` and `redirectUrl`, whether the web view hands it back as page
text, as page source with the JSON inside `<pre>`, or as a code on Fortnite's own
redirect (`accounts.epicgames.com/fnauth`).

Source: https://github.com/LandonMoran/FA11y (upstream: GreenBeanGravy/FA11y),
branch `main` after the `overhaul` merge (FA11y 19.0.0-beta.7).

The flow around it lives in `epic_signin_backend.py` (one level up), which copies
the page handling from FA11y's `lib/guis/epic_browser_login.py`: start on Epic's
sign-in page, ask Epic's redirect page for the code once the browser is signed in,
go back to the sign-in page with a reason when Epic says the browser is not signed
in to Fortnite yet, and stop after two automatic tries.

FA11y is licensed under the GNU AGPL-3.0. These files stay under that licence, so
the app as a whole must follow it too.
