#!/bin/bash
set -euo pipefail

format_greeting() {
    if [ -z "$1" ]; then
        printf 'Hello, stranger!\n'
    else
        printf 'Hello, %s!\n' "$1"
    fi
}

format_greeting "${1-}"
