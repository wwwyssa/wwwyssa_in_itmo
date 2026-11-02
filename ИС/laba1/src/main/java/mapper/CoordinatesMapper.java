package mapper;

import dto.CoordinatesData;
import model.Coordinates;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "jakarta-cdi", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CoordinatesMapper {
    @Mapping(target = "ownerUsername", source = "coordinates.owner.username")
    CoordinatesData toData(Coordinates coordinates);

    @Mapping(target = "ownerUsername", source = "ownerUsername")
    CoordinatesData toData(Coordinates coordinates, String ownerUsername);
}
