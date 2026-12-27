package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionsDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TransactionsController {
    @Autowired
    UserRepo userrepo;
    @Autowired
    TransactionsRepo tr;
    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionsDto obj) {
        User user=userrepo.findById(obj.getId())
        .orElseThrow(()->new RuntimeException("User not found"));
        if(obj.getAmount()>user.getBalance()){
            return "Insufficient Balance";
        }
        double newBalance= user.getBalance()-obj.getAmount();
        user.setBalance(newBalance);
        userrepo.save(user);

        Transactions t = new Transactions();
        t.setCurrBalance(user.getBalance());
        t.setUserId(user.getId());
        t.setAmount(obj.getAmount());
        t.setDescription("RS."+obj.getAmount()+"Withdrawal Successfully");

        tr.save(t);
        return "Withdrawal Successfully";
    }

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionsDto obj){
        User user=userrepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not found"));
        double newBalance= user.getBalance()+obj.getAmount();
        user.setBalance(newBalance);
        userrepo.save(user);

        Transactions t = new Transactions();
        t.setCurrBalance(user.getBalance());
        t.setUserId(user.getId());
        t.setAmount(obj.getAmount());
        t.setDescription("RS."+obj.getAmount()+"Deposited Successfully");

        tr.save(t);
        return "Deposited Successfully";
    }
@PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj){
        User sender=userrepo.findById(obj.getId())
                .orElseThrow(()->new RuntimeException("User not found"));
        User receiver = userrepo.findByUsername(obj.getUsername());
        if(receiver==null){
            return "Receiver not found";
        }
        if(obj.getAmount()<=0){
            return "Invalid Amount";
        }
        if(sender.getUsername().equals(receiver.getUsername())){
            return "Self Transfer Not Allowed";
        }
        if(obj.getAmount()>sender.getBalance()){
            return "Insufficient Balance";
        }
    double Sbalance = sender.getBalance()-obj.getAmount();
    double Rbalance= receiver.getBalance()+obj.getAmount();

    sender.setBalance(Sbalance);
    receiver.setBalance(Rbalance);

    userrepo.save(sender);
    userrepo.save(receiver);

    Transactions t1= new Transactions();
    Transactions t2= new Transactions();

    t1.setCurrBalance(sender.getBalance());
    t1.setUserId(sender.getId());
    t1.setAmount(obj.getAmount());
    t1.setDescription("RS."+obj.getAmount()+" Sent to "+receiver.getUsername());

    tr.save(t1);

    t2.setCurrBalance(receiver.getBalance());
    t2.setUserId(receiver.getId());
    t2.setAmount(obj.getAmount());
    t2.setDescription("RS."+obj.getAmount()+" Received From " +sender.getUsername());

    tr.save(t2);
    return "Transfer Completed Successfully";
}
@GetMapping("/passbook/{id}")
 public List<Transactions> passbook(@PathVariable int id){
        return tr.findAllByUserId(id);
}
}
