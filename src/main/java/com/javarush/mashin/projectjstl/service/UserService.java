package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.controllers.MyHibernate;
import com.javarush.mashin.projectjstl.entity.GameInProgressEntity;
import com.javarush.mashin.projectjstl.entity.PlayedGamesEntity;
import com.javarush.mashin.projectjstl.entity.ROLE;
import com.javarush.mashin.projectjstl.dto.UserDTO;
import com.javarush.mashin.projectjstl.entity.UserEntity;
import com.javarush.mashin.projectjstl.exception.ProjectJSTLException;
import com.javarush.mashin.projectjstl.repository.GameInProgressRepositoryHibernate;
import com.javarush.mashin.projectjstl.repository.PlayedGamesRepositoryHibernate;
import com.javarush.mashin.projectjstl.repository.UserRepositoryHibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserService {
	private UserRepositoryHibernate userRepository;
	private PlayedGamesRepositoryHibernate playedGamesRepository;
	private GameInProgressRepositoryHibernate gameInProgressRepository;
	private MyHibernate myHibernate;

	public UserService(UserRepositoryHibernate userRepository, PlayedGamesRepositoryHibernate playedGamesRepository,
					   GameInProgressRepositoryHibernate gameInProgressRepository, MyHibernate myHibernate) {
		this.userRepository = userRepository;
		this.playedGamesRepository = playedGamesRepository;
		this.gameInProgressRepository = gameInProgressRepository;
		this.myHibernate = myHibernate;
	}

	public int addUser(String username, String password, ROLE role) {
		UserEntity user = userRepository.createUser(username, password, role.name());
		playedGamesRepository.addUser(user.getId());
		return user.getId();
	}

	public void addLoseGame(UserDTO user, int questId) {
		int userId = user.getId();
	// get session
		removeGameInProgressFromUserDTO(user, questId);
	// again
		gameInProgressRepository.removeGameInProgress(userId, questId);
	// again
		playedGamesRepository.addLose(userId);
	}

	public void addWinGame(UserDTO user, int questId) {
		int userId = user.getId();
		removeGameInProgressFromUserDTO(user, questId);
		gameInProgressRepository.removeGameInProgress(userId, questId);
		playedGamesRepository.addWin(userId);
	}

	public void setGameInProgress(int userId, int questId, String stepId) {
		gameInProgressRepository.setGameInProgress(userId, questId, stepId);
	}

	public Integer authenticate(String username, String password) {
		UserEntity user = userRepository.getByName(username);
		if (user != null && user.getPassword().equals(password)) {
			return user.getId();
		}
		return null;
	}

	public List<UserDTO> getUsersStatistic() {
		Session session = myHibernate.getSession();
		Transaction transaction = session.beginTransaction();
		try (session) {
			List<UserDTO> userDTOList = new ArrayList<>();
			List<UserEntity> userEntities = userRepository.getAllUser(session);
			for (UserEntity userEntity : userEntities) {
				int userId = userEntity.getId();
				PlayedGamesEntity playedGamesEntity = playedGamesRepository.getPlayedGamesEntityById(session, userId);
				List<GameInProgressEntity> gameInProgressEntity = gameInProgressRepository.getAllGameInProgressById(
						session, userId);
				userDTOList.add(getDTOFromEntities(userEntity, playedGamesEntity, gameInProgressEntity));
			}
			transaction.commit();
			return userDTOList;
		}catch (Exception e){
			transaction.rollback();
			throw new ProjectJSTLException(e);
		}
	}

	public UserDTO getUserDTO(int userId) {
		UserEntity user = userRepository.getById(userId);
		PlayedGamesEntity pge = playedGamesRepository.getPlayedGamesEntityById(userId);
		List<GameInProgressEntity> gip = gameInProgressRepository.getAllGameInProgressById(userId);
		return getDTOFromEntities(user, pge, gip);
	}

	public void deleteUser(int userId) {
		userRepository.deleteUser(userId);
	}

	public boolean updateUser(int id, String username) {
		int res = userRepository.updateUser(id, username);
		return res == 1;
	}

	public List<UserDTO> getAllUsers() {
		List<UserEntity> userEntityList = userRepository.getAllEntities();
		List<UserDTO> userDTOList = new ArrayList<>();
		for (UserEntity userEntity : userEntityList) {
			userDTOList.add(getDTOFromEntity(userEntity));
		}
		return userDTOList;
	}

	private UserDTO getDTOFromEntities(UserEntity userEntity, PlayedGamesEntity playedGamesEntity,
									   List<GameInProgressEntity> gamesInProgressEntity) {
		Map<Integer, String> map = new HashMap<>();
		for (GameInProgressEntity gip : gamesInProgressEntity) {
			map.put(gip.getQuestId(), gip.getStepId());
		}
		UserDTO userDTO = new UserDTO();
		userDTO.setId(userEntity.getId());
		userDTO.setName(userEntity.getName());
		userDTO.setRole(userEntity.getRole());
		userDTO.setGameWin(playedGamesEntity.getWin());
		userDTO.setGameLoss(playedGamesEntity.getLose());
		userDTO.setGamesInProgress(map);
		return userDTO;
	}

	private UserDTO getDTOFromEntity(UserEntity userEntity) {
		int id = userEntity.getId();
		String name = userEntity.getName();
		ROLE role = userEntity.getRole();
		return new UserDTO(id, name, role);
	}

	private void removeGameInProgressFromUserDTO(UserDTO user, int questId) {
		var gamesInProgress = user.getGamesInProgress();
		gamesInProgress.remove(questId);
	}
}
