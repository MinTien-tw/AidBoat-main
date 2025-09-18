package com.example.AidLink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.AidLink.entity.DemandItems;

@Repository
public interface DemandItemsRepository extends JpaRepository<DemandItems, Integer> {

	@Query("SELECT d FROM DemandItems d " + "WHERE d.demands.id = :demandId AND d.item.id = :itemId")
	List<DemandItems> findByDemandIdAndItemId(@Param("demandId") Integer demandId, @Param("itemId") Integer itemId);

//	Optional<DemandItems> findByItemId(Integer itemId);

	@Query("SELECT d FROM DemandItems d WHERE d.demands.id = :demandId")
	List<DemandItems> findByDemandId(@Param("demandId") Integer demandId);

}
