package com.example.AidLink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.dto.OtherDonationsItemDetailDTO;
import com.example.AidLink.entity.Donations;
import com.example.AidLink.entity.OtherDonationsItems;
import com.example.AidLink.entity.Users;

public interface OtherDonationsItemsRepository extends JpaRepository<OtherDonationsItems, Integer> {
		
		/** 使用 @Query 註解來撰寫自訂的 JPQL。
		 *  丟user及type做連表查詢，呼叫DTO的建構子，建立新的物件，把()裡的內容依序傳入建構子。
		 * @param user
		 * @param type
		 * @return
		 */
		@Query("SELECT  new com.example.AidLink.dto.OtherDonationsItemDetailDTO("
				+" i.otherItem, "
				+" i.quantity,"
				+ "i.unit,"
				+" d.id,"  
				+" d.continentTime )"
				+ "FROM OtherDonationsItems i JOIN i.donations d WHERE d.user = :user AND d.donationType = :type ")
		List<OtherDonationsItemDetailDTO> findItemsByUserAndDonationType(
				@Param("user") Users user, 
				@Param("type") Integer type
				);
		
		List<OtherDonationsItems> findByDonationsId(Integer donationsId);
		
		List<OtherDonationsItems> findByReviewStatus(Integer reviewStatus);
		
		@Query("SELECT d FROM OtherDonationsItems d " + "WHERE d.reviewStatus != 0 ")
		List<OtherDonationsItems> findByNoReviewStatus();
		
		List<OtherDonationsItems> findByDonationsIn(List<Donations> donations);
		
		@Query(value =" SELECT COUNT(*) AS total_unique_count FROM  other_donations_items AS odi"
				+ " INNER JOIN donations AS d ON odi.fk_donations_id = d.id "
				+ " WHERE odi.review_status = 1 "
				+ " AND d.fk_users_id = :#{#users.id}",nativeQuery = true)
		Integer findUniqueByReviewStatus(@Param("users")  Users user);
}
