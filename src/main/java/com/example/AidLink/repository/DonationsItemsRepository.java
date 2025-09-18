package com.example.AidLink.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.Donations;
import com.example.AidLink.entity.DonationsItems;
import com.example.AidLink.entity.Users;

public interface DonationsItemsRepository extends JpaRepository<DonationsItems, Integer> {

	@Query("SELECT d FROM DonationsItems d " + "WHERE d.reviewStatus = 0 AND d.demandItem.demands.user.id = :charityId")
	List<DonationsItems> findByReviewStatus(@Param("charityId") UUID charityId);

	@Query("SELECT d FROM DonationsItems d "
			+ "WHERE d.reviewStatus != 0 AND d.demandItem.demands.user.id = :charityId")
	List<DonationsItems> findByNoReviewStatus(@Param("charityId") UUID charityId);

	@Query("SELECT d FROM DonationsItems d " + "WHERE d.reviewStatus = 1 "
			+ "AND d.distributionStatus IN ('待分發', '分發中')")
	List<DonationsItems> findDonationWithDistribution();

	@Query("SELECT d FROM DonationsItems d " + "WHERE d.reviewStatus = 1 "
			+ "AND ( (d.distributionStatus = '分發完畢' AND d.feedback IS NOT NULL) "
			+ "OR (d.distributionStatus = '發生意外' AND d.distributionAccident IS NOT NULL) )")
	List<DonationsItems> findDonationWithFeedback();

	@Query("SELECT d FROM DonationsItems d " + "WHERE d.reviewStatus = 1 "
			+ "AND ( (d.distributionStatus = '分發完畢' AND d.feedback IS NULL) "
			+ "OR (d.distributionStatus = '發生意外' AND d.distributionAccident IS NULL) )")
	List<DonationsItems> findDonationWithNoFeedback();

	List<DonationsItems> findByDonationsIn(List<Donations> donations);

	List<DonationsItems> findByDonationsId(Integer donationsId);

	@Query(value = " SELECT COUNT(DISTINCT di.fk_demand_item_id) AS total_unique_count FROM donations_items AS di "
			+ " INNER JOIN donations AS d ON di.fk_donations_id = d.id " + " WHERE di.review_status = 1 "
			+ " AND d.fk_users_id = :#{#users.id}", nativeQuery = true)
	Integer findUniqueByReviewStatus(@Param("users") Users user);

	@Query("SELECT DISTINCT d.donations.user.id FROM DonationsItems d " + "WHERE  d.demandItem.demands.id = :demandId")
	List<UUID> findDistinctUserIdsByDemandId(@Param("demandId") Integer demandId);

}
