package com.javarush.mashin.projectjstl.repository;

import com.javarush.mashin.projectjstl.controllers.MyHibernate;
import com.javarush.mashin.projectjstl.entity.QuestEntity;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;

public class QuestRepositoryHibernate {
	MyHibernate myHibernate;

	public QuestRepositoryHibernate(MyHibernate myHibernate) {
		this.myHibernate = myHibernate;
	}

	public List<QuestEntity> getAll() {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			List<QuestEntity> list = session.createQuery("from QuestEntity", QuestEntity.class).list();
			tr.commit();
			return list;
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public QuestEntity getById(int questId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			QuestEntity questEntity = session.find(QuestEntity.class, questId);
			tr.commit();
			return questEntity;
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public void saveQuest(String questName,Integer authorId, String questXML, String questJson) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			QuestEntity questEntity = new QuestEntity();
			questEntity.setName(questName);
			questEntity.setAuthor(session.find(UserEntity.class, authorId));
			questEntity.setRawQuestJson(questJson);
			questEntity.setRawQuestXml(questXML);
			session.persist(questEntity);
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public void updateQuest(int questId, String questName, String questXML, String questJson) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			QuestEntity questEntity = session.find(QuestEntity.class, questId);
			questEntity.setName(questName);
			questEntity.setRawQuestJson(questJson);
			questEntity.setRawQuestXml(questXML);
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public void deleteQuest(int questId) {
		Session session = myHibernate.getSession();
		Transaction tr = session.beginTransaction();
		try (session) {
			QuestEntity questEntity = session.find(QuestEntity.class, questId);
			session.remove(questEntity);
			tr.commit();
		} catch (Exception e) {
			tr.rollback();
			throw new ProjectJSTLException(e);
		}
	}
}

