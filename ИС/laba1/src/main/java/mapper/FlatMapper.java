package mapper;

import dto.FlatData;
import model.Flat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "jakarta-cdi", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface FlatMapper {
    @Mapping(target = "ownerUsername", source = "flat.owner.username")
    @Mapping(target = "coordinatesId", source = "flat.coordinates.id")
    @Mapping(target = "x", source = "flat.coordinates.x")
    @Mapping(target = "y", source = "flat.coordinates.y")
    @Mapping(target = "houseId", source = "flat.house.id")
    @Mapping(target = "houseName", source = "flat.house.name")
    @Mapping(target = "houseYear", source = "flat.house.year")
    @Mapping(target = "houseNumberOfFloors", source = "flat.house.numberOfFloors")
    FlatData toData(Flat flat);

    @Mapping(target = "ownerUsername", source = "ownerUsername")
    @Mapping(target = "coordinatesId", source = "flat.coordinates.id")
    @Mapping(target = "x", source = "flat.coordinates.x")
    @Mapping(target = "y", source = "flat.coordinates.y")
    @Mapping(target = "houseId", source = "flat.house.id")
    @Mapping(target = "houseName", source = "flat.house.name")
    @Mapping(target = "houseYear", source = "flat.house.year")
    @Mapping(target = "houseNumberOfFloors", source = "flat.house.numberOfFloors")
    FlatData toData(Flat flat, String ownerUsername);
}
