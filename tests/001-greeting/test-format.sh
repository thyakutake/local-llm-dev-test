#!/bin/bash
set -euo pipefail

directory=$(cd "$(dirname "$0")" && pwd)
actual=$(bash "$directory/format.sh" "Ada")
if [[ "$actual" != 'Hello, Ada!' ]]; then
    printf 'Expected greeting for Ada; got <%s>\n' "$actual" >&2
    exit 1
fi
printf '%s\n' 'Named greeting passed.'

# Test for empty input
actual=$(bash "$directory/format.sh")
if [[ "$actual" != 'Hello, stranger!' ]]; then
    printf 'Expected greeting for empty input; got <%s>\n' "$actual" >&2
    exit 1
fi
printf '%s\n' 'Empty input test passed.'

# Test for empty string input
actual=$(bash "$directory/format.sh" "")
if [[ "$actual" != 'Hello, stranger!' ]]; then
    printf 'Expected greeting for empty string; got <%s>\n' "$actual" >&2
    exit 1
fi
printf '%s\n' 'Empty string test passed.'

actual=$(bash "$directory/format.sh" "John Doe")
if [[ "$actual" != 'Hello, John Doe!' ]]; then
    printf 'Expected greeting for John Doe; got <%s>\n' "$actual" >&2
    exit 1
fi
printf '%s\n' 'Spaced name test passed.'
