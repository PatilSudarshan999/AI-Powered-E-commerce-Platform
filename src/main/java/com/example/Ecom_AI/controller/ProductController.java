package com.example.Ecom_AI.controller;

import com.example.Ecom_AI.model.Product;
import com.example.Ecom_AI.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController   // so that it could send the JSON data
@RequestMapping("/api")   // common for all
@CrossOrigin   // this annotation allows the front end and backend to integrate with any port no. such as react work on port 5173 and spring work on port 8000

public class ProductController {


    @Autowired
    private ProductService productService;

    //    @GetMapping("/products")
//    public List<Product> getProducts(){
//        return productService.getAllProducts();
//    }
    // To display the status such as 404 notfound, 200 ok.... we use ResponseEntity and pass two parameters
    @GetMapping("/products")
    public ResponseEntity<List<Product>> getProducts() {  // in response entity we give our type of method
        return new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);   // in responseentity we can pass two variables one our method call and second our status
    }

    // to gete data by id
    @GetMapping("/product/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id) {
        Product product = productService.getProductById(id);

        if (product != null) {
            return new ResponseEntity<>(product, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // to call function from service class  to generate description for specific product while adding a product
    @PostMapping("product/generate-description")
    public ResponseEntity<String> generateDescription(@RequestParam String name,@RequestParam String category){
        try{
            String aiDesc = productService.generateDescription(name,category);   // call a function from service
            return new ResponseEntity<>(aiDesc,HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //it call function from service to generate image
    @PostMapping("product/generate-image")
    public ResponseEntity<?> generateImage(@RequestParam String name,@RequestParam String category,@RequestParam String description){
        try{
           byte[] aiImage = productService.generateImage(name,category,description);
           return new ResponseEntity<>(aiImage,HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // to send the data to db
    @PostMapping("/product")
    public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile imageFile) {   // instead of using RequestBody we usd RequestPart so that we can pass both Json data and image and image is took in MultiPart file
        Product savedProduct = null;        // we created the object of product to save the result of function call below and that object is used to give return status
        try {
            savedProduct = productService.addProduct(product, imageFile);
            return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
        } catch (IOException e) {

            //     throw new RuntimeException(e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // to get or read data by id and image
    @GetMapping("/product/{productId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int productId){  // as we are returning image so method type is byte array
        Product product = productService.getProductById(productId);    // we took particular product here

        if(product.getId() > 0) {
            return new ResponseEntity<>(product.getImageData(), HttpStatus.OK);   // we took image from that particular product by product.getImageData();
        }else{
            return  new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // to update the data
    @PutMapping("/product/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable int id,@RequestPart Product product, @RequestPart MultipartFile imageFile){     // we are doing both updating and saving of json data and image
        Product updatedProduct = null;
        try{
            updatedProduct = productService.updateProduct(product,imageFile);
            return new ResponseEntity<>("updated",HttpStatus.OK);
        }catch(IOException e){
            return new ResponseEntity<>(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }


    // for delete
    @DeleteMapping("/product/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable int id){
        Product product = productService.getProductById(id);   // get that product by id
        if(product != null){                          // check if product consists in db
            productService.deleteProduct(id);       // if product present than delete
            return new ResponseEntity<>("Deleted",HttpStatus.OK);
        }else{
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    // for search
    @Transactional(readOnly = true)   // this annotation is important for search or it will give error to search in ui
    @GetMapping("/products/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword){    // we will get the list while searching so we used List<Type>
        List<Product> products = productService.searchProducts(keyword);
        return new ResponseEntity<>(products,HttpStatus.OK);
    }




}





