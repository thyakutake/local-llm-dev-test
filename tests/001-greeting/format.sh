#!/bin/bash
set -euo pipefail

format_greeting() {
    printf 'Hello, %s!\n' "$1"
}

format_greeting "${1-}"
