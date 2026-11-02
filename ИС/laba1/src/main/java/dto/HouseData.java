package dto;

import jakarta.json.bind.annotation.JsonbNillable;

public class HouseData {
    public Long id;
    @JsonbNillable
    public Long ownerId;
    @JsonbNillable
    public String ownerUsername;
    public String name;
    public Long year;
    public int numberOfFloors;
}
