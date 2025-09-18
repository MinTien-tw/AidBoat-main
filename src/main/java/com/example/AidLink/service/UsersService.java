package com.example.AidLink.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.repository.UsersDetailsRepository;
import com.example.AidLink.repository.UsersRepository;

@Service
public class UsersService {

	@Autowired
	private UsersRepository userRepo;

	@Autowired
	private PasswordEncoder pwdEncoder;

	@Autowired
	private UsersDetailsRepository userDetailRepo;

	public Users findUsersByAccount(String account) {
		return userRepo.findByaccount(account);
	}

	public Optional<Users> findUsersById(String user_id) {
		return userRepo.findById(UUID.fromString(user_id));
	}

	public Users checkLogin(String account, String pwd) {

		Users userAccount = userRepo.findByaccount(account);
		if (userAccount == null) {
			return null;
		}

		boolean matches = pwdEncoder.matches(pwd, userAccount.getPassword());

		if (matches) {
			return userAccount;
		}
		return null;

	}

	public List<Users> findAllUsers() {
		return userRepo.findAll();
	}
	
	public List<Users> findUsersByRole(String role){
		return userRepo.findByrole(role);
	}

	public Optional<Users> findUserById(UUID id) {
		return userRepo.findById(id);
	}

	public Users updateByUser(Users users) {
		return userRepo.save(users);
	}

	public Optional<UsersDetail> findUsersDetailById(UUID id) {
		return userDetailRepo.findById(id);
	}

	public UsersDetail updateUserDetail(UsersDetail userDetail) {
		return userDetailRepo.save(userDetail);
	}

	public Optional<UsersDetail> findUsersDetailById(int i) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'findUsersDetailById'");
	}

}
