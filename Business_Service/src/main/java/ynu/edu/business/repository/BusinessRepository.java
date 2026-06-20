package ynu.edu.business.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ynu.edu.entity.Business;

import java.util.List;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Integer> {

    List<Business> findByOrderTypeId(Integer orderTypeId);

    List<Business> findAllByOrderByBusinessId();
}
