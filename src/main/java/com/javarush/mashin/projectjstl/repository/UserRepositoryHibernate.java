package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.entity.UserEntityWithStat;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;

public class UserRepositoryHibernate {

	public UserEntityWithStat createUser(Session session, String username, String password, ROLE role) {
		UserEntityWithStat UserEntityWithStat = new UserEntityWithStat();
		UserEntityWithStat.setName(username);
		UserEntityWithStat.setPassword(password);
		UserEntityWithStat.setRole(role);
		session.persist(UserEntityWithStat);
		return UserEntityWithStat;
	}

	public void deleteUser(Session session, int id) {
		Query<Integer> query = session.createQuery("DELETE FROM UserEntity WHERE id = :id");
		query.setParameter("id", id);
		query.executeUpdate();
	}

	public int updateUser(Session session, int id, String username) {
		UserEntity user = session.find(UserEntity.class, id);
		user.setName(username);
		return user.getId();
	}

	public UserEntity getByName(Session session, String name) {
		Query<UserEntity> query = session.createQuery("from UserEntity where name = :name",
				UserEntity.class).setParameter("name", name);
		UserEntity res = query.uniqueResult();
		return res;
	}

	public UserEntityWithStat getById(Session session, int id) {
		return session.find(UserEntityWithStat.class, id);
	}

	public List<UserEntityWithStat> getAll(Session session) {
		return session.createSelectionQuery(
				"from UserEntityWithStat u left join fetch u.gameInProgressMap left join fetch u.playedGames order by "
						+ "u.id",
				UserEntityWithStat.class).getResultList();
	}

	public UserEntityWithStat getUserEntityWithStat(Session session, int userId) {
		return session.find(UserEntityWithStat.class, userId);
	}
}
