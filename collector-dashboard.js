package scrap.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import scrap.project.model.Collector;
import java.util.Optional;

public interface CollectorRepository extends JpaRepository<Collector, Long> {
    Optional<Collector> findByEmail(String email);
}
