//package com.javarush.mashin.projectjstl.entity;
//
//
//import jakarta.persistence.Column;
//import jakarta.persistence.Entity;
//import jakarta.persistence.EnumType;
//import jakarta.persistence.Enumerated;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import jakarta.persistence.JoinColumn;
//import jakarta.persistence.OneToOne;
//import jakarta.persistence.Table;
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@Entity
//@Table(name = "users")
//@NoArgsConstructor
//@AllArgsConstructor
//@Getter
//@Setter
//
//public class UserStatEntity {
//
//	@Id
//	@GeneratedValue(strategy = GenerationType.IDENTITY)
//	private int id;
//
//	@Column(name="name", nullable = false)
//	private String name;
//
//	@Column(name = "role" , nullable = false)
//	@Enumerated(EnumType.STRING)
//	private ROLE role;
//
//	@Column
//	@OneToOne
//	@JoinColumn(name="game_played")
//	private int gamePlayed;
//
//	@Column
//	@OneToOne
//	@JoinColumn(name="game_win")
//	private int gameWin;
//
//	@Column
//	@OneToOne
//	@JoinColumn(name="game_lose")
//	private int gameLose;
//
//	@Column
//	@JoinColumn(name="game_played")
//	private Map<Integer, String> gamesInProgress = new HashMap<>();
//
//	public UserStatEntity(String name, String role, int gameWin, int gameLose, int gameTotal, int gameInProgresTotal) {
//		this.name = name;
//		this.role = ROLE.valueOf(role);
//		this.gameWin = gameWin;
//		this.gameLose = gameLose;
//		this.gamePlayed = gameTotal;
//		this.gamesInProgress.put(gameInProgresTotal, name);
//
//	}
//}
