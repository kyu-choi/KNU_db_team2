package Team2.Phase2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import Team2.DTO.DNoticeDTO;
import Team2.Global.DatabasePool;
import Team2.Phase2.DTO.PhaseQuery10DTO;
import Team2.Phase2.DTO.PhaseQuery11DTO;
import Team2.Phase2.DTO.PhaseQuery1DTO;
import Team2.Phase2.DTO.PhaseQuery2DTO;
import Team2.Phase2.DTO.PhaseQuery3DTO;
import Team2.Phase2.DTO.PhaseQuery4DTO;
import Team2.Phase2.DTO.PhaseQuery5DTO;
import Team2.Phase2.DTO.PhaseQuery6DTO;
import Team2.Phase2.DTO.PhaseQuery7DTO;
import Team2.Phase2.DTO.PhaseQuery8DTO;
import Team2.Phase2.DTO.PhaseQuery9DTO;
import Team2.Repository.RepositoryBase;

public class PhaseRepository extends RepositoryBase{
	



	public PhaseRepository() {
		super();
		// TODO Auto-generated constructor stub
	}




	/***
	 * 
	 * managementUnitId 유닛에 대해서만
		시스템의 각 자원에 대해 소속 관리 유닛의 생성자 이름을조회 한다.
		
	 * @return
	 * @throws SQLException
	 */
	public List<PhaseQuery2DTO> query2(Connection conn, long managementUnitId) throws SQLException {
		

		List<PhaseQuery2DTO> results =new LinkedList<PhaseQuery2DTO>();
		
		PreparedStatement st = conn.prepareStatement("""
				
			SELECT K_R.Resource_id,
			       K_R.Name,
			       K_U.Name AS CreatorName
			FROM KNU_RESOURCE K_R,
			     MANAGEMENT_UNIT M_U,
			     KNU_USER K_U
			WHERE K_R.Management_unit_id = M_U.Unit_id
			  AND M_U.Creator_user_id = K_U.User_id
			  AND M_U.Unit_id = ?
			
			""");
		st.setLong(1, managementUnitId);
		

		
		ResultSet rs = st.executeQuery();
		
		while(rs.next()) {
			results.add(new PhaseQuery2DTO(
						rs.getInt(1),
						rs.getString(2),
						rs.getString(3)
					));
			}
		rs.close();
		st.close();
		
		return results;
		
	}
	
	
	
	
	/***
	 * 제일 많은 인원수를 가지고 있는 관리 유닛을 출력한다. (다만 인원수 순서대로 오름차순, 내림차순 정렬 설정 가능)
	 * @return
	 * @throws SQLException 
	 */
	public List<PhaseQuery4DTO> query4(Connection conn,boolean isASC) throws SQLException {
		

		List<PhaseQuery4DTO> results =new LinkedList<PhaseQuery4DTO>();
		
		String type = isASC?" ASC":" DESC";
		PreparedStatement st = conn.prepareStatement("""	
			SELECT * 
			FROM (
			    SELECT M_1.Management_unit_id,
			           COUNT(*) AS Member_count
			    FROM MEMBERSHIP M_1 
			    GROUP BY M_1.Management_unit_id
			) M_E 
			WHERE M_E.Member_count = (
			    SELECT MAX(COUNT(*)) AS MAX_VALUE
			    FROM MEMBERSHIP M_I
			    GROUP BY M_I.Management_unit_id
			) order by Member_count """ + type);
		//st.setInt(1, managementUnitId);
		

		
		ResultSet rs = st.executeQuery();
		
		while(rs.next()) {
			results.add(new PhaseQuery4DTO(
						rs.getInt(1),
						rs.getInt(2)
					));
			}
		rs.close();
		st.close();
		
		return results;
		
	}
	
	
	
	
	/***
	 * 생성자가 userStatus(기본 ACTIVE) 상태인 관리 유닛의 ID와 이름을 조회한다.
	 * @return
	 * @throws SQLException 
	 */
	public List<PhaseQuery6DTO> query6(Connection conn,String userStatus) throws SQLException {
		
		List<PhaseQuery6DTO> results =new LinkedList<PhaseQuery6DTO>();
		
		PreparedStatement st = conn.prepareStatement("""
			
			SELECT M_U.Unit_id, M_U.Name
			FROM  MANAGEMENT_UNIT M_U
			WHERE M_U.Creator_user_id IN (
			    SELECT K_N.User_id 
			    FROM KNU_USER K_N
			    WHERE K_N.User_status = ?
			)
			
			""");
		//st.setInt(1, managementUnitId);
		st.setString(1, userStatus);

		
		ResultSet rs = st.executeQuery();
		
		while(rs.next()) {
			results.add(new PhaseQuery6DTO(
						rs.getInt(1),
						rs.getString(2)
					));
			}
		rs.close();
		st.close();
		
		return results;
		
	}
	

	
	/***
	 * 관리 유닛별 반납이되거나 안된 대여 건수를 구하고,
		반납 완료 건수가 많은 순서대로 조회한다.
	 * @return
	 * @throws SQLException 
	 */
	public List<PhaseQuery9DTO> query9(Connection conn,String returnStatus) throws SQLException {
		

		List<PhaseQuery9DTO> results =new LinkedList<PhaseQuery9DTO>();
		
		PreparedStatement st = conn.prepareStatement("""

		SELECT U.Unit_id,
		       U.Name AS Unit_name,
		       COUNT(L.Loan_id) AS Returned_loan_count
		FROM MANAGEMENT_UNIT U,
		     KNU_RESOURCE K,
		     RESERVATION R,
		     LOAN L
		WHERE U.Unit_id = K.Management_unit_id
		  AND K.Resource_id = R.Resource_id
		  AND R.Reservation_id = L.Reservation_id
		  AND L.Return_status = ?
		GROUP BY U.Unit_id, U.Name
		ORDER BY Returned_loan_count DESC,
		         U.Unit_id ASC

""");
		//st.setInt(1, managementUnitId);
		st.setString(1,returnStatus);

		
		ResultSet rs = st.executeQuery();
		
		while(rs.next()) {
			results.add(new PhaseQuery9DTO(
						rs.getInt(1),
						rs.getString(2),
						rs.getInt(3)
					));
			}
		rs.close();
		st.close();
		
		return results;
		
	}
	
	
	/***
	 *-- 
	 * 예약 기록이 있는 사용자 집합에서 실제 대여 기록이 있는 사용자 집합을 MINUS하여
		'특정 날짜가 되기 전에 예약을 요청하였지만,' 실제 대여 기록이 없는 사용자를 조회한다.
	 * @return
	 * @throws SQLException 
	 */
	public List<PhaseQuery10DTO> query10(Connection conn,LocalDateTime standardDate) throws SQLException {
		

		List<PhaseQuery10DTO> results =new LinkedList<PhaseQuery10DTO>();
		
		PreparedStatement st = conn.prepareStatement("""
SELECT K_UO.User_id, 
       K_UO.Name 
FROM 
(
    SELECT K_U.User_id
     FROM RESERVATION R, 
          MEMBERSHIP M, 
          KNU_USER K_U
     WHERE R.Membership_id = M.Membership_id
     AND K_U.User_id = M.User_id
     AND R.Requested_at <=?
MINUS
    SELECT K_U.User_id
     FROM LOAN L, 
     RESERVATION R, 
     MEMBERSHIP M, 
     KNU_USER K_U
     WHERE L.Reservation_id = R.Reservation_id
     AND R.Membership_id = M.Membership_id
     AND K_U.User_id = M.User_id
) P, 
KNU_USER K_UO
WHERE P.User_id = K_UO.User_id

""");
		//st.setInt(1, managementUnitId);
		st.setTimestamp(1, Timestamp.valueOf(standardDate));

		
		ResultSet rs = st.executeQuery();
		
		while(rs.next()) {
			results.add(new PhaseQuery10DTO(
						rs.getInt(1),
						rs.getString(2)
					));
			}

		rs.close();
		st.close();
		
		return results;
		
	}
	
