package Team2.Global;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class DatabasePool {

	String url = "";
	String id = "";
	String pw = "";

	private final int poolSize = 10;
	private BlockingQueue<Connection> connectionPool;// 컨넥숀풀

	public DatabasePool(String url, String id, String pw) {
		super();
		this.url = url;
		this.id = id;
		this.pw = pw;
	}

	public boolean init() {

		try {
			Class.forName("oracle.jdbc.OracleDriver");
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		try {

			connectionPool = new ArrayBlockingQueue<>(poolSize);

			for (int i = 0; i < poolSize; i++) {
				// 죄다 연결
				connectionPool.add(newConn());

			}

			System.out.println("데이터 베이스에 연결되었습니다.!");
			return true;

		} catch (SQLException e) {
			System.out.println("데이터 베이스 연결에 실패했습니다.");
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}

	}

	private Connection newConn() throws SQLException {
		Connection conn = DriverManager.getConnection(url, id, pw);
		;
		conn.setAutoCommit(false);
		return conn;

	}

	public Connection getConnection() throws InterruptedException, SQLException {

		Connection conn = connectionPool.take();

		try {
			if (conn.isClosed() || !conn.isValid(5)) {
				conn = newConn();
			}
			return conn;

		} catch (SQLException e) {
			try {
				conn.close();
			} catch (Exception e1) {

			}
			throw e;
		}

	}

	public void freeConnection(Connection conn) throws SQLException {

		if (conn == null)
			return;

		if (conn.isClosed() || !conn.isValid(5)) {

			try {
				conn.close();

			} catch (Exception e) {

			}
			return;
		}

		// 반환 실패시 연결 끊기/
		if (!connectionPool.offer(conn)) {

			try {
				conn.close();
			} catch (Exception e) {

			}

		}

	}

	public void closeAll() {

		Connection conn;
		while ((conn = connectionPool.poll()) != null) {

			try {

				conn.close();
				// ㅇ녀결해제

			} catch (Exception ea) {
				System.out.println("내부 데이터베이스 연결 해제에 실패했습니다!!");
				ea.printStackTrace();
			}
		}

	}

}
