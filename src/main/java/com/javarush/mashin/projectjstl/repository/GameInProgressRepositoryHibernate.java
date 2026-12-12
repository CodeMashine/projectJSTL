package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.entity.GameInProgressEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;

public class GameInProgressRepositoryHibernate {

	public void setGameInProgress(Session session, int userId, int questId, String stepId) {
		GameInProgressEntity gip = getGameInProgress(session, userId, questId);
		if (gip == null) {
			gip = new GameInProgressEntity();
			gip.setUserId(userId);
			gip.setQuestId(questId);
		}
		gip.setStepId(stepId);
		session.persist(gip);
	}

	public void removeGameInProgress(Session session, int userId, int questId) {
		GameInProgressEntity gip = getGameInProgress(session, userId, questId);
		if (gip == null) {
			return;
		}
		session.remove(gip);
	}

	public List<GameInProgressEntity> getAll(Session session) {
		return session.createSelectionQuery("from GameInProgressEntity",GameInProgressEntity.class).getResultList();

	}



	public List<GameInProgressEntity> getAllGameInProgressById(Session session, int userId) {
		Query<GameInProgressEntity> query = session.createQuery("from GameInProgressEntity where userId=:userId",
				GameInProgressEntity.class);
		query.setParameter("userId", userId);
		return query.getResultList();
	}

	private GameInProgressEntity getGameInProgress(Session session, int userId, int questId) {
		try {
			Query<GameInProgressEntity> query = session.createQuery(
					"FROM GameInProgressEntity WHERE userId=:userId AND questId=:questId", GameInProgressEntity.class);
			query.setParameter("userId", userId);
			query.setParameter("questId", questId);
			return query.uniqueResult();
		} catch (Exception e) {
			throw new ProjectJSTLException("Error while getting gameInProgress", e);
		}
	}
}
