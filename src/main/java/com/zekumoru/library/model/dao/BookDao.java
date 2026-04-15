package com.zekumoru.library.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.zekumoru.library.connections.DbConnection;
import com.zekumoru.library.model.po.Book;

public class BookDao {
	private static final String SQL_FIND_BY_ID = "SELECT * FROM book WHERE id = ?";
	private static final String SQL_FIND_PAGE = "SELECT * FROM book ORDER BY id LIMIT ? OFFSET ?";
	private static final String SQL_COUNT_ALL = "SELECT COUNT(*) FROM book";
	
	private static final String SQL_INSERT = "INSERT INTO book (title, author) VALUES (?, ?)";
	private static final String SQL_UPDATE = "UPDATE book SET title = ?, author = ? WHERE id = ?";
	private static final String SQL_DELETE = "DELETE FROM book WHERE id = ?";
	
	@FunctionalInterface
	private interface ResultSetHandler<T> {
		T handle(ResultSet rs) throws SQLException;
	}
	
	@FunctionalInterface
	private interface StatementBinder {
		void bind(PreparedStatement ps) throws SQLException;
	}
	
    private static <T> T query(String sql, StatementBinder binder, ResultSetHandler<T> handler) {
        try (
            Connection conn = DbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            if (binder != null) binder.bind(ps);

            try (ResultSet rs = ps.executeQuery()) {
                return handler.handle(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
	
	private static Book mapBookRow(ResultSet rs) throws SQLException {
		return new Book(
			rs.getInt("id"),
			rs.getString("title"),
			rs.getString("author")
		);
	}

	public Book findById(int id) {
		return query(SQL_FIND_BY_ID, ps -> ps.setInt(1, id), rs -> {
			if (rs.next()) return mapBookRow(rs);
			return null;
		});
	}
	
	public List<Book> findPage(int page, int size) {
		int offset = (page - 1) * size;
		
		return query(SQL_FIND_PAGE, ps -> {
			ps.setInt(1, size);
			ps.setInt(2, offset);
		}, rs -> {
			List<Book> books = new ArrayList<>();
			while (rs.next()) books.add(mapBookRow(rs));
			return books;
		});
	}
	
	public int countAll() {
		return query(SQL_COUNT_ALL, null, rs -> {
			if (rs.next()) return rs.getInt(1);
			return 0;
		});
	}
	
	public Book insertOne(String title, String author) {
        try (
            Connection conn = DbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setString(1, title);
            ps.setString(2, author);

            int rows = ps.executeUpdate();
            if (rows == 0) return null;

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    return new Book(generatedId, title, author);
                }
            }

            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
	}
	
	public Book updateOne(int id, String title, String author) {
        try (
            Connection conn = DbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)
        ) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();
            if (rows == 0) return null;

            return new Book(id, title, author);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
	}
	
	public boolean deleteOne(int id) {
	    try (
	        Connection conn = DbConnection.getConnection();
	        PreparedStatement ps = conn.prepareStatement(SQL_DELETE)
	    ) {
	        ps.setInt(1, id);
	        int rows = ps.executeUpdate();
	        return rows > 0;
	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }
	}
}
