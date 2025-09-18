package com.example.AidLink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.DistributionItems;

public interface DistributionItemsRepository extends JpaRepository<DistributionItems, Integer> {
	
	@Query("SELECT d FROM DistributionItems d WHERE d.inventory.demandItems.demands.id = :demandsId")
	List<DistributionItems> findByDemandsId(@Param("demandsId") Integer demandsId);
}
