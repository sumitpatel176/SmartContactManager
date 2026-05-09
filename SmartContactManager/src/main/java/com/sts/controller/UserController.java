package com.sts.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.sts.entity.Contact;
import com.sts.entity.User;
import com.sts.helper.Message;
import com.sts.repository.ContactRepository;
import com.sts.repository.MyRepository;

import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/user")
public class UserController {

	@Autowired
	private MyRepository mr;
	
	@Autowired
	private ContactRepository cr;
	
	@ModelAttribute
	public void commonData(Model model , Principal principal) {
		 
		String userName = principal.getName();
		User user = mr.getUserByUserName(userName);
		model.addAttribute("user",user);
	}
	
	
	// dashboard home
	@GetMapping("/index")
	public String dashboard(Model model,Principal principal ) {

		
		model.addAttribute("title", "Dashboard- Smart Contact Manger");
		return "normal/user_dashboard";
	}
	
	
	// add contact
	@GetMapping("/addcontact")
	public String openAddContect(Model model, Principal principal ) {
		 
		
		
		model.addAttribute("title", "AddContact- Smart Contact Manger");
		model.addAttribute("contact" , new Contact());
		
		
		return "normal/user_addcontect";
	}
	
	// process  add contact page
	@PostMapping("/process-contact")
	public String processContact(@ModelAttribute Contact contact , @RequestParam("profileImage") MultipartFile file, Principal principal, HttpSession session ) {
		
		try {
			
			
			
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
			session.setAttribute("message",new Message("Your contact is added !! Add more..","success"));
			
			System.out.println("CONTact "+contact);
		}catch(Exception e) {
			System.out.println("error"+e.getMessage());
			session.setAttribute("message",new Message("Something went wrong !! Try again..","danger"));
			e.printStackTrace();
		}
		
		return "normal/user_addcontect";
	}
	
	@GetMapping("/viewcontacts/{page}")
	public String openViewContacts(@PathVariable("page") Integer page , Model model ,Principal principal) {
		
		model.addAttribute("title", "ViewContacts- Smart Contact Manger");
		String userName = principal.getName();
		User user = mr.getUserByUserName(userName);
		
		// isme current page ,, or size of contact in a page
		Pageable pageable = PageRequest.of(page, 2);
	   Page<Contact> contacts = cr.findContactsByUser(user.getId() , pageable);
	   model.addAttribute("contacts",contacts);
	   model.addAttribute("currentPage", page);
	   model.addAttribute("totalPages", contacts.getTotalPages());
		return"normal/user_viewcontacts";
	}
	
	@GetMapping("/contact/{Id}")
	public String showContactDetail(@PathVariable("Id") int Id , Model model , Principal principal) {
		System.out.println("CID="+Id);
		model.addAttribute("title", "Contact's Detail- Smart Contact Manger");
		Optional<Contact> contactOptional = cr.findById(Id);
		 Contact contact =  contactOptional.get();
		String userName =  principal.getName();
		 User user = mr.getUserByUserName(userName);
		 if(user.getId() == contact.getUser().getId()) {
			 
			 model.addAttribute("title", contact.getName());
			 model.addAttribute("contact", contact);
		 }
		return "normal/contact_detail";
	}
	
	// delete user 
	@GetMapping("/delete/{Id}")
		public String deleteContact(@PathVariable("Id") int id, Model model , HttpSession session,Principal principal) {
			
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
			 session.setAttribute("message", new Message("contact deleted succefully...", "success"));
		 }
		  
		  return "redirect:/user/viewcontacts/0";
		}
	
	@PostMapping("/updatecontact/{Id}")
	public String openUpdate(@PathVariable("Id") int id , Model model){
			
		model.addAttribute("title", "Update Contact");
		Optional<Contact>contactOptional = cr.findById(id);
		Contact contact = contactOptional.get();
		model.addAttribute("contact", contact);
		
		return "normal/update_contact";
}
	
	@PostMapping("/process-update")
	public String processUpdate(@ModelAttribute Contact contact ,  @RequestParam("profileImage") MultipartFile file, Principal principal, HttpSession session) {
		
		Optional<Contact>contactOptional = cr.findById(contact.getId());
		Contact oldContact = contactOptional.get();
		
		try {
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
			
			session.setAttribute("message", new Message("Your Contact is updated..." , "success"));
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		return "redirect:/user/contact/"+contact.getId();
	}
}


