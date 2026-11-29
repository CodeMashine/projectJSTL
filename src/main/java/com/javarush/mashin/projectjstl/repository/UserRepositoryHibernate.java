package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.controllers.MyHibernate;
import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.util.List;

public class UserRepositoryHibernate{

	MyHibernate myHibernate;

	public UserRepositoryHibernate(MyHibernate myHibernate) {
		this.myHibernate = myHibernate;
	}

	public UserEntity createUser(String username, String password, String role) {
		try (Session session = myHibernate.getSession()) {
			Transaction tr = session.beginTransaction();
			try {
				UserEntity userEntity = new UserEntity();
				userEntity.setName(username);
				userEntity.setPassword(password);
				userEntity.setRole(ROLE.valueOf(role));
				session.persist(userEntity);
				tr.commit();
				return userEntity;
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
//				MutationQuery query = session.createMutationQuery("UPDATE UserEntity SET name=:name WHERE id=:id");
//				query.setParameter("name", username);
//				query.setParameter("id", id);
//				int res = query.executeUpdate();
//				return res;
				//same
				UserEntity user = session.find(UserEntity.class, id);
				user.setName(username);
				tr.commit();
				return user.getId();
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
			Query<UserEntity> query = s.createQuery("from UserEntity where name = :name",
					UserEntity.class).setParameter("name", name);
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

	public List<UserEntity> getAllUser(Session session) {
			Query<UserEntity> query = session.createQuery("select u from UserEntity u", UserEntity.class);
			return query.list();
	}

	public List<UserEntity> getAllEntities() {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try(session) {
			tr.commit();
			return session.createQuery("from UserEntity", UserEntity.class).list();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}
}
