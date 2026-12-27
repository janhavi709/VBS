package com.vbs.demo.controllers;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HIstoryRepo;
import com.vbs.demo.repositories.TransactionsRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins="*")
public class UserController {
    @Autowired
    UserRepo userrepo;
    @Autowired
    TransactionsRepo tr;
     @Autowired
    HIstoryRepo hr;

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        userrepo.save(user);
        return "Successfully Registered";
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDto u) {
        User user = userrepo.findByUsername(u.getUsername());
        if (user == null) {
            return "User not found";
        }
        if (!(u.getPassword().equals(user.getPassword()))) {
            return "Incorrect Password";
        }
        if (!(u.getRole().equals(user.getRole()))) {
            return "Incorrect Role";
        }
        return String.valueOf(user.getId());
    }
    @GetMapping("/get-details/{id}")
    public DisplayDto display (@PathVariable int id) {
        User user=userrepo.findById(id)
                .orElseThrow(()-> new RuntimeException("User not found"));
    DisplayDto obj =new DisplayDto();
    obj.setUsername(user.getUsername());
    obj.setBalance(user.getBalance());
    return obj;
    }
 @PostMapping("/update")
    public String update(@RequestBody UpdateDto obj) {
        User user = userrepo.findById(obj.getId())
                .orElseThrow(()-> new RuntimeException("User not found"));
        if(obj.getKey().equalsIgnoreCase("Name")){
            if(obj.getValue().equals(user.getName())){
                return "Name cannot be same";
            }
            user.setName(obj.getValue());
        }
        else if(obj.getKey().equalsIgnoreCase("Password")){
            if(obj.getValue().equals(user.getPassword())){
                return "Password cannot be same";
            }
            user.setPassword(obj.getValue());
     }
        else if(obj.getKey().equalsIgnoreCase("Email")){
        if(obj.getValue().equals(user.getEmail())){
            return "Email cannot be same";
        }
        User user2 =userrepo.findByEmail(obj.getValue());
        if(user2!=null){
            return "Email Already Exists";
        }
        user.setEmail(obj.getValue());
        }
        else
        {
            return "Invalid Key";
        }
        userrepo.save(user);
        return "Update Completed Successfully";
 }

 @GetMapping("/users")
    public List<User> Giveusers(@RequestParam String sortBy, @RequestParam String order)
 {
    Sort sort;
    if(order.equals("desc"))
        sort= Sort.by(sortBy).descending();
    else
        sort= Sort.by(sortBy).ascending();
    return userrepo.findAllByRole("customer",sort);
 }

 @PostMapping("/add/{adminId}")
    public String addUser(@RequestBody User user, @PathVariable int adminId){
        userrepo.save(user);
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" created user"+ user.getUsername());
        hr.save(h1);

        Transactions t = new Transactions();
        t.setUserId(user.getId());
        t.setCurrBalance(user.getBalance());
        t.setDescription("Rs" + user.getBalance() + "Deposited Successfully");
        t.setAmount(user.getBalance());
        tr.save(t);
        return "User added Successfully";
    }

    @GetMapping("/histories")
    public List<History> history()
    {
        return hr.findAll();
    }
    @GetMapping("/users/{keyword}")
    public  List<User> search(@PathVariable String keyword)
    {
        return userrepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
    @DeleteMapping("/delete-user/{tdId}/admin/{adminId}")
    public String deleteUser(@PathVariable int tdId, @PathVariable int adminId)
    {
        User user=userrepo.findById(tdId)
                .orElseThrow(()-> new RuntimeException("User not found"));
        if(user.getBalance()>0)
            return "Please empty account to delete";

        History h= new History();
        h.setDescription("Admin "+adminId+" deleted user"+ user.getUsername());
        hr.save(h);

        userrepo.delete(user);
        return "User deleted Successfully";
    }
}


