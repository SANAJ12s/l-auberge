#!/usr/bin/env bash
# Follow-up to metamorph-scenario.sh: books the heaviest traveller yet, a Merfolk, so that both metamorphs copy him.
#
# A queued booking only executes during the next night, and the guest arrives the night after that. So this script
# queues the actions and runs ONE night itself (the booking night). Then press "next night" in the UI: that is the
# night he arrives and the metamorphs transform.
#
# On the night you press:
#   step 1  Baleinor (Merfolk, 400 kg) arrives in room 3 (humid / light / cold).
#   step 2  Room 3 is occupied, so a Merfolk housekeeper cleans it; the kitchen is sized on last night's forms
#           (plant demand 13 -> Plantagenet cooks give 18-20).
#   step 5  Baleinor is now the heaviest non-metamorph: Fac then Simile (name order) target the Merfolk form.
#           Neither room 1 nor room 2 suits a Merfolk, room 3 has free places: both MOVE to room 3.
#   step 6  Both eat plant now: demand 16, still within the plant cooks' capacity, so nobody leaves UNDERFED.
set -euo pipefail

INN_URL="${INN_URL:-http://localhost:9091}"

post() {
  local path="$1" body="$2"
  local status
  status=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$INN_URL$path" -H 'Content-Type: application/json' -d "$body")
  echo "POST $path -> $status"
}

echo "== Merfolk room: him plus both metamorphs, with a spare place"
post /rooms '{"roomNumber":3,"atmosphere":"HUMID","gravity":"LIGHT","temperature":"COLD","capacity":4}'

echo "== Staff: Merfolks to clean room 3, Plantagenets to cook the extra plant"
post /staff '{"staffName":"Corail","species":"MERFOLK"}'
post /staff '{"staffName":"Ecume","species":"MERFOLK"}'
post /staff '{"staffName":"Fougere","species":"PLANTAGENET"}'
post /staff '{"staffName":"Lierre","species":"PLANTAGENET"}'
post /staff '{"staffName":"Mousse","species":"PLANTAGENET"}'

echo "== Plant restock (a Merfolk is a herbivore), delivered on the night you press"
post /orders '{"foodType":"PLANT","quantity":80,"deliveryDelay":1}'

echo "== The fattest Merfolk"
post /stays '{"existenceNumber":"EX-400","travellerName":"Baleinor","species":"MERFOLK","massKg":400,"homeDimension":"HYLEE","package":"ROYAL","nights":5}'

echo "== Booking night (the actions above execute; Baleinor is BOOKED for the night after)"
curl -s -X POST "$INN_URL/nights" -H 'Content-Type: application/json' -d '{"staffingPolicy":"HOUSEKEEPING_FIRST"}'
echo
curl -s "$INN_URL/travellers/EX-400" | grep -o '"status":"[A-Z]*"[^}]*"firstNight":[0-9]*'

echo "Done. Press next night: Fac and Simile should become Merfolks in room 3, copied from EX-400."
