package ku.restaurant.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ku.restaurant.entity.Restaurant;

@Repository 
public interface RestaurantRepository extends JpaRepository<Restaurant, Integer>{
    
}
