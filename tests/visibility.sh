#!/bin/bash
# visibility.sh: from Android 11 an app sees the others only if it is old enough, if it asks for all, or if its manifest names them in <queries>.
# Three small apps of those kinds each say what they see in their log; a neighbour that is installed stands for the others in all three runs.
cd "$(dirname "$0")/.."
for d in hidden eye eyeall eyenone; do
    [ -f target/$d.apk ] && [ -z "$(find tests/$d tests/apk.sh -newer target/$d.apk -type f)" ] || bash tests/apk.sh tests/$d target/$d.apk > /dev/null || exit 1
done
D=$(mktemp -d); E=
seen() { rm -rf $D/data; timeout ${T:-120} target/${P:-quick}/tinydroid target/$1.apk --sys ${SYS:-image} --data $D/data --locale en-US --app target/hidden.apk --log 3 --script "wait 4000" > $D/log 2>&1; grep -a "Eye: " $D/log | head -1; }
check() { n=$1; a=$2; w=$3; v="$(seen $a)"; case "$v" in *hidden=$w*) echo "$n: ok";; *) echo "$n: FAILED, got $(echo "$v" | head -1), want hidden=$w"; E=1;; esac; }
check "before Android 11" eye true
check "asks for all" eyeall true
check "under the rules" eyenone false
rm -rf $D; [ -z "$E" ] || exit 1
