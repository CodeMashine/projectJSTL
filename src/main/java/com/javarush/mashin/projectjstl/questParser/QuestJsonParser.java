package com.javarush.mashin.projectjstl.questParser;

import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.javarush.mashin.projectjstl.dto.QuestionDTO;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;

import java.util.Map;

public class QuestJsonParser implements QuestParser {
	private ObjectMapper objectMapper;

	public QuestJsonParser() {
		objectMapper = JsonMapper.builder().enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS).build();
	}

	@Override
	public Map<String, QuestionDTO> getQuest(String questName) {
		return null;
	}

	public Map<String, QuestionDTO> parse(String rawJson) {
		try {
			Map<String, QuestionDTO> quest = objectMapper.readValue(rawJson, new TypeReference<>() {});
			return quest;
		} catch (Exception e) {
			throw new ProjectJSTLException(e);
		}
	}
}
