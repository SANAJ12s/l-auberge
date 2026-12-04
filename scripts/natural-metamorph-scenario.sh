#!/usr/bin/env bash
# A metamorph alone in its natural form, then the fattest Merfolk arrives on the night YOU press.
#
# Run on a fresh inn (night 0). The script runs nights 1 and 2 itself:
#   night 1  Fac's booking executes (a stay starts the night after its booking).
#   night 2  Fac arrives alone. Nobody to copy: it targets its natural form, already in force -> UNCHANGED,
#            room 1 (standard / normal / temperate), currentForm METAMORPH, copiedFrom null.
#            Baleinor's booking executes this night, for night 3.
# Then press "next night" in the UI (night 3):
#   step 1  Baleinor (Merfolk, 400 kg) arrives in room 3 (humid / light / cold).
#   step 5  He is the heaviest non-metamorph present: Fac targets the Merfolk form, room 1 doesn't suit it,
#           room 3 has free places -> MOVED to room 3, METAMORPH > MERFOLK, copied from EX-400.
set -euo pipefail

INN_URL="${INN_URL:-http://localhost:9091}"

post() {
  local path="$1" body="$2"
  local status
  status=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$INN_URL$path" -H 'Content-Type: application/json' -d "$body")
  echo "POST $path -> $status"
}

next_night() {
  curl -s -X POST "$INN_URL/nights" -H 'Content-Type: application/json' -d '{"staffingPolicy":"HOUSEKEEPING_FIRST"}'
  echo
}

night=$(curl -s "$INN_URL/inn" | grep -o '"currentNight":[0-9]*' | cut -d: -f2 || true)
if [ "${night:-0}" != "0" ]; then
  echo "The inn is at night $night: restart it on a fresh state first." >&2
  exit 1
fi

echo "== Rooms: room 1 for the natural form (Quidam requirements), room 3 for Merfolks"
post /rooms '{"roomNumber":1,"atmosphere":"STANDARD","gravity":"NORMAL","temperature":"TEMPERATE","capacity":2}'
post /rooms '{"roomNumber":3,"atmosphere":"HUMID","gravity":"LIGHT","temperature":"COLD","capacity":2}'

echo "== Food (delivered on night 2, when Fac arrives)"
post /orders '{"foodType":"PLANT","quantity":100,"deliveryDelay":1}'
post /orders '{"foodType":"MEAT","quantity":40,"deliveryDelay":1}'

echo "== Staff: housekeepers for both rooms, plant cooks for the herbivores to come, a meat cook, spares"
post /staff '{"staffName":"Quentin","species":"QUIDAM"}'
post /staff '{"staffName":"Quartz","species":"QUIDAM"}'
post /staff '{"staffName":"Corail","species":"MERFOLK"}'
post /staff '{"staffName":"Ecume","species":"MERFOLK"}'
post /staff '{"staffName":"Fougere","species":"PLANTAGENET"}'
post /staff '{"staffName":"Lierre","species":"PLANTAGENET"}'
post /staff '{"staffName":"Braise","species":"PYROPHORE"}'

echo "== The metamorph"
post /stays '{"existenceNumber":"EX-300","travellerName":"Fac","species":"METAMORPH","massKg":70,"homeDimension":"NIMBE","package":"COMFORT","nights":6}'

echo "== Night 1 (Fac's booking executes)"
next_night

echo "== The fattest Merfolk, booked during night 2 for night 3"
post /stays '{"existenceNumber":"EX-400","travellerName":"Baleinor","species":"MERFOLK","massKg":400,"homeDimension":"HYLEE","package":"ROYAL","nights":5}'

echo "== Night 2 (Fac arrives alone and stays in its natural form)"
next_night

echo "== Present travellers"
curl -s "$INN_URL/inn/travellers"
echo
echo "== Night 2 transformations and departures"
curl -s "$INN_URL/nights/last" | grep -o '"departures":\[[^]]*\]\|"transformations":\[[^]]*\]'
echo
echo "Done. Press next night: Fac should become a Merfolk in room 3, copied from EX-400."
