package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.config.MyHibernate;
import com.javarush.mashin.projectjstl.dto.QuestDTO;
import com.javarush.mashin.projectjstl.entity.QuestEntity;
import com.javarush.mashin.projectjstl.dto.QuestionDTO;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import com.javarush.mashin.projectjstl.questParser.QuestJsonParser;
import com.javarush.mashin.projectjstl.repository.QuestRepositoryHibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestService {
	QuestRepositoryHibernate questRepository;
	QuestJsonParser questJsonParser;
	MyHibernate myHibernate;

	public QuestService(QuestRepositoryHibernate questRepository, QuestJsonParser questJsonParser,
						MyHibernate myHibernate) {
		this.questRepository = questRepository;
		this.questJsonParser = questJsonParser;
		this.myHibernate = myHibernate;
	}

	public QuestDTO getQuest(int id) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				QuestEntity rawQuest = questRepository.getById(session, id);
				String questName = rawQuest.getName();
				int questId = rawQuest.getId();
				String authorName = resolveAuthorName(rawQuest.getAuthor());
				String questJson = rawQuest.getRawQuestJson();
				Map<String, QuestionDTO> questMap = questJsonParser.parse(questJson);
				QuestDTO questDTO = new QuestDTO(questId, authorName, questName, questMap);
				transaction.commit();
				return questDTO;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public QuestEntity getQuestEntity(int id) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				QuestEntity rawQuest = questRepository.getById(session, id);
				transaction.commit();
				return rawQuest;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public Map<Integer, String[]> getAllQuests() {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				List<QuestEntity> rawQuestList = questRepository.getAll(session);
				Map<Integer, String[]> questMap = new HashMap<>();
				for (QuestEntity rawQuest : rawQuestList) {
					String authorName = resolveAuthorName(rawQuest.getAuthor());
					String[] names = {rawQuest.getName(), authorName};
					questMap.put(rawQuest.getId(), names);
				}
				transaction.commit();
				return questMap;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	private String resolveAuthorName(UserEntity author) {
		if (author != null) {
			return author.getName();
		}
		return "Unknown";
	}

	public void saveQuest(String questName, Integer authorId, String questXml, String Json) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				questRepository.saveQuest(session, questName, authorId, questXml, Json);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void updateQuest(int questId, String questName, String questXml, String Json) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				questRepository.updateQuest(session, questId, questName, questXml, Json);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void deleteQuest(Integer id) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				questRepository.deleteQuest(session, id);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public Integer getFirstId() {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				Integer firstQuestId = questRepository.getFirstId(session);
				transaction.commit();
				return firstQuestId;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public String getQuestFirstStep(Integer questId) {
		QuestDTO questDTO = getQuest(questId);
		return questDTO.getFirstQuestionId();
	}
}