package GeoGasto.persistence.repository;

import GeoGasto.persistence.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserId(Long userId);

    boolean existsByNombreIgnoreCaseAndUserId(String nombre, Long userId);

    boolean existsByNombreIgnoreCaseAndUserIdAndIdNot(String nombre, Long userId, Long id);

    void deleteByUserId(Long userId);
}
