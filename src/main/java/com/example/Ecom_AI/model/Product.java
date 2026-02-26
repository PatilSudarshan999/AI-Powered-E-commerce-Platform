package com.example.Ecom_AI.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Entity
//@Scope("prototype")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)    // @GeneratedValue(strategy = GenerationType.IDENTITY) is used to automatically generate
    // the primary key value using the database’s auto-increment mechanism.
    private Integer id;    // need to ise Integer else it gives error while adding image
    private String name;
    private String description;
    private String brand;
    private BigDecimal price;
    private String category;
    //@JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "dd-MM-yyyy")// used to convert objects into json
    private Date releaseDate;
    private boolean productAvailable;
    private int stockQuantity;

    // for image data
    private String imageName;
    private String imageType;
    @Lob   // large objects...it tells spring that image is large object
    private byte[] imageData;    // actual image is stored in byte



}
