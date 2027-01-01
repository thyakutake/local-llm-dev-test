set -eu
case "$1" in
  named) test "$(bash tests/002-controller-smoke/format.sh Ada)" = 'Hello, Ada!' ;;
  empty) test "$(bash tests/002-controller-smoke/format.sh)" = 'Hello, stranger!'
         test "$(bash tests/002-controller-smoke/format.sh '')" = 'Hello, stranger!' ;;
  *) exit 1 ;;
esac
