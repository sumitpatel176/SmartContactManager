package com.sts.sevice;

import java.io.IOException;
import java.security.Principal;

import org.springframework.web.multipart.MultipartFile;

import com.sts.entity.User;

public interface MyService {

	public User addUser(User user);
	public User userById(int id);
	public void updateUserProfile(User user, MultipartFile file , Principal principal) throws IOException;
	public void deleteUser(int id, Principal principal) throws IOException;
}
