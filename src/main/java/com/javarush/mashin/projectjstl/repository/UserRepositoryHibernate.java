package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.controllers.MyHibernate;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.entity.UserStatEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.Query;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserRepositoryHibernate extends Repository {

	MyHibernate myHibernate;

	public UserRepositoryHibernate(MyHibernate myHibernate) {
		init();
		checkOrCreateTable();
		this.myHibernate = myHibernate;
	}

	private void checkOrCreateTable() {
		String createUserTable =
				"CREATE TABLE if NOT EXISTS users(id serial PRIMARY KEY,NAME VARCHAR(30) NOT NULL," + "password " +
						"VARCHAR(30) NOT NULL,role VARCHAR(10) CHECK ( role IN ('USER', 'ADMIN')));";
		executeMyQuery(createUserTable);
	}

	public int createUser(String username, String password, String role) {
		try (Session session = myHibernate.getSession()) {
			Transaction tr = session.beginTransaction();
			try {
				UserEntity userEntity = new UserEntity();
				userEntity.setName(username);
				userEntity.setPassword(password);
				userEntity.setRole(role);
				session.persist(userEntity);
				tr.commit();
				return userEntity.getId();
			} catch (Exception e) {
				tr.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}


	public void deleteUser(int id) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			Query<Integer> query = session.createQuery("DELETE FROM UserEntity WHERE id = :id");
			query.setParameter("id", id);
			query.executeUpdate();
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public int updateUser(int id, String username) {
		try (Session session = myHibernate.getSession()) {
			Transaction tr = session.beginTransaction();
			try {
				MutationQuery query = session.createMutationQuery("UPDATE UserEntity SET name=:name WHERE id=:id");
				query.setParameter("name", username);
				query.setParameter("id", id);
				int res = query.executeUpdate();
				tr.commit();
				return res;
			} catch (Exception e) {
				if (tr.isActive()) {
					tr.rollback();
				}
				throw new ProjectJSTLException("Error while updating user", e);
			}
		}
	}

	public UserEntity getByName(String name) {
		try (Session s = myHibernate.getSession()) {
			Query<UserEntity> query =  s.createQuery("from UserEntity where name = :name", UserEntity.class).setParameter("name",
					name);
			UserEntity res = query.uniqueResult();
			return res;
		} catch (Exception e) {
			throw new ProjectJSTLException(e);
		}
	}

	public UserEntity getById(int id) {
		try (Session session = myHibernate.getSession()) {
			return session.find(UserEntity.class, id);
		}
	}

// Full example , session created every time
//	public UserEntity getById(int id) {
//		try (Session session = myHibernate.getSession()) {
//			Query<UserEntity> query = session.createQuery("from UserEntity where id = :id",UserEntity.class);
//			query.setParameter("id", id);
//			UserEntity userEntity = query.uniqueResult();
//			return userEntity;
//		}
//	}

	public List<UserStatEntity> getAllUserStat() {
		String sql = "WITH u_g_p AS (SELECT user_id, COUNT(*) AS total FROM game_in_progress GROUP BY user_id) SELECT "
				+ "users.id AS id, users.role AS role ,users.name AS name,played_games.game_win AS game_win," +
				"played_games.game_lose   AS " + "game_lose,played_games.game_played AS game_played,u_g_p.total AS " + "game_in_progress_total FROM users JOIN played_games" + " ON users.id = played_games.user_id LEFT " + "JOIN u_g_p ON users.id = u_g_p.user_id;";

		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ResultSet rs = ps.executeQuery();
			List<UserStatEntity> list = new ArrayList<>();
			while (rs.next()) {
				String name = rs.getString("name");
				String role = rs.getString("role");
				int gameWin = rs.getInt("game_win");
				int gameLose = rs.getInt("game_lose");
				int gameTotal = rs.getInt("game_played");
				int gameInProgresTotal = rs.getInt("game_in_progress_total");
				list.add(new UserStatEntity(name, role, gameWin, gameLose, gameTotal, gameInProgresTotal));
			}
			return list;
		} catch (SQLException e) {
			throw new ProjectJSTLException(e);
		}
	}

	public List<UserEntity> getAll() {
		try (Session s = myHibernate.getSession()) {
			return s.createQuery("from UserEntity", UserEntity.class).list();
		}
	}
}
