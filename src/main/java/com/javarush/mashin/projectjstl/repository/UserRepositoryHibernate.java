package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.entity.UserEntityWithStat;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.query.MutationQuery;
import org.hibernate.query.SelectionQuery;

import java.util.List;
import java.util.Optional;

public class UserRepositoryHibernate {

	public UserEntityWithStat createUser(Session session, String username, String password, ROLE role) {
		UserEntityWithStat userEntityWithStat = new UserEntityWithStat();
		userEntityWithStat.setName(username);
		userEntityWithStat.setPassword(password);
		userEntityWithStat.setRole(role);
		session.persist(userEntityWithStat);
		return userEntityWithStat;
	}

	public void deleteUser(Session session, int id) {
		MutationQuery query = session.createMutationQuery("DELETE FROM UserEntity WHERE id = :id");
		query.setParameter("id", id);
		query.executeUpdate();
	}

	public int updateUser(Session session, int id, String username) {
		UserEntity user = session.find(UserEntity.class, id);
		user.setName(username);
		return user.getId();
	}

	public Optional<UserEntityWithStat> getByName(Session session, String name) {
		SelectionQuery<UserEntityWithStat> query = session.createSelectionQuery("""
						from UserEntityWithStat u left join fetch u.gameInProgressMap
						left join fetch u.playedGames
						where u.name =:name""", UserEntityWithStat.class)
				.setParameter("name", name);
		UserEntityWithStat res = query.uniqueResult();
		return Optional.ofNullable(res);
	}

	public UserEntityWithStat getById(Session session, int id) {
		// criteria api test
//		CriteriaBuilder cb = session.getCriteriaBuilder();
//		CriteriaQuery<UserEntityWithStat> query = cb.createQuery(UserEntityWithStat.class);
//		Root<UserEntityWithStat> root = query.from(UserEntityWithStat.class);
//		root.fetch("gameInProgressMap", JoinType.LEFT);
//		root.fetch("playedGames", JoinType.LEFT);
//		query.select(root).where(cb.equal(root.get("id"), id));
//		return session.createSelectionQuery(query).uniqueResult();
		return session.find(UserEntityWithStat.class, id);
	}

	public List<UserEntityWithStat> getAll(Session session) {
		return session.createSelectionQuery(
						"from UserEntityWithStat u left join fetch u.gameInProgressMap left join fetch u.playedGames "
								+ "order by " + "u.id",
						UserEntityWithStat.class)
				.getResultList();
	}
}
