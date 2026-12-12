package com.javarush.mashin.projectjstl.service;

import com.javarush.mashin.projectjstl.config.MyHibernate;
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
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				UserEntity user = userRepository.createUser(session, username, password, role);
				playedGamesRepository.addUser(session, user.getId());
				transaction.commit();
				return user.getId();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void addLoseGame(UserDTO user, int questId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				int userId = user.getId();
				removeGameInProgressFromUserDTO(user, questId);
				gameInProgressRepository.removeGameInProgress(session, userId, questId);
				playedGamesRepository.addLose(session, userId);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void addWinGame(UserDTO user, int questId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				int userId = user.getId();
				removeGameInProgressFromUserDTO(user, questId);
				gameInProgressRepository.removeGameInProgress(session, userId, questId);
				playedGamesRepository.addWin(session, userId);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void setGameInProgress(int userId, int questId, String stepId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				gameInProgressRepository.setGameInProgress(session, userId, questId, stepId);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public Integer authenticate(String username, String password) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				UserEntity user = userRepository.getByName(session, username);
				if (user != null && user.getPassword().equals(password)) {
					transaction.commit();
					return user.getId();
				}
				transaction.commit();
				return null;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public boolean checkUserName(String username) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				UserEntity user = userRepository.getByName(session, username);
				transaction.commit();
				return user != null && user.getName().equals(username);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public List<UserDTO> getUsersStatistic() {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				List<UserDTO> userDTOList = new ArrayList<>();
				List<UserEntity> userEntities = userRepository.getAll(session);
				for (UserEntity userEntity : userEntities) {
					int userId = userEntity.getId();
					PlayedGamesEntity playedGamesEntity = playedGamesRepository.getPlayedGamesEntityById(session,
							userId);
					List<GameInProgressEntity> gameInProgressEntity =
							gameInProgressRepository.getAllGameInProgressById(
							session, userId);
					userDTOList.add(getDTOFromEntities(userEntity, playedGamesEntity, gameInProgressEntity));
				}
				transaction.commit();
				return userDTOList;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public UserDTO getUserDTO(int userId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				UserEntity user = userRepository.getById(session, userId);
				PlayedGamesEntity pge = playedGamesRepository.getPlayedGamesEntityById(session, userId);
				List<GameInProgressEntity> gip = gameInProgressRepository.getAllGameInProgressById(session, userId);
				transaction.commit();
				return getDTOFromEntities(user, pge, gip);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public void deleteUser(int userId) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				userRepository.deleteUser(session, userId);
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	public Integer updateUser(int id, String username) {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				int res = userRepository.updateUser(session, id, username);
				transaction.commit();
				return res;
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}


	// N+1 example
//	public List<UserDTO> getAllUsersDTO() {
//		try (Session session = myHibernate.getSession()) {
//			Transaction transaction = session.beginTransaction();
//			try {
//				List<UserEntity> userEntityList = userRepository.getAllUser(session);
//				List<UserDTO> userDTOList = new ArrayList<>();
//				for (UserEntity userEntity : userEntityList) {
//					userDTOList.add(getDTOFromEntity(userEntity));
//				}
//				transaction.commit();
//				return userDTOList;
//			} catch (Exception e) {
//				transaction.rollback();
//				throw new ProjectJSTLException(e);
//			}
//		}
//	}

	public List<UserDTO> getAllUsersDTO() {
		try (Session session = myHibernate.getSession()) {
			Transaction transaction = session.beginTransaction();
			try {
				List<UserEntity> userEntityList = userRepository.getAll(session);
				List<GameInProgressEntity> gameInProgressEntityList = gameInProgressRepository.getAll(session);
				List<PlayedGamesEntity> playedGamesEntityList = playedGamesRepository.getAll(session);
				transaction.commit();
				return userDTOListCombiner(userEntityList, gameInProgressEntityList, playedGamesEntityList);
			} catch (Exception e) {
				transaction.rollback();
				throw new ProjectJSTLException(e);
			}
		}
	}

	private List<UserDTO> userDTOListCombiner(List<UserEntity> userEntityList,
											  List<GameInProgressEntity> gameInProgressEntityList,
											  List<PlayedGamesEntity> playedGamesEntityList) {
		List<UserDTO> userDTOList = new ArrayList<>();
		for (UserEntity userEntity : userEntityList) {
			UserDTO userDTO = getDTOFromEntity(userEntity);
			int id = userEntity.getId();
			playedGamesEntityList.forEach(playedGamesEntity -> {
				if(playedGamesEntity.getUserId() == id) {
					userDTO.setGameWin(playedGamesEntity.getWin());
					userDTO.setGameLoss(playedGamesEntity.getLose());
				}
			});
			gameInProgressEntityList.forEach(gameInProgressEntity -> {
				if(gameInProgressEntity.getUserId() == id) {
					userDTO.addGameInProgress(gameInProgressEntity.getQuestId() , gameInProgressEntity.getStepId());
				}
			});
			userDTOList.add(userDTO);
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
		Map<Integer, String> gamesInProgress = user.getGamesInProgress();
		gamesInProgress.remove(questId);
	}
}
