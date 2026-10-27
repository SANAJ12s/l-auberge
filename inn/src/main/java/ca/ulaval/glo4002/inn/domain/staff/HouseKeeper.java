package ca.ulaval.glo4002.inn.domain.staff;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Species;

import java.util.List;

public record HouseKeeper (
        List<Species> staffSpeciesRequired,
        List<RoomNumber> roomNumbers,
        int occupants,
        String staffName
){

}
