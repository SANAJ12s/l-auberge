package ca.ulaval.glo4002.inn.interfaces.rest.dto.response;


import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StaffResponse {

    public String staffName;
    public String species;
    public int consecutiveNights;
    public boolean exhausted;
    public String currentPost;
    public String currentFoodType;

    public StaffResponse(@JsonProperty(value = "staffName", required = true) String staffName,
            @JsonProperty(value = "species", required = true) String species,
            @JsonProperty(value = "consecutiveNights", required = true) int consecutiveNights,
            @JsonProperty(value = "exhausted", required = true) boolean exhausted,
            @JsonProperty(value = "currentPost", required = true) String currentPost,
            @JsonProperty(value = "currentFoodType", required = true) String currentFoodType){
        this.staffName = staffName;
        this.species = species;
        this.consecutiveNights = consecutiveNights;
        this.exhausted = exhausted;
        this.currentPost = currentPost;
        this.currentFoodType = currentFoodType;
    }
}

