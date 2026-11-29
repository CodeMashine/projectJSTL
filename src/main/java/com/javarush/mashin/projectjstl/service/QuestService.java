package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.dto.QuestDTO;
import com.javarush.mashin.projectjstl.entity.QuestEntity;
import com.javarush.mashin.projectjstl.dto.QuestionDTO;
import com.javarush.mashin.projectjstl.questParser.QuestJsonParser;
import com.javarush.mashin.projectjstl.repository.QuestRepositoryHibernate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestService {
	QuestRepositoryHibernate questRepository;
	QuestJsonParser questJsonParser;

	public QuestService(QuestRepositoryHibernate questRepository, QuestJsonParser questJsonParser) {
		this.questRepository = questRepository;
		this.questJsonParser = questJsonParser;
	}

	public QuestDTO getQuest(int id) {
		QuestEntity rawQuest = questRepository.getById(id);
		String questName = rawQuest.getName();
		int questId = rawQuest.getId();
		String authorName = rawQuest.getAuthor().getName();
		String questJson = rawQuest.getRawQuestJson();
		Map<String, QuestionDTO> questMap = questJsonParser.parse(questJson);
		return new QuestDTO(questId, authorName, questName, questMap);
	}

	public QuestEntity getQuestEntity(int id) {
		return questRepository.getById(id);
	}

	public Map<Integer, String[]> getAllQuests() {
		List<QuestEntity> rawQuestList = questRepository.getAll();
		Map<Integer, String[]> questMap = new HashMap<>();
		for (QuestEntity rawQuest : rawQuestList) {
			String[] names = {rawQuest.getName() , rawQuest.getAuthor().getName() };
			questMap.put(rawQuest.getId(), names);
		}
		return questMap;
	}

	public void saveQuest(String questName, Integer authorId, String questXml, String Json) {
		questRepository.saveQuest(questName, authorId, questXml, Json);
	}

	public void updateQuest(int questId, String questName, String questXml, String Json) {
		questRepository.updateQuest(questId, questName, questXml, Json);
	}

	public void deleteQuest(Integer id) {
		questRepository.deleteQuest(id);
	}
}
