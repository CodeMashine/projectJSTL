package com.javarush.mashin.projectjstl.entity;

import com.javarush.mashin.projectjstl.intefaces.WinLoseCounter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "played_games")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Builder

public class PlayedGamesEntity implements WinLoseCounter {
	@Id
	private Integer userId;

	@MapsId
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private UserEntityWithStat user ;

	public void setUser(UserEntityWithStat user){
		this.user = user;
	}

	@Column(name = "game_win")
	private int win = 0;

	@Column(name = "game_lose")
	private int lose = 0;

	public void addWin(){
		win++;
	}
	public void addLose(){
		lose++;
	}

	public int getGamesPlayed() {
		return getLose() + getWin();
	}
}
