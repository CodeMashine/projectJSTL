package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.entity.QuestEntity;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.List;

public class QuestRepositoryHibernate {

	public List<QuestEntity> getAll(Session session) {
		List<QuestEntity> list = session.createQuery("from QuestEntity", QuestEntity.class).list();
		return list;
	}

	public QuestEntity getById(Session session, int questId) {
		QuestEntity questEntity = session.find(QuestEntity.class, questId);
		return questEntity;
	}

	public void saveQuest(Session session, String questName, Integer authorId, String questXML, String questJson) {
		QuestEntity questEntity = new QuestEntity();
		questEntity.setName(questName);
		questEntity.setAuthor(session.getReference (UserEntity.class, authorId));
		questEntity.setRawQuestJson(questJson);
		questEntity.setRawQuestXml(questXML);
		session.persist(questEntity);
	}

	public void updateQuest(Session session, int questId, String questName, String questXML, String questJson) {
		QuestEntity questEntity = session.find(QuestEntity.class, questId);
		questEntity.setName(questName);
		questEntity.setRawQuestJson(questJson);
		questEntity.setRawQuestXml(questXML);
	}

	public void deleteQuest(Session session, int questId) {
		QuestEntity questEntity = session.find(QuestEntity.class, questId);
		session.remove(questEntity);
	}

	public Integer getFirstId(Session session) {
		Query<QuestEntity> query = session.createQuery("from QuestEntity order by id limit 1 ", QuestEntity.class);
		QuestEntity questEntity = query.getSingleResult();
		return questEntity.getId();
	}
}

