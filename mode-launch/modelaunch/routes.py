"""Every route this tool uses. Each one is written out in the README.

The link codes come from the Links service, and the launch record comes from
the content service. Both are the routes that were proven on 2026-12-10.
"""

from urllib.parse import quote

TOKEN_URL = "https://account-public-service-prod.ol.epicgames.com/account/api/oauth/token"

DEFAULT_HOSTS = {
    "account": "https://account-public-service-prod.ol.epicgames.com",
    "links": "https://links-public-service-live.ol.epicgames.com",
    "content": "https://content-service.bfda.live.use1a.on.epicgames.com",
}

# A link code may only be one of these. Anything else is refused.
ALLOWED_LINK_TYPES = ("BR:Playlist", "valkyrie:application")

# The code that plain Battle Royale opens with. `mode clear` pushes this.
PLAIN_BATTLE_ROYALE = "experience_br"


def mnemonic(hosts: dict, code: str) -> str:
    """Links Service - one link by mnemonic (read-only)."""
    return f"{hosts['links']}/links/api/fn/mnemonic/{quote(code, safe='')}"


def launch_link(hosts: dict, code: str) -> str:
    """Content Service - notify or queue one launch link."""
    return f"{hosts['content']}/api/content/v2/launch/link/{quote(code, safe='')}"


def launch_data(hosts: dict) -> str:
    """Content Service - the launch record for this account (read-only)."""
    return f"{hosts['content']}/api/content/v2/launch-data"
