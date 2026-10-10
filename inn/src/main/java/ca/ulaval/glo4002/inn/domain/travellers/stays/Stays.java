package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.util.ArrayList;

public class Stays extends ArrayList<Stay> {

    public void addStay(Stay stay) {
        this.addLast(stay);
    }
}
