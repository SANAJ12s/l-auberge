export class LastNightSummary {
  constructor(night, servings, departures, shift) {
    this.night = night
    this.servings = servings // [{ existenceNumber, foodType, required, received }]
    this.departures = departures // [{ existenceNumber, cause }]
    // staffingPolicy / freshnessPolicy are null when no shift was run;
    // housekeeping [{ staffSpeciesRequired, roomNumbers, occupants, staffName }] (staffName null: nobody cleaned),
    // reserves [{ foodType, demand, cooks, capacity, freshnessKeeper, stockAtServiceTime }],
    // resting / exhausted: employee names.
    this.shift = shift
  }
}
