//package com.Project.ThemeBasedProject.Consumer;
//
//import com.fasterxml.jackson.core.JacksonException;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.ThemeBasedProject.CommonConstants;
//import org.json.simple.JSONObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.mail.SimpleMailMessage;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.stereotype.Service;
//
//@Service
//public class NotificationConsumer {
//    //to write mail it is used
//    @Autowired
//    private SimpleMailMessage simpleMailMessage;
//
//    //to send mail, we use it
//    @Autowired
//    private JavaMailSender javaMailSender;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @KafkaListener(topics = {CommonConstants.Wallet_Creation_topic}, groupId = "wallet.group.id")
//    public void sendNotification(String message) throws JsonProcessingException {
//
//        JSONObject object = objectMapper.readValue(message, JSONObject.class);
//
//        String name = (String)object.get(CommonConstants.Name);
//        String email = (String)object.get(CommonConstants.Email);
//        simpleMailMessage.setTo(email);
//        simpleMailMessage.setSubject("Ewallet created ");
//        simpleMailMessage.setFrom("jbdl78Demo@gmail.com");
//        simpleMailMessage.setText("welcome "+ name + "Wallet has been created");
//        javaMailSender.send(simpleMailMessage);
//
//    }
//
//    @KafkaListener(topics ={CommonConstants.Txn_Completed_Topic},groupId = "wallet.group.id")
//    public void paymentNotification(String message) throws JsonProcessingException{
//        JSONObject object=objectMapper.readValue(message, JSONObject.class);
//
//
//    }
//}
//
package com.Project.ThemeBasedProject.Consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ThemeBasedProject.CommonConstants;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationConsumer {

    @Autowired
    private JavaMailSender javaMailSender;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = {CommonConstants.Wallet_Creation_topic}, groupId = "wallet.group.id")
    public void sendNotification(String message) throws JsonProcessingException {
        JSONObject object = objectMapper.readValue(message, JSONObject.class);

        String name = (String) object.get(CommonConstants.Name);
        String email = (String) object.get(CommonConstants.Email);

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(email);
        mailMessage.setSubject("E-Wallet Created");
        mailMessage.setFrom("jbdl78Demo@gmail.com");
        mailMessage.setText("Welcome " + name + ",\nYour wallet has been successfully created!");

        javaMailSender.send(mailMessage);
    }

    @KafkaListener(topics = {CommonConstants.Txn_Completed_Topic}, groupId = "Wallet-Group")
    public void paymentNotification(String message) throws JsonProcessingException {
        JSONObject object = objectMapper.readValue(message, JSONObject.class);

        String senderName = (String) object.get(CommonConstants.senderUserName);
        String email = (String) object.get(CommonConstants.Email);
        Double amount = (Double) object.get(CommonConstants.amount);

        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setTo(email);
        mailMessage.setFrom("jbdl78Demo@gmail.com");
        if (!object.containsKey(CommonConstants.receiverUserName)) {
            mailMessage.setSubject("Money Added to Wallet");
            mailMessage.setText("Hi " + senderName + ",\nYou have successfully added ₹" + amount + " to your wallet.");
        } else {
            String receiverName = (String) object.get(CommonConstants.receiverUserName);
            mailMessage.setSubject("Money Transferred");
            mailMessage.setText("Hi " + senderName + ",\nYou have successfully transferred ₹" + amount + " to " + receiverName + ".");
        }

        javaMailSender.send(mailMessage);
    }
}

