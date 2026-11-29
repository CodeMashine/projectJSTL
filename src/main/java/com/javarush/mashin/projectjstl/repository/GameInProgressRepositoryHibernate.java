package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.controllers.MyHibernate;
import com.javarush.mashin.projectjstl.entity.GameInProgressEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class GameInProgressRepositoryHibernate {

	MyHibernate myHibernate;

	public GameInProgressRepositoryHibernate(MyHibernate myHibernate) {
		this.myHibernate = myHibernate;
	}

	public void setGameInProgress(int userId, int questId, String stepId) {
		try (Session session = myHibernate.getSession()) {
			Transaction tr = session.beginTransaction();
			try {
				GameInProgressEntity gip = getGameInProgress(session, userId, questId);
				if (gip == null) {
					gip = new GameInProgressEntity();
					gip.setUserId(userId);
					gip.setQuestId(questId);
					session.persist(gip);
				}
				gip.setStepId(stepId);
				tr.commit();
			} catch (Exception e) {
				tr.rollback();
				throw new ProjectJSTLException("Error while setting gameInProgress", e);
			}
		}
	}

	public void removeGameInProgress(int userId, int questId) {
		try (Session session = myHibernate.getSession()) {
			Transaction tr = session.beginTransaction();
			try {
				GameInProgressEntity gip = getGameInProgress(session, userId, questId);
				if (gip == null) {
					tr.commit();
					return;
				}
				session.remove(gip);
				tr.commit();
			} catch (Exception e) {
				tr.rollback();
				throw new ProjectJSTLException("Error while delete gameInProgress", e);
			}

		}
	}
	public List<GameInProgressEntity> getAllGameInProgressById(Session session, int userId) {
			Query<GameInProgressEntity> query = session.createQuery("from GameInProgressEntity where userId=:userId",
					GameInProgressEntity.class);
			query.setParameter("userId", userId);
			return query.getResultList();
	}

	public List<GameInProgressEntity> getAllGameInProgressById( int userId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			Query<GameInProgressEntity> query = session.createQuery("from GameInProgressEntity where userId=:userId",
					GameInProgressEntity.class);
			query.setParameter("userId", userId);
			tr.commit();
			return query.getResultList();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	private GameInProgressEntity getGameInProgress(Session s, int userId, int questId) {
		try {
			Query<GameInProgressEntity> query = s.createQuery(
					"FROM GameInProgressEntity WHERE userId=:userId AND questId=:questId", GameInProgressEntity.class);
			query.setParameter("userId", userId);
			query.setParameter("questId", questId);
			return query.uniqueResult();
		} catch (Exception e) {
			throw new ProjectJSTLException("Error while getting gameInProgress", e);
		}
	}
}
