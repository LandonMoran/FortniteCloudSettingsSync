#!/usr/bin/env bash
# One command for every test. No Epic calls: a local fake server answers instead.
# Run it as: bash run_tests.sh
set -euo pipefail
cd "$(dirname "$0")"
python3 -m unittest discover -s tests -t . -v
