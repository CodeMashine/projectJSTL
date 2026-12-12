package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.config.MyHibernate;
import com.javarush.mashin.projectjstl.entity.PlayedGamesEntity;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;

public class PlayedGamesRepositoryHibernate {
	MyHibernate myHibernate;

	public PlayedGamesRepositoryHibernate(MyHibernate myHibernate) {
		this.myHibernate = myHibernate;
	}

	public void addUser(Session session ,int userId) {
		PlayedGamesEntity playedGamesEntity = new PlayedGamesEntity();
		playedGamesEntity.setUserId(userId);
	}

	public void addWin(Session session, int userId) {
		PlayedGamesEntity playedGamesEntity = getPlayedGamesEntityById(session, userId);
		int win = playedGamesEntity.getWin();
		playedGamesEntity.setWin(win + 1);
	}

	public void addLose(Session session, int userId) {
		PlayedGamesEntity playedGamesEntity = getPlayedGamesEntityById(session, userId);
		int lose = playedGamesEntity.getLose();
		playedGamesEntity.setLose(lose + 1);
	}

	public PlayedGamesEntity getPlayedGamesEntityById(Session session, int userId) {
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

	public List<PlayedGamesEntity> getAll(Session session){
		return session.createSelectionQuery("from PlayedGamesEntity" , PlayedGamesEntity.class).getResultList();
	}




}
