"""Errors that never carry a token."""

from __future__ import annotations

import re

_TOKEN_VALUE = re.compile(r"eg1[~][A-Za-z0-9+/=_.\-]{4,}")
_BEARER = re.compile(r"(?i)\bbearer\s+[A-Za-z0-9+/=_.\-]{4,}")
_JSON_FIELD = re.compile(r'(?i)"(access_token|refresh_token|client_secret)"\s*:\s*"[^"]*"')
_FORM_FIELD = re.compile(r"(?i)\b(access_token|refresh_token|client_secret)=[^&\s\"']*")


def redact(text: object) -> str:
    """Return text with every token-shaped string taken out."""
    out = str("" if text is None else text)
    out = _JSON_FIELD.sub(lambda match: '"%s": "[redacted]"' % match.group(1), out)
    out = _FORM_FIELD.sub(lambda match: "%s=[redacted]" % match.group(1), out)
    out = _BEARER.sub("bearer [redacted]", out)
    out = _TOKEN_VALUE.sub("[redacted]", out)
    return out


class ModeLaunchError(Exception):
    """A problem that can be told to the owner in plain words."""

    def __init__(self, message: str, status: int | None = None) -> None:
        super().__init__(redact(message))
        self.status = status


class AuthError(ModeLaunchError):
    """The sign-in is missing, refused or has expired."""


class ModeError(ModeLaunchError):
    """The mode name or the mode file is wrong."""
