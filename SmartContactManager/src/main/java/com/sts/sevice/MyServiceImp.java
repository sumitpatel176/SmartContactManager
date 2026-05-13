package com.sts.sevice;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.sts.entity.Contact;
import com.sts.entity.User;
import com.sts.repository.MyRepository;
@Service
public class MyServiceImp implements MyService {

	@Autowired
	private MyRepository mr;
	@Override
	public User addUser(User user) {
		return mr.save(user);
	}
	@Override
	public User userById(int id) {
		Optional<User> contactOptional = mr.findById(id);
		User user = contactOptional.get();
		return user;
	}
	
	public void updateUserProfile(User user, MultipartFile file , Principal principal) throws IOException {
		Optional<User>userOptional = mr.findById(user.getId());
		User oldUser = userOptional.get();
		
			if(!file.isEmpty()) {
				
				File deleteFile = new ClassPathResource("static/img/").getFile();
				File file1 = new File(deleteFile ,oldUser.getImageUrl());
				file1.delete();
				
				user.setImageUrl(file.getOriginalFilename());
				File saveFile = new ClassPathResource("static/img").getFile();
				Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
				Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
				
			}else {
				user.setImageUrl(oldUser.getImageUrl());
			}
			
			mr.save(user);
		}

	public void deleteUser(int id, Principal principal) throws IOException {
		Optional<User>userOptional = mr.findById(id);
	     User user = userOptional.get();
		 //contact.setUser(null);
		 
			 
			 String imageName = user.getImageUrl();
			 
			 try {
				File deleteFile = new ClassPathResource("static/img").getFile();
				File file = new File(deleteFile ,imageName);
				if(file.exists()) {
					file.delete();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			 
			 mr.delete(user);
		
	
	}
}
