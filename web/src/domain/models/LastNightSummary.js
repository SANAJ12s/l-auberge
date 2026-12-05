export class LastNightSummary {
  constructor(night, servings, departures, shift, transformations = []) {
    this.night = night
    this.servings = servings // [{ existenceNumber, foodType, required, received }]
    this.departures = departures // [{ existenceNumber, cause }]
    // staffingPolicy / freshnessPolicy are null when no shift was run;
    // housekeeping [{ staffSpeciesRequired, roomNumbers, occupants, staffName }] (staffName null: nobody cleaned),
    // reserves [{ foodType, demand, cooks, capacity, freshnessKeeper, stockAtServiceTime }],
    // resting / exhausted: employee names.
    this.shift = shift
    // One per metamorph present, in the order the inn processed them (name, then existence number):
    // [{ existenceNumber, previousForm, targetForm, copiedFrom, previousRoom, newRoom, outcome }]
    // copiedFrom is null when the target is the natural form; outcome is UNCHANGED, STAYED, MOVED or BLOCKED.
    this.transformations = transformations
  }
}
