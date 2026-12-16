package ku.restaurant.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ku.restaurant.dto.RestaurantRequest;
import ku.restaurant.entity.Restaurant;
import ku.restaurant.repository.RestaurantRepository;

@Service
public class RestaurantService {

    Logger logger = LoggerFactory.getLogger(RestaurantService.class);

    private RestaurantRepository repository;

    @Autowired
    public RestaurantService(RestaurantRepository repository) {
        this.repository = repository;
    }

    // Lab 6: paginated replacement for getAll()
    public Page<Restaurant> getRestaurantsPage(PageRequest pageRequest) {
        return repository.findAll(pageRequest);
    }

    public Restaurant getRestaurantById(UUID id) {
        return repository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Restaurant not found"));
    }

    public Restaurant getRestaurantByName(String name) {
        return repository.findByName(name).orElseThrow(() ->
                new EntityNotFoundException("Restaurant not found"));
    }

    public List<Restaurant> getRestaurantByLocation(String location) {
        return repository.findByLocation(location);
    }

    public Restaurant create(RestaurantRequest request) {
        if (repository.existsByName(request.getName()))
            throw new EntityExistsException("Restaurant name already exists");

        Restaurant restaurant = new Restaurant();
        restaurant.setName(request.getName());
        restaurant.setRating(request.getRating());
        restaurant.setLocation(request.getLocation());
        restaurant.setCreatedAt(Instant.now());
        Restaurant saved = repository.save(restaurant);

        logger.info("{} created restaurant {} ({})", currentUser(), saved.getName(), saved.getId());
        return saved;
    }

    public Restaurant update(RestaurantRequest requestBody) {
        if (requestBody.getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Restaurant id is required");

        Restaurant record = getRestaurantById(requestBody.getId());

        // renaming onto another restaurant's name would break the unique constraint
        if (!record.getName().equals(requestBody.getName())
                && repository.existsByName(requestBody.getName()))
            throw new EntityExistsException("Restaurant name already exists");

        record.setName(requestBody.getName());
        record.setRating(requestBody.getRating());
        record.setLocation(requestBody.getLocation());
        Restaurant saved = repository.save(record);

        logger.info("{} updated restaurant {} ({})", currentUser(), saved.getName(), saved.getId());
        return saved;
    }

    public Restaurant delete(UUID id) {
        Restaurant record = getRestaurantById(id);
        repository.deleteById(id);

        logger.info("{} deleted restaurant {} ({})", currentUser(), record.getName(), id);
        return record;
    }

    // Lab 5 homework: audit who changed the data
    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? "unknown" : auth.getName();
    }
}
