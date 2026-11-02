package service.coordinates;

import dto.CoordinatesData;
import dto.CoordinatesRequest;
import dto.PageData;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import mapper.CoordinatesMapper;
import model.Coordinates;
import repository.CoordinatesRepository;
import repository.FlatRepository;
import repository.UserRepository;
import service.auth.JwtService;
import service.exception.BadRequestException;
import service.exception.ConflictException;
import service.exception.ForbiddenException;
import service.exception.NotFoundException;
import service.notification.ChangeNotifier;
import service.pagination.PageRequest;

@Stateless
public class CoordinatesService {
    @Inject
    private CoordinatesMapper coordinatesMapper;
    @EJB
    private CoordinatesRepository coordinatesRepository;
    @EJB
    private ChangeNotifier changeNotifier;
    @EJB
    private UserRepository userRepository;
    @EJB
    private FlatRepository flatRepository;

    public CoordinatesData create(CoordinatesRequest request, JwtService.Identity identity) {
        validate(request);
        Coordinates coordinates = new Coordinates();
        coordinates.setOwner(userRepository.getReference(identity.userId()));
        applyChanges(coordinates, request);
        coordinatesRepository.persist(coordinates);
        coordinatesRepository.flush();
        changeNotifier.changed();
        return coordinatesMapper.toData(coordinates, identity.username());
    }

    public CoordinatesData find(long id) {
        return coordinatesMapper.toData(requireCoordinates(id));
    }

    public CoordinatesData update(long id, CoordinatesRequest request, JwtService.Identity identity) {
        Coordinates coordinates = requireCoordinates(id);
        requireOwner(coordinates, identity.userId());
        validate(request);
        applyChanges(coordinates, request);
        coordinatesRepository.flush();
        changeNotifier.changed();
        return coordinatesMapper.toData(coordinates, identity.username());
    }

    public CoordinatesData delete(long id, JwtService.Identity identity) {
        Coordinates coordinates = requireCoordinates(id);
        requireOwner(coordinates, identity.userId());
        if (flatRepository.existsByCoordinates(id)) {
            throw new ConflictException("Нельзя удалить координаты: на них ссылаются квартиры. Сначала измените или удалите эти квартиры");
        }
        CoordinatesData deleted = coordinatesMapper.toData(coordinates, identity.username());
        coordinatesRepository.remove(coordinates);
        coordinatesRepository.flush();
        changeNotifier.changed();
        return deleted;
    }

    private Coordinates requireCoordinates(long id) {
        if (id <= 0) {
            throw new BadRequestException("id must be positive");
        }
        Coordinates coordinates = coordinatesRepository.find(id);
        if (coordinates == null) {
            throw new NotFoundException("coordinates not found");
        }
        return coordinates;
    }

    public PageData<CoordinatesData> list(PageRequest page) {
        return coordinatesRepository.list(page).map(coordinatesMapper::toData);
    }

    private void requireOwner(Coordinates coordinates, long userId) {
        if (coordinates.getOwnerId() == null || coordinates.getOwnerId() != userId) {
            throw new ForbiddenException("Можно изменять и удалять только свои координаты");
        }
    }

    private void validate(CoordinatesRequest request) {
        if (request == null || request.x == null || request.y == null
                || !Float.isFinite(request.x) || !Float.isFinite(request.y) || request.y > 249) {
            throw new BadRequestException("x and y must be finite; y must be at most 249");
        }
    }

    private void applyChanges(Coordinates coordinates, CoordinatesRequest request) {
        coordinates.setX(request.x);
        coordinates.setY(request.y);
    }
}
