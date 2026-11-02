package mapper;

import dto.HouseData;
import model.House;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "jakarta-cdi", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface HouseMapper {
    @Mapping(target = "ownerUsername", source = "house.owner.username")
    HouseData toData(House house);

    @Mapping(target = "ownerUsername", source = "ownerUsername")
    HouseData toData(House house, String ownerUsername);
}
