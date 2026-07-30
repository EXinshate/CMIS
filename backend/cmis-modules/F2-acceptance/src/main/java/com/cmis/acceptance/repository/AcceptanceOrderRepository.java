package com.cmis.acceptance.repository;

import com.cmis.acceptance.entity.AcceptanceOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AcceptanceOrderRepository extends JpaRepository<AcceptanceOrder, Long>, JpaSpecificationExecutor<AcceptanceOrder> {
    boolean existsByOrderNo(String orderNo);
}