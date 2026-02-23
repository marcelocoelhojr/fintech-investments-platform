package com.fintech.investment.repository;

import com.fintech.investment.model.Investment;
import com.fintech.investment.model.InvestmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    List<Investment> findByType(InvestmentType type);

    List<Investment> findByUserId(Long userId);

    List<Investment> findByUserIdAndType(Long userId, InvestmentType type);

    Optional<Investment> findByIdAndUserId(Long id, Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);
}
