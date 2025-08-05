package com.Project.ThemeBasedProject.Service;

import com.Project.ThemeBasedProject.Dto.TxnAddMoneyDto;
import com.Project.ThemeBasedProject.Dto.TxnRequestDto;
import com.Project.ThemeBasedProject.Exceptions.TxnExceptions;
import com.Project.ThemeBasedProject.Model.Txn;
import com.Project.ThemeBasedProject.Model.TxnStatus;
import com.Project.ThemeBasedProject.Model.Wallet;
import com.Project.ThemeBasedProject.Repo.TxnRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ThemeBasedProject.CommonConstants;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ScopeMetadata;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class TxnServiceImpl {

    @Autowired
    public RestTemplate restTemplate;

    @Autowired
    public KafkaTemplate<String,String> kafkaTemplate;

    @Autowired
    public ObjectMapper objectMapper;

    @Autowired
    private TxnRepo txnRepo;

    public Txn createTxn(TxnRequestDto txnRequestDto) throws JsonProcessingException {
        Integer senderId=txnRequestDto.getSenderContact();
        Integer receiverId=txnRequestDto.getReceiverContact();
        Double amount=txnRequestDto.getAmount();

       Wallet senderDetail= restTemplate.getForEntity("http://localhost:8081/wallets?userId="+senderId, Wallet.class).getBody();
       Wallet receiverDetail=restTemplate.getForEntity("http://localhost:8081/wallets?userId="+receiverId, Wallet.class).getBody();
        if(senderDetail==null || receiverDetail==null)
        {
             throw new TxnExceptions("Sender or Receiver is null");
        }
        if(senderDetail.getBalance()<amount)
            throw new TxnExceptions("Insufficient Balance");

        JSONObject jsonObject=new JSONObject();
        jsonObject.put(CommonConstants.senderUserId,senderDetail.getUserId());
        jsonObject.put(CommonConstants.receiverUserId,receiverDetail.getUserId());
        jsonObject.put(CommonConstants.amount,amount);

    //    kafkaTemplate.send(CommonConstants.Txn_Initiated_Topic,objectMapper.writeValueAsString(jsonObject));


        Txn txn = Txn.builder()
                .amount(amount)
                .senderContact(senderDetail.getUserId())
                .receiverContact(receiverDetail.getUserId())
                .txnStatus(TxnStatus.INITIATED)
                     .build();
        txn=txnRepo.save(txn);
        jsonObject.put(CommonConstants.TxnId,txn.getId());
        kafkaTemplate.send(CommonConstants.Txn_Initiated_Topic,objectMapper.writeValueAsString(jsonObject));
        return txn;
    }

    public Txn addMoney(TxnAddMoneyDto txnAddMoneyDto) throws JsonProcessingException {
        Integer userId = txnAddMoneyDto.getUserId();
        Double  amount=txnAddMoneyDto.getBalance();

        Wallet userWallet= restTemplate.getForEntity("http://localhost:8081/wallets?userId="+userId, Wallet.class).getBody();
        if(userWallet==null)
        {
            throw new TxnExceptions("Sender or Receiver is null");
        }
        JSONObject jsonObject=new JSONObject();
        jsonObject.put(CommonConstants.senderUserId,userWallet.getUserId());
        jsonObject.put(CommonConstants.amount,amount);
        Txn txn=Txn.builder()
                .senderContact(userId)
                .amount(amount)
                .txnStatus(TxnStatus.INITIATED)
                .build();
        txnRepo.save(txn);
        jsonObject.put(CommonConstants.TxnId,txn.getId());
        kafkaTemplate.send(CommonConstants.Txn_Initiated_Topic2,objectMapper.writeValueAsString(jsonObject));
        return txn;
    }
}
