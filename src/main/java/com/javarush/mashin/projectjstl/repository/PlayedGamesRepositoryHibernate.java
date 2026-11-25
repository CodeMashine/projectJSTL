package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.controllers.MyHibernate;
import com.javarush.mashin.projectjstl.entity.PlayedGamesEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

public class PlayedGamesRepositoryHibernate {
	MyHibernate myHibernate;

	public PlayedGamesRepositoryHibernate(MyHibernate myHibernate) {
		this.myHibernate = myHibernate;
	}

	public void addUser(int userId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			PlayedGamesEntity playedGamesEntity = new PlayedGamesEntity();
			playedGamesEntity.setUserId(userId);
			session.persist(playedGamesEntity);
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public void addWin(int userId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			PlayedGamesEntity playedGamesEntity = getPlayedGamesEntityById(session, userId);
			int win = playedGamesEntity.getWin();
			playedGamesEntity.setWin(win + 1);
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public void addLose(int userId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			PlayedGamesEntity playedGamesEntity = getPlayedGamesEntityById(session, userId);
			int lose = playedGamesEntity.getLose();
			playedGamesEntity.setLose(lose + 1);
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public PlayedGamesEntity getPlayedGamesEntityById(int userId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			PlayedGamesEntity playedGamesEntity = getPlayedGamesEntityById(session, userId);
			tr.commit();
			return playedGamesEntity;
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	private PlayedGamesEntity getPlayedGamesEntityById(Session session, int userId) {
		String hql = "select p from PlayedGamesEntity p where userId=:userId";
		Query<PlayedGamesEntity> query = session.createQuery(hql, PlayedGamesEntity.class);
		query.setParameter("userId", userId);
		PlayedGamesEntity playedGamesEntity = query.uniqueResult();
		if (playedGamesEntity == null) {
			playedGamesEntity = new PlayedGamesEntity();
			playedGamesEntity.setUserId(userId);
			session.persist(playedGamesEntity);
		}
		return playedGamesEntity;
	}
}
