//package com.Project.ThemeBasedProject.Consumer;
//
//import com.Project.ThemeBasedProject.Dto.WalletDto;
//import com.Project.ThemeBasedProject.Model.Wallet;
//import com.Project.ThemeBasedProject.Repo.WalletRepo;
//import com.Project.ThemeBasedProject.Service.WalletServiceImpl;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.transaction.Transactional;
//import org.ThemeBasedProject.CommonConstants;
//import org.json.simple.JSONObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.kafka.annotation.KafkaListener;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.stereotype.Service;
//
//@Service
//public class KafkaCreatedConsumer {
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private WalletServiceImpl walletService;
//
//    @Autowired
//    private KafkaTemplate<String, String> kafkaTemplate;
//
//    @Autowired
//    private WalletRepo walletRepo;
//
//    @KafkaListener(topics = {CommonConstants.USER_ALTERATION_TOPIC}, groupId = "{wallet.group.id}")
//    public void userUpdated(String message) throws JsonProcessingException {
//        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
//        Integer userId = Integer.parseInt(jsonObject.get(CommonConstants.User_Id).toString());
//        Boolean isNewUser = Boolean.parseBoolean(jsonObject.get(CommonConstants.IsNewUser).toString());
//
//        if (isNewUser) {
//            WalletDto walletDto = WalletDto.builder()
//                    .userId(userId)
//                    .build();
//
//            Wallet wallet = walletService.addWallet(walletDto);
//            if (wallet != null) {
//                kafkaTemplate.send(CommonConstants.Wallet_Creation_topic, objectMapper.writeValueAsString(jsonObject));
//            }
//        }
//    }
//
//    @KafkaListener(topics = {CommonConstants.Txn_Initiated_Topic}, groupId = "{wallet.group.id}")
//    @Transactional
//    public void doTxn(String message) throws JsonProcessingException {
//        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
//        Integer senderId = (Integer) jsonObject.get(CommonConstants.senderUserId);
//        Integer receiverId = (Integer) jsonObject.get(CommonConstants.receiverUserId);
//        Double amount = (Double) jsonObject.get(CommonConstants.amount);
//        Integer txnId = (Integer) jsonObject.get(CommonConstants.TxnId);
//
//        Wallet senderWallet = walletRepo.findByUserId(senderId);
//        Wallet receiverWallet = walletRepo.findByUserId(receiverId);
//
//        if (senderWallet == null || receiverWallet == null) {
//            throw new RuntimeException("Invalid sender or receiver ID");
//        }
//
//        if (senderWallet.getBalance() < amount) {
//            throw new RuntimeException("Insufficient balance for transaction");
//        }
//
//        walletRepo.updateWallet(senderId, -amount);
//        walletRepo.updateWallet(receiverId, amount);
//
//        JSONObject jsonObjectCompleted = new JSONObject();
//        jsonObjectCompleted.put(CommonConstants.TxnId, txnId);
//        kafkaTemplate.send(CommonConstants.Txn_Completed_Topic, objectMapper.writeValueAsString(jsonObjectCompleted));
//    }
//    @KafkaListener(topics = {CommonConstants.Txn_Initiated_Topic},groupId = "{wallet.group.id}")
//    @Transactional
//    public void doAddMoney(String message)throws JsonProcessingException{
//        JSONObject jsonObject=objectMapper.readValue(message,JSONObject.class);
//        Integer userId=(Integer) jsonObject.get(CommonConstants.senderUserId);
//        Double amount=(Double) jsonObject.get(CommonConstants.amount);
//        Integer txnId=(Integer) jsonObject.get(CommonConstants.TxnId);
//
//        Wallet user=walletRepo.findByUserId(userId);
//        if(user==null)
//            throw new RuntimeException("Invalid UserId");
//        walletRepo.updateWallet(userId,amount);
//        JSONObject jsonObject1=new JSONObject();
//        jsonObject1.put(CommonConstants.TxnId,txnId);
//        kafkaTemplate.send(CommonConstants.Txn_Completed_Topic,objectMapper.writeValueAsString(jsonObject1));
//    }
//}
package com.Project.ThemeBasedProject.Consumer;

import com.Project.ThemeBasedProject.Dto.WalletDto;
import com.Project.ThemeBasedProject.Model.User;
import com.Project.ThemeBasedProject.Model.Wallet;
import com.Project.ThemeBasedProject.Repo.WalletRepo;
import com.Project.ThemeBasedProject.Service.WalletServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.ThemeBasedProject.CommonConstants;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

