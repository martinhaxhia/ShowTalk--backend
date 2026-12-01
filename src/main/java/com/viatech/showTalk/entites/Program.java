package com.viatech.showTalk.entites;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;




@Entity
@Table(name = "program")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Program {




    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    /*
    TODO:ADD IMAGE URL TO PROGRAM TABLE IN DB
     */

    private String imageUrl;


    private String description;
    private Instant startTime;
    private Instant endTime;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User moderator;


//this is not saved in the db but calculated here
    @Transient
    public Status getStatus() {
        Instant now = Instant.now();

        if (now.isBefore(startTime)) {
            return Status.UPCOMING;
        }

        if (now.isBefore(endTime)) {
            return Status.LIVE;
        }

        return Status.ARCHIVED;
    }





}
