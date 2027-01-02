package com.javarush.mashin.projectjstl.dto;

import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.intefaces.WinLoseCounter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder

public class UserDTO implements WinLoseCounter {
	private int id;
	private String name;
	private ROLE role;
	private int gameWin;
	private int gameLoss;
	private int gamePlayed;
	private Map<Integer, String> gamesInProgress = new HashMap<>();

	public UserDTO(int id, String name, ROLE role) {
		this.id = id;
		this.name = name;
		this.role = role;
	}

	public int getGamePlayed() {
		return gameLoss + gameWin;
	}

	public int getGameInProgressCount() {
		return gamesInProgress.size();
	}

	public void addGameInProgress(Integer questId, String stepId) {
		gamesInProgress.put(questId, stepId);
	}

	public void addWin(){
		gameWin++;
	}
	public void addLose(){
		gameLoss++;
	}

}
