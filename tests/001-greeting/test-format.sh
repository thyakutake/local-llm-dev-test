#!/bin/bash
set -euo pipefail

directory=$(cd "$(dirname "$0")" && pwd)
actual=$(bash "$directory/format.sh" "Ada")
if [[ "$actual" != 'Hello, Ada!' ]]; then
    printf 'Expected greeting for Ada; got <%s>\n' "$actual" >&2
    exit 1
fi
printf '%s\n' 'Named greeting passed.'
