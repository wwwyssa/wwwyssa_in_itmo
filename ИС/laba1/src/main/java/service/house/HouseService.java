package service.house;

import dto.HouseData;
import dto.HouseRequest;
import dto.PageData;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import mapper.HouseMapper;
import model.House;
import repository.FlatRepository;
import repository.HouseRepository;
import repository.UserRepository;
import service.auth.JwtService;
import service.exception.BadRequestException;
import service.exception.ForbiddenException;
import service.exception.NotFoundException;
import service.notification.ChangeNotifier;
import service.pagination.PageRequest;

@Stateless
public class HouseService {
    @Inject
    private HouseMapper houseMapper;
    @EJB
    private HouseRepository houseRepository;
    @EJB
    private ChangeNotifier changeNotifier;
    @EJB
    private UserRepository userRepository;
    @EJB
    private FlatRepository flatRepository;

    public HouseData create(HouseRequest request, JwtService.Identity identity) {
        validate(request);
        House house = new House();
        house.setOwner(userRepository.getReference(identity.userId()));
        applyChanges(house, request);
        houseRepository.persist(house);
        houseRepository.flush();
        changeNotifier.changed();
        return houseMapper.toData(house, identity.username());
    }

    public HouseData find(long id) {
        return houseMapper.toData(requireHouse(id));
    }

    public HouseData update(long id, HouseRequest request, JwtService.Identity identity) {
        House house = requireHouse(id);
        requireOwner(house, identity.userId());
        validate(request);
        applyChanges(house, request);
        houseRepository.flush();
        changeNotifier.changed();
        return houseMapper.toData(house, identity.username());
    }

    public HouseData delete(long id, JwtService.Identity identity) {
        House house = requireHouse(id);
        requireOwner(house, identity.userId());
        houseRepository.lockForDelete(house);
        flatRepository.removeByHouse(id);
        flatRepository.flush();
        HouseData deleted = houseMapper.toData(house, identity.username());
        houseRepository.remove(house);
        houseRepository.flush();
        changeNotifier.changed();
        return deleted;
    }

    private House requireHouse(long id) {
        if (id <= 0) {
            throw new BadRequestException("id must be positive");
        }
        House house = houseRepository.find(id);
        if (house == null) {
            throw new NotFoundException("house not found");
        }
        return house;
    }

    public PageData<HouseData> list(PageRequest page, String name) {
        return houseRepository.list(page, name).map(houseMapper::toData);
    }

    private void requireOwner(House house, long userId) {
        if (house.getOwnerId() == null || house.getOwnerId() != userId) {
            throw new ForbiddenException("Можно изменять и удалять только свои дома");
        }
    }

    private void validate(HouseRequest request) {
        if (request == null || request.name == null) {
            throw new BadRequestException("house name is required");
        }
        if (request.year == null || request.year <= 0) {
            throw new BadRequestException("house year must be positive");
        }
        if (request.numberOfFloors == null || request.numberOfFloors <= 0) {
            throw new BadRequestException("numberOfFloors must be positive");
        }
    }

    private void applyChanges(House house, HouseRequest request) {
        house.setName(request.name);
        house.setYear(request.year);
        house.setNumberOfFloors(request.numberOfFloors);
    }
}
