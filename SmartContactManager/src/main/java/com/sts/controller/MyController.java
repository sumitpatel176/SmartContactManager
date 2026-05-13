package com.sts.controller;


import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.sts.entity.User;
import com.sts.helper.Message;
import com.sts.sevice.MyService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class MyController {
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private MyService ms;

	@GetMapping("/")
	public String homeController(Model model) {
		model.addAttribute("title" , "Home- Smart Contact Manger");
		return "home";
	}
	
	@GetMapping("/about")
	public String aboutController(Model model) {
		model.addAttribute("title" , "About- Smart Contact Manger");
		return "about";
	}
	
	@GetMapping("/signup")
	public String signupController(Model model , MultipartFile file,HttpSession session) {
		model.addAttribute("title" , "Signup- Smart Contact Manger");
		model.addAttribute("user" , new User());
		//session.removeAttribute("message");
		return "signup";
	}
	
	// handler for registering user
	@PostMapping("/do_register")
	public String registerUser( @Validated @ModelAttribute("user") User user,BindingResult result1, @RequestParam("profileImage") MultipartFile file, @RequestParam(value= "agreement" , defaultValue = "false") boolean agreement , Model model , HttpSession session ) {
		
		
		model.addAttribute("title", "Register-Smart Contact Manager");
		
		
		System.out.println("validation"+result1.hasErrors());
		if(result1.hasErrors()) {
			System.out.println("ERROR "+result1.toString());
			model.addAttribute("user", user);
			return "signup";
		}
		
		
		
		try {
			if(!agreement) {
				System.out.println("you have not agrred the terms and condition");
				throw  new Exception("you have not agrred the terms and condition");
			}
			
			if(file.isEmpty()) {
				System.out.println("file did not upload");
				user.setImageUrl("default.png");
			}else {
				user.setImageUrl(file.getOriginalFilename());
				File saveFile = new ClassPathResource("static/img").getFile();
				Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
				Files.copy(file.getInputStream(),path, StandardCopyOption.REPLACE_EXISTING);
				
				System.out.println("Image is uploaded");
			}
	
		   System.out.println("Agrreement" +agreement);
			System.out.println("user" +user);
			model.addAttribute("user" , user);
			// user.setImageUrl("default.png");
			user.setRole("ROLE_USER");
			user.setEnabled(true);
			
			user.setPassword(passwordEncoder.encode(user.getPassword()));
			User result = ms.addUser(user);
			model.addAttribute("user", new User());
			
			session.setAttribute("message", new Message("Successfully Registered !! ","alert-success"));
			return "redirect:/signup";
			
		}catch(Exception e) {
			e.printStackTrace();
			model.addAttribute("user", user);
			session.setAttribute("message", new Message("Something went wrong !! "+e.getMessage() , "alert-danger"));
			return "signup";
		}
		
		}
	
	@GetMapping("/signin")
	public String loginController(Model model) {
		model.addAttribute("title" , "Login- Smart Contact Manger");
		return "login";
	}
		
}
