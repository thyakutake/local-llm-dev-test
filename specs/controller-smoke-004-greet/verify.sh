set -eu
case "$1" in
  named) test "$(bash tests/003-controller-smoke/format.sh Ada)" = 'Welcome, Ada!' ;;
  empty) test "$(bash tests/003-controller-smoke/format.sh)" = 'Welcome, stranger!'
         test "$(bash tests/003-controller-smoke/format.sh '')" = 'Welcome, stranger!' ;;
  *) exit 1 ;;
esac