@Service
public class KafkaCreatedConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WalletServiceImpl walletService;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private WalletRepo walletRepo;

    @Autowired
    public RestTemplate restTemplate;

    @KafkaListener(topics = {CommonConstants.USER_ALTERATION_TOPIC}, groupId = "wallet.group.id")
    public void userUpdated(String message) throws JsonProcessingException {
        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
        Integer userId = Integer.parseInt(jsonObject.get(CommonConstants.User_Id).toString());
        Boolean isNewUser = Boolean.parseBoolean(jsonObject.get(CommonConstants.IsNewUser).toString());

        if (isNewUser) {
            WalletDto walletDto = WalletDto.builder()
                    .userId(userId)
                    .build();

            Wallet wallet = walletService.addWallet(walletDto);
            if (wallet != null) {
                kafkaTemplate.send(CommonConstants.Wallet_Creation_topic, objectMapper.writeValueAsString(jsonObject));
            }
        }
    }

    @KafkaListener(topics = {CommonConstants.Txn_Initiated_Topic}, groupId = "wallet.group.id")
    @Transactional
    public void doTxn(String message) throws JsonProcessingException {
        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
        Integer senderId = (Integer) jsonObject.get(CommonConstants.senderUserId);
        Double amount = (Double) jsonObject.get(CommonConstants.amount);
        Integer txnId = (Integer) jsonObject.get(CommonConstants.TxnId);

        Integer receiverId = null;
        if (jsonObject.containsKey(CommonConstants.receiverUserId)) {
            receiverId = (Integer) jsonObject.get(CommonConstants.receiverUserId);
            Wallet senderWallet = walletRepo.findByUserId(senderId);
            Wallet receiverWallet = walletRepo.findByUserId(receiverId);

            if (senderWallet == null || receiverWallet == null) {
                throw new RuntimeException("Invalid sender or receiver ID");
            }

            if (senderWallet.getBalance() < amount) {
                throw new RuntimeException("Insufficient balance for transaction");
            }

            walletRepo.updateWallet(senderId, -amount);
            walletRepo.updateWallet(receiverId, amount);
        }

        JSONObject jsonObjectCompleted = new JSONObject();
        jsonObjectCompleted.put(CommonConstants.TxnId, txnId);
      //  kafkaTemplate.send(CommonConstants.Txn_Completed_Topic, objectMapper.writeValueAsString(jsonObjectCompleted));
        User user1 = restTemplate.getForObject("http://localhost:8080/User/getUser?userId="+senderId, User.class);
        User user2 = restTemplate.getForObject("http://localhost:8080/User/getUser?userId="+receiverId, User.class);
        jsonObjectCompleted.put(CommonConstants.senderUserName,user1.getName());
        jsonObjectCompleted.put(CommonConstants.receiverUserName,user2.getName());
        jsonObjectCompleted.put(CommonConstants.Email,user1.getEmail());
        jsonObjectCompleted.put(CommonConstants.amount,amount);

        kafkaTemplate.send(CommonConstants.Txn_Completed_Topic,objectMapper.writeValueAsString(jsonObjectCompleted));

    }

    @KafkaListener(topics = {CommonConstants.Txn_Initiated_Topic2}, groupId = "wallet.group.id" )
    @Transactional
    public void doAddMoney(String message) throws JsonProcessingException {
        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
        Integer userId = (Integer) jsonObject.get(CommonConstants.senderUserId);
        Double amount = (Double) jsonObject.get(CommonConstants.amount);
        Integer txnId = (Integer) jsonObject.get(CommonConstants.TxnId);

        if (!jsonObject.containsKey(CommonConstants.receiverUserId)) {
            Wallet user = walletRepo.findByUserId(userId);
            if (user == null) {
                throw new RuntimeException("Invalid UserId");
            }
            walletRepo.updateWallet(userId, amount);

            JSONObject jsonObjectCompleted = new JSONObject();
            jsonObjectCompleted.put(CommonConstants.TxnId, txnId);
            User user1=restTemplate.getForObject("http://localhost:8080/User/getUser?userId="+userId, User.class);

        //    kafkaTemplate.send(CommonConstants.Txn_Completed_Topic, objectMapper.writeValueAsString(jsonObjectCompleted));

            jsonObjectCompleted.put(CommonConstants.senderUserName,user1.getName());
            jsonObjectCompleted.put(CommonConstants.Email,user1.getEmail());
            jsonObjectCompleted.put(CommonConstants.amount,amount);

            kafkaTemplate.send(CommonConstants.Txn_Completed_Topic,objectMapper.writeValueAsString(jsonObjectCompleted));
        }
    }
}
