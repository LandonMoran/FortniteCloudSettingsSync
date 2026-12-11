"""So the tool can be run as ``python3 -m modelaunch.main``."""

import sys

from .cli import main

raise SystemExit(main(sys.argv[1:]))
