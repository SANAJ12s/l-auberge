#!/usr/bin/env bash
# Metamorph scenario: puts two metamorphs in the inn next to a heavy Menhir, then runs the nights.
#
# Usage (inn running on a fresh state, e.g. in-memory persistence):
#   ./scripts/metamorph-scenario.sh            # runs 2 nights
#   NIGHTS=1 INN_URL=http://localhost:9091 ./scripts/metamorph-scenario.sh
#
# What to expect after night 1 (spec 6-META, example 2):
#   - Basaltazar (Menhir, 200 kg) is the heaviest non-metamorph present: both metamorphs target the Menhir form.
#   - Fac (70 kg) is processed first (name order): room 1 doesn't suit a Menhir, room 2 has one free place,
#     so Fac MOVES to room 2 and becomes a Menhir (eats mineral, walks as a Menhir in the inn scene).
#   - Simile (90 kg) finds no Menhir room with a free place: BLOCKED, stays a Quidam-looking omnivore in room 1.
#   - Aliqua (Quidam) is never copied: she is lighter than Basaltazar.
# After night 2: Fac's outcome is UNCHANGED (still Menhir), Simile is BLOCKED again.
set -euo pipefail

INN_URL="${INN_URL:-http://localhost:9091}"
NIGHTS="${NIGHTS:-2}"

post() {
  local path="$1" body="$2"
  local status
  status=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$INN_URL$path" -H 'Content-Type: application/json' -d "$body")
  echo "POST $path -> $status"
}

night=$(curl -s "$INN_URL/inn" | grep -o '"currentNight":[0-9]*' | cut -d: -f2 || true)
if [ -n "${night:-}" ] && [ "$night" != "0" ]; then
  echo "Warning: the inn is already at night $night; rooms and names below may clash with existing data." >&2
fi

echo "== Rooms"
# Room 1 suits Quidams and metamorphs in natural form; room 2 suits Menhirs and holds only 2.
post /rooms '{"roomNumber":1,"atmosphere":"STANDARD","gravity":"NORMAL","temperature":"TEMPERATE","capacity":4}'
post /rooms '{"roomNumber":2,"atmosphere":"STANDARD","gravity":"HEAVY","temperature":"COLD","capacity":2}'

echo "== Food (delivered at step 3 of night 1)"
post /orders '{"foodType":"PLANT","quantity":60,"deliveryDelay":1}'
post /orders '{"foodType":"MEAT","quantity":60,"deliveryDelay":1}'
post /orders '{"foodType":"MINERAL","quantity":60,"deliveryDelay":1}'

echo "== Staff (housekeepers for both ambiances, cooks for every food)"
post /staff '{"staffName":"Quentin","species":"QUIDAM"}'   # cleans room 1
post /staff '{"staffName":"Quinoa","species":"QUIDAM"}'    # cooks plant
post /staff '{"staffName":"Quartz","species":"QUIDAM"}'    # spare
post /staff '{"staffName":"Magma","species":"MENHIR"}'     # cleans room 2
post /staff '{"staffName":"Granit","species":"MENHIR"}'    # cooks mineral (12)
post /staff '{"staffName":"Braise","species":"PYROPHORE"}' # cooks meat (10)

echo "== Stays (arrive on night 1)"
post /stays '{"existenceNumber":"EX-100","travellerName":"Basaltazar","species":"MENHIR","massKg":200,"homeDimension":"TESSELLE","package":"COMFORT","nights":5}'
post /stays '{"existenceNumber":"EX-200","travellerName":"Aliqua","species":"QUIDAM","massKg":60,"homeDimension":"SALARIA","package":"COMFORT","nights":5}'
post /stays '{"existenceNumber":"EX-300","travellerName":"Fac","species":"METAMORPH","massKg":70,"homeDimension":"NIMBE","package":"COMFORT","nights":5}'
post /stays '{"existenceNumber":"EX-301","travellerName":"Simile","species":"METAMORPH","massKg":90,"homeDimension":"NIMBE","package":"COMFORT","nights":5}'

for ((i = 1; i <= NIGHTS; i++)); do
  echo "== Night"
  curl -s -X POST "$INN_URL/nights" -H 'Content-Type: application/json' -d '{"staffingPolicy":"HOUSEKEEPING_FIRST"}'
  echo
done

echo "== Present travellers (currentForm / copiedFrom)"
curl -s "$INN_URL/inn/travellers"
echo
echo "== Last night's transformations and departures"
curl -s "$INN_URL/nights/last" | grep -o '"departures":\[[^]]*\]\|"transformations":\[.*\]'
echo
