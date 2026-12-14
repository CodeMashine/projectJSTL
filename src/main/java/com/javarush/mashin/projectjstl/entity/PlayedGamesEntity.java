package com.javarush.mashin.projectjstl.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "played_games")
@NoArgsConstructor
@Getter
@Setter

public class PlayedGamesEntity {
	@Id
	private Integer userId;

	@MapsId
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id")
	private UserEntityWithStat user ;

	@Column(name = "game_win")
	private int win = 0;

	@Column(name = "game_lose")
	private int lose = 0;

	public int getGamesPlayed() {
		return getLose() + getWin();
	}
}
