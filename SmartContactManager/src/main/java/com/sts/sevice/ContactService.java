package com.sts.sevice;

import java.io.IOException;
import java.security.Principal;

import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import com.sts.entity.Contact;
import com.sts.entity.User;

public interface ContactService {

	public Contact contactById(int id);
	public Contact addContact(Contact contact , MultipartFile file , Principal principal)throws IOException;
	public void updateContact(Contact contact , MultipartFile file , Principal principal)throws IOException;
	public void deleteContact(int id , Principal principal)throws IOException;
	
}
