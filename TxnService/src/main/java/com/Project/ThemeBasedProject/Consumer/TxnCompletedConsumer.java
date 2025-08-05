package com.Project.ThemeBasedProject.Consumer;

import com.Project.ThemeBasedProject.Model.Txn;
import com.Project.ThemeBasedProject.Model.TxnStatus;
import com.Project.ThemeBasedProject.Repo.TxnRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ThemeBasedProject.CommonConstants;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TxnCompletedConsumer {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TxnRepo txnRepo;

    @KafkaListener(topics = {CommonConstants.Txn_Completed_Topic}, groupId = "${txn.completed.id}")
    public void txnDone(String message) throws JsonProcessingException {
        JSONObject jsonObject = objectMapper.readValue(message, JSONObject.class);
        Integer txnId=(Integer)jsonObject.get(CommonConstants.TxnId);

        Optional<Txn> optionalTxn=txnRepo.findById(txnId);
        if(optionalTxn.isPresent()){
            Txn txn=optionalTxn.get();
            txn.setTxnStatus(TxnStatus.SUCCESS);
            txnRepo.save(txn);
        }
    }

}