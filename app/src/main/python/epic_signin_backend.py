"""FA11y's Epic Games sign-in, for the app's in-app browser.

This copies FA11y's sign-in flow instead of the old paste-a-code flow:

* The browser starts on Epic's own sign-in page (``https://www.epicgames.com/id/login``).
* Once the user is signed in there, the app asks for a code with Epic's redirect page
  (``https://www.epicgames.com/id/api/redirect?clientId=<id>&responseType=code``). That page
  answers with a small JSON document holding ``authorizationCode`` and ``redirectUrl``.
* Epic only fills the code in when the browser is signed in on
  ``accounts.epicgames.com/fnauth``, which is Fortnite's own sign-in. Signed in on
  ``www.epicgames.com`` only, the code is null, so the app goes back to the sign-in page and
  says why, exactly like FA11y does.
* ``fa11y_epic/epic_redirect.py`` is FA11y's ``lib/utilities/epic_redirect.py``, copied
  unchanged. It reads Epic's reply as page text, as page source (the JSON may sit inside
  ``<pre>`` or be formatted by the browser), or as a code on Fortnite's own redirect.

The Kotlin side only loads URLs and hands each finished page back here, so all of the
tricky reading stays in the code that is tested on the desktop.
"""

from __future__ import annotations

import json
import urllib.parse
from typing import Optional

from fa11y_epic.epic_redirect import (FNAUTH_URL, code_from_auth_url, is_fnauth_page,
                                      is_login_page, is_redirect_endpoint,
                                      parse_redirect_response, safe_url)

CLIENT_ID = "ec684b8c687f479fadea3cb2ad83f5c6"
LOGIN_URL = "https://www.epicgames.com/id/login"
REDIRECT_URL = f"https://www.epicgames.com/id/api/redirect?clientId={CLIENT_ID}&responseType=code"
# Epic's pages can look signed in before the sign in is done, so only this many automatic
# tries are made (the same limit as FA11y).
MAX_AUTO_ATTEMPTS = 2
NOT_SIGNED_IN = ("Epic says you are not signed in to Fortnite yet. Sign in on the page, "
                 "then try again.")

_asked = 0


def reset() -> None:
    """Start a new sign-in: forget how many times the code was asked for."""
    global _asked
    _asked = 0


def start_urls() -> str:
    """Where to start, and the page that answers with the code."""
    reset()
    return json.dumps({"ok": True, "login": LOGIN_URL, "redirect": REDIRECT_URL,
                       "fnauth": FNAUTH_URL})


def _epic_url(url: str) -> bool:
    parsed = urllib.parse.urlparse(url or "")
    host = parsed.hostname or ""
    return parsed.scheme == "https" and (host == "epicgames.com" or host.endswith(".epicgames.com"))


def _reply(url: str, text: str, source: str) -> str:
    """One finished page: what the app should do next."""
    global _asked

    code = code_from_auth_url(url)
    if code:
        return json.dumps({"ok": True, "action": "code", "code": code, "page": safe_url(url)})

    if is_redirect_endpoint(url):
        reply = parse_redirect_response(text or "", source or "")
        if reply is not None and reply.code:
            return json.dumps({"ok": True, "action": "code", "code": reply.code,
                               "page": safe_url(url)})
        destination = (reply.destination if reply is not None else "") or ""
        if destination and _epic_url(destination) and _asked < MAX_AUTO_ATTEMPTS:
            _asked += 1
            return json.dumps({"ok": True, "action": "load", "url": destination,
                               "page": safe_url(url)})
        if _asked < MAX_AUTO_ATTEMPTS:
            _asked += 1
            return json.dumps({"ok": True, "action": "load", "url": LOGIN_URL,
                               "message": NOT_SIGNED_IN, "page": safe_url(url)})
        return json.dumps({"ok": True, "action": "stop", "message": NOT_SIGNED_IN,
                           "page": safe_url(url)})

    if _asked < MAX_AUTO_ATTEMPTS and (
            is_fnauth_page(url) or "epicgames.com/account" in (url or "")
            or "store.epicgames.com" in (url or "")):
        # Signed in, or already signed in: ask Epic's redirect page for the code.
        _asked += 1
        return json.dumps({"ok": True, "action": "load", "url": REDIRECT_URL,
                           "page": safe_url(url)})

    if is_login_page(url):
        return json.dumps({"ok": True, "action": "wait", "page": safe_url(url)})

    return json.dumps({"ok": True, "action": "wait", "page": safe_url(url)})


def read_page(url: str, text: str, source: str) -> str:
    """A page the browser finished loading: ask for the code, go on, or wait.

    ``action`` is ``code`` (sign in with ``code``), ``load`` (go to ``url``),
    ``wait`` (let the user carry on), or ``stop`` (give up and show ``message``).
    """
    try:
        return _reply(url, text, source)
    except Exception:  # noqa: BLE001 - a broken page must not break sign-in
        return json.dumps({"ok": True, "action": "wait", "page": safe_url(url)})


def describe_failure(detail: Optional[str] = None) -> str:
    """The sentence to show when Epic refuses the code."""
    reason = (detail or "").strip()
    if not reason:
        return "Epic did not give a sign-in code. Try again."
    return f"Epic refused the sign-in code: {reason}"
