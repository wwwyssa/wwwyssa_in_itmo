package dto;

import jakarta.json.bind.annotation.JsonbNillable;

public class CoordinatesData {
    public Long id;
    @JsonbNillable
    public Long ownerId;
    @JsonbNillable
    public String ownerUsername;
    public Float x;
    public Float y;
}
