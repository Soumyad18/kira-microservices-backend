package com.kira.customerService.data.db.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
public class Customer extends BaseEntity {
    @Id
    private String uuid;
    private String email;
    private String role;
    private String firstname;
    private String lastname;
    private String phoneNo;

    @Lob
    private byte[] profileImage;

    @OneToOne
    @MapsId   // tells JPA to use the same PK as User
    @JoinColumn(name = "uuid")  // FK column referencing User.id
    private User user;


    @OneToMany(mappedBy = "customer",fetch = FetchType.LAZY)
    private List<Address> address;
}
