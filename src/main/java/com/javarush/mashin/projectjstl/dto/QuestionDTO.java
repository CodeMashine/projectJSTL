package com.javarush.mashin.projectjstl.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor


public class QuestionDTO {
	private String id;
	private String stepName;
	private String questionText;
	private ChoiceDTO[] choices;
	private boolean isLose;
	private boolean isWin;

	public boolean isLose() {
		return isLose;
	}

	public void setIsLose(boolean isLose) {
		this.isLose = isLose;
	}

	public boolean isWin() {
		return isWin;
	}

	public void setIsWin(boolean isWin) {
		this.isWin = isWin;
	}

}
