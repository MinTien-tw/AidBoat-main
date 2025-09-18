package com.example.AidLink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.Inventory;

public interface InventoryRepository extends JpaRepository<Inventory, Integer> {
	@Query("SELECT d FROM Inventory d WHERE d.demandItems.id = :demandItemsId")
	List<Inventory> findByDemandItemsId(@Param("demandItemsId") Integer demandItemsId);

	@Query("SELECT d FROM Inventory d WHERE d.demandItems.demands.id = :demandsId")
	List<Inventory> findByDemandsId(@Param("demandsId") Integer demandsId);
}
