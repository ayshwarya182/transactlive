
package com.transactive.repository;

import com.transactive.entity.Beneficiary;
import com.transactive.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    List<Beneficiary> findByUser(User user);
}
