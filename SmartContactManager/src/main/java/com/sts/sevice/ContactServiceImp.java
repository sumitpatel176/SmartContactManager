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
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import com.sts.entity.Contact;
import com.sts.entity.User;
import com.sts.helper.Message;
import com.sts.repository.ContactRepository;
import com.sts.repository.MyRepository;

@Service
public class ContactServiceImp implements ContactService {

	@Autowired
	private ContactRepository cr;
	@Autowired
	private MyRepository mr;
	
	public Contact contactById(int id) {
		Optional<Contact> contactOptional = cr.findById(id);
		Contact contact = contactOptional.get();
		return contact;
	}

	@Override
	public void updateContact(Contact contact, MultipartFile file , Principal principal) throws IOException {
		Optional<Contact>contactOptional = cr.findById(contact.getId());
		Contact oldContact = contactOptional.get();
		
			if(!file.isEmpty()) {
				
				File deleteFile = new ClassPathResource("static/img/").getFile();
				File file1 = new File(deleteFile ,oldContact.getImage());
				file1.delete();
				
				contact.setImage(file.getOriginalFilename());
				File saveFile = new ClassPathResource("static/img").getFile();
				Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
				Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
				
			}else {
				contact.setImage(oldContact.getImage());
			}
			
			String userName = principal.getName();
			User user = mr.getUserByUserName(userName);
			contact.setUser(user);
			cr.save(contact);
		}

	@Override
	public void deleteContact(int id, Principal principal) throws IOException {
		Optional<Contact>contactOptional = cr.findById(id);
		Contact contact = contactOptional.get();
		String userName =  principal.getName();
		 User user = mr.getUserByUserName(userName);
		 //contact.setUser(null);
		 if(user.getId() == contact.getUser().getId()) {
			 
			 String imageName = contact.getImage();
			 
			 try {
				File deleteFile = new ClassPathResource("static/img").getFile();
				File file = new File(deleteFile ,imageName);
				if(file.exists()) {
					file.delete();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			 
			 cr.delete(contact);
		
	}
	}

	@Override
	public Contact addContact(Contact contact, MultipartFile file, Principal principal) throws IOException {

			
			
			
			if(file.isEmpty()) {
				System.out.println("file did not upload");
				contact.setImage("contact.png");
			}else {
				contact.setImage(file.getOriginalFilename());
				File saveFile = new ClassPathResource("static/img").getFile();
				Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
				Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
				
				System.out.println("Image is uploaded");
			}
			String name = principal.getName();
			User user = mr.getUserByUserName(name);
			contact.setUser(user);
			user.getContacts().add(contact);
			mr.save(user);
			System.out.println("success");
			

		return contact;
	}


	}

