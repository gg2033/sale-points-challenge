package com.gennari.demo.repository;

import com.gennari.demo.model.entity.Accreditation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccreditationRepository extends JpaRepository<Accreditation, Long> {

    List<Accreditation> findBySalePointIdOrderByReceptionDateDesc(Integer salePointId);

    List<Accreditation> findAllByOrderByReceptionDateDesc();
}
