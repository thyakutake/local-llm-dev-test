set -eu
case "$1" in
  named) test "$(bash tests/005-controller-smoke/format.sh Ada)" = 'Greetings, Ada!' ;;
  empty) test "$(bash tests/005-controller-smoke/format.sh)" = 'Greetings, stranger!'
         test "$(bash tests/005-controller-smoke/format.sh '')" = 'Greetings, stranger!' ;;
  *) exit 1 ;;
esac