	/***
	 *-- 
	 * 특정 멤버십을 가진 사용자의 벌점 기록을 조회합니다.
	 * @return
	 * @throws SQLException 
	 */
	public List<PhaseQuery11DTO> query11(Connection conn,long membershipId) throws SQLException {
		

		List<PhaseQuery11DTO> results =new LinkedList<PhaseQuery11DTO>();
		
		PreparedStatement st = conn.prepareStatement("""

SELECT
	Penalty_Id,
	Point_delta,
	Reason,
	Processor_membership_id,
	Loan_id
FROM PENALTY
WHERE Penalized_membership_id = ?
ORDER BY Processed_at DESC

""");
		//st.setInt(1, managementUnitId);
		st.setLong(1, membershipId);

		
		ResultSet rs = st.executeQuery();
		
		while(rs.next()) {
			long loanIdValue = rs.getLong(5);
			Long loanId = rs.wasNull() ? null : loanIdValue;
			results.add(new PhaseQuery11DTO(
						rs.getLong(1),
						rs.getLong(2),
						rs.getString(3),
						rs.getLong(4),
						loanId
					));
			}

		rs.close();
		st.close();
		
		return results;
		
	}
	
	/////////////////////////////////////////////////////////////////
	/// 
	/// 
	
	

    /** Q1: AVAILABLE 자원을 선택적 유닛·종류 조건으로 조회한다. */
    public List<PhaseQuery1DTO> findAvailableResources(
            Connection conn, Long unitId, String resourceType) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT Resource_id, Name, Resource_type "
                        + "FROM KNU_RESOURCE "
                        + "WHERE Resource_status = 'AVAILABLE'");

        if (unitId != null) {
            sql.append(" AND Management_unit_id = ?");
        }
        if (resourceType != null) {
            sql.append(" AND Resource_type = ?");
        }

        List<PhaseQuery1DTO> results = new ArrayList<>();
        try (PreparedStatement statement = conn.prepareStatement(sql.toString())) {
            int parameterIndex = 1;
            if (unitId != null) {
                statement.setLong(parameterIndex++, unitId);
            }
            if (resourceType != null) {
                statement.setString(parameterIndex, resourceType);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(new PhaseQuery1DTO(
                            resultSet.getLong("Resource_id"),
                            resultSet.getString("Name"),
                            resultSet.getString("Resource_type")));
                }
            }
        }
        return results;
    }

    /** Q3: INNER JOIN을 유지하여 예약 기록이 있는 유닛만 집계한다. */
    public List<PhaseQuery3DTO> countReservationsByUnit(
            Connection conn, Long unitId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT U.Unit_id, U.Name AS Unit_name, "
                        + "COUNT(R.Reservation_id) AS Reservation_count "
                        + "FROM MANAGEMENT_UNIT U "
                        + "JOIN KNU_RESOURCE K ON U.Unit_id = K.Management_unit_id "
                        + "JOIN RESERVATION R ON K.Resource_id = R.Resource_id");

        if (unitId != null) {
            sql.append(" WHERE U.Unit_id = ?");
        }
        sql.append(" GROUP BY U.Unit_id, U.Name");

        List<PhaseQuery3DTO> results = new ArrayList<>();
        try (PreparedStatement statement = conn.prepareStatement(sql.toString())) {
            if (unitId != null) {
                statement.setLong(1, unitId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(new PhaseQuery3DTO(
                            resultSet.getLong("Unit_id"),
                            resultSet.getString("Unit_name"),
                            resultSet.getLong("Reservation_count")));
                }
            }
        }
        return results;
    }

    /** Q5: 취소 여부와 관계없이 예약 이력이 있는 멤버십을 조회한다. */
    public List<PhaseQuery5DTO> findMembershipsWithReservations(
            Connection conn, Long userId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT M.Membership_id, M.User_id, M.Management_unit_id "
                        + "FROM MEMBERSHIP M "
                        + "WHERE EXISTS ("
                        + "SELECT 1 FROM RESERVATION R "
                        + "WHERE R.Membership_id = M.Membership_id)");

        if (userId != null) {
            sql.append(" AND M.User_id = ?");
        }
        sql.append(" ORDER BY M.Membership_id ASC");

        List<PhaseQuery5DTO> results = new ArrayList<>();
        try (PreparedStatement statement = conn.prepareStatement(sql.toString())) {
            if (userId != null) {
                statement.setLong(1, userId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(new PhaseQuery5DTO(
                            resultSet.getLong("Membership_id"),
                            resultSet.getLong("User_id"),
                            resultSet.getLong("Management_unit_id")));
                }
            }
        }
        return results;
    }

    /** Q7: Inline View로 자원별 전체 예약 횟수를 집계한다. */
    public List<PhaseQuery7DTO> findFrequentlyReservedResources(
            Connection conn, int minimumCount) throws SQLException {
        String sql =
                "SELECT K.Resource_id, K.Name, K.Resource_type, "
                        + "X.Reservation_count "
                        + "FROM KNU_RESOURCE K "
                        + "JOIN ("
                        + "SELECT Resource_id, COUNT(*) AS Reservation_count "
                        + "FROM RESERVATION GROUP BY Resource_id"
                        + ") X ON K.Resource_id = X.Resource_id "
                        + "WHERE X.Reservation_count >= ? "
                        + "ORDER BY K.Resource_id ASC";

        List<PhaseQuery7DTO> results = new ArrayList<>();
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, minimumCount);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    results.add(new PhaseQuery7DTO(
                            resultSet.getLong("Resource_id"),
                            resultSet.getString("Name"),
                            resultSet.getString("Resource_type"),
                            resultSet.getLong("Reservation_count")));
                }
            }
        }
        return results;
    }

    /** Q8: 반납 상태와 관계없이 전체 대여 이력을 시작 시각순으로 조회한다. */
    public List<PhaseQuery8DTO> findLoanHistory(
            Connection conn, Long unitId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT K_R.Name AS ResourceName, "
                        + "L.Usage_started_at AS StartedDate, "
                        + "K_U.Name AS UserName, M_U.Name AS UnitName "
                        + "FROM LOAN L "
                        + "JOIN RESERVATION R ON L.Reservation_id = R.Reservation_id "
                        + "JOIN KNU_RESOURCE K_R ON R.Resource_id = K_R.Resource_id "
                        + "JOIN MEMBERSHIP M ON R.Membership_id = M.Membership_id "
                        + "JOIN KNU_USER K_U ON M.User_id = K_U.User_id "
                        + "JOIN MANAGEMENT_UNIT M_U "
                        + "ON K_R.Management_unit_id = M_U.Unit_id");

        if (unitId != null) {
            sql.append(" WHERE M_U.Unit_id = ?");
        }
        sql.append(" ORDER BY L.Usage_started_at ASC");

        List<PhaseQuery8DTO> results = new ArrayList<>();
        try (PreparedStatement statement = conn.prepareStatement(sql.toString())) {
            if (unitId != null) {
                statement.setLong(1, unitId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Timestamp startedTimestamp = resultSet.getTimestamp("StartedDate");
                    LocalDateTime startedDate = startedTimestamp == null
                            ? null
                            : startedTimestamp.toLocalDateTime();
                    results.add(new PhaseQuery8DTO(
                            resultSet.getString("ResourceName"),
                            startedDate,
                            resultSet.getString("UserName"),
                            resultSet.getString("UnitName")));
                }
            }
        }
        return results;
    }
	
}
