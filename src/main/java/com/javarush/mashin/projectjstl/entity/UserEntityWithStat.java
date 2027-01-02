package com.javarush.mashin.projectjstl.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "users", schema = "public")
@AllArgsConstructor
@Getter
@Setter
@Builder

public class UserEntityWithStat {

	public UserEntityWithStat(){
		this.playedGames = new PlayedGamesEntity();
		playedGames.setUser(this);
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "name")
	private String name;

	@Column(name = "password")
	private String password;

	@JoinColumn(name = "role")
	@Enumerated(EnumType.STRING)
	private ROLE role;

	@OneToOne(mappedBy = "user",cascade = CascadeType.ALL)
	@Fetch(FetchMode.JOIN)
	private PlayedGamesEntity playedGames;

	@OneToMany(mappedBy = "user", orphanRemoval = true, cascade = CascadeType.ALL)
	@Fetch(FetchMode.JOIN)
	@MapKey(name = "questId")
	private Map<Integer , GameInProgressEntity > gameInProgressMap = new HashMap<>();

}

