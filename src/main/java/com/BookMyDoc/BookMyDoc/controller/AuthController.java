package com.BookMyDoc.BookMyDoc.controller;

import java.io.File;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.BookMyDoc.BookMyDoc.entity.DoctorDetails;
import com.BookMyDoc.BookMyDoc.entity.User;
import com.BookMyDoc.BookMyDoc.enums.AccountStatus;
import com.BookMyDoc.BookMyDoc.enums.UserRole;
import com.BookMyDoc.BookMyDoc.repository.DoctorDetailsRepository;
import com.BookMyDoc.BookMyDoc.repository.UserRepository;

@Controller
public class AuthController {
	
	@Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private DoctorDetailsRepository doctorDetailsRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
    
    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@ModelAttribute User user,
                           @ModelAttribute DoctorDetails doctorDetails,
                           @RequestParam("doctorPhoto") MultipartFile file) {

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (user.getRole() == UserRole.DOCTOR) {

            user.setStatus(AccountStatus.PENDING);
            userRepository.save(user);

            doctorDetails.setUser(user);

            // ✅ Upload Photo for Doctor
            if (!file.isEmpty()) {
                try {
                    // Store outside project folder
                	String uploadDir = "C:\\Luminar\\Luminar-Project-JDK17-sts-4-29-SPRING-BOOT-BookMyDoc\\BookMyDoc\\uploads";
                    

                    // Make sure folder exists
                    File uploadPath = new File(uploadDir);
                    if (!uploadPath.exists()) {
                        uploadPath.mkdirs();
                    }

                    // Unique file name
                    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

                    // Save file
                    file.transferTo(new File(uploadPath, fileName));

                    doctorDetails.setPhoto(fileName);

                } catch (IOException e) {
                    e.printStackTrace();
                    return "error"; // optional: show error page
                }
            }

            doctorDetailsRepository.save(doctorDetails);

        } else {
            user.setStatus(AccountStatus.APPROVED);
            userRepository.save(user);
        }

        return "redirect:/login";
    }

    
    @Controller
    public class HomeController {

        @GetMapping("/")
        public String home() {
            return "index"; // loads index.html
        }
    }



}
