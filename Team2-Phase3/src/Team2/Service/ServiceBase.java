package Team2.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

import Team2.Global.DatabasePool;

public class ServiceBase {
	DatabasePool databasePool;
	public ServiceBase(DatabasePool databasePool) {
		this.databasePool =  Objects.requireNonNull(
				databasePool, "databasePool는 null일 수 없습니다.");
	}
	
	protected Connection getConnection() throws InterruptedException, SQLException{
	
		return this.databasePool.getConnection();
		
	}
	
	protected void freeConnection(Connection conn) throws Exception {
		
		if(conn==null)
			System.out.println("심각 ---> conn이 null 입니다.");
		this.databasePool.freeConnection(conn);
		
		
	}
	
	protected void commit(Connection conn) throws Exception {
		if(conn==null)
			System.out.println("심각 ---> conn이 null 입니다.");
		conn.commit();
	}
	
	protected void rollback(Connection conn) throws Exception {
		if(conn==null)
			System.out.println("심각 ---> conn이 null 입니다.");
		conn.rollback();
	}

}
