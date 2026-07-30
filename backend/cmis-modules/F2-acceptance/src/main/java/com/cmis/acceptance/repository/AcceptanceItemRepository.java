package com.cmis.acceptance.repository;

import com.cmis.acceptance.entity.AcceptanceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AcceptanceItemRepository extends JpaRepository<AcceptanceItem, Long> {
}