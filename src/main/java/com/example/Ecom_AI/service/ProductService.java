package com.example.Ecom_AI.service;

import com.example.Ecom_AI.model.Product;
import com.example.Ecom_AI.repo.ProductRepo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ProductService {

    @Autowired
    private ProductRepo productRepo;

    @Autowired     // in config we have created its function
    private ChatClient chatClient;       // to talk with ai we need Chatclient

    @Autowired
    private AiImageGeneratorService aiImageGenService;

    @Autowired
    private VectorStore vectorStore;

    public List getAllProducts() {
        return productRepo.findAll();
    }


    public Product getProductById(int id) {
       // return productRepo.findById(id).get();   // using get we didnt need to create method in repo and perform action
        return productRepo.findById(id).orElse(null);
    }

    public Product addProduct(Product product, MultipartFile image) throws IOException {
       // before saving the file to database we set image name,type and data
        product.setImageName(image.getOriginalFilename());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());
        //  now save to db
       Product savedProduct = productRepo.save(product);
       String content = String.format("""
                
                Product Name: %s
                Description: %s
                Brand: %s
                Category: %s
                Price: %.2f
                Release Date: %s
                Available: %s
                Stock: %s
                """,
        savedProduct.getName(),
                savedProduct.getDescription(),
                savedProduct.getBrand(),
                savedProduct.getCategory(),
                savedProduct.getPrice(),
                savedProduct.getReleaseDate(),
                savedProduct.isProductAvailable(),
                savedProduct.getStockQuantity());

        Document document = new Document(
                UUID.randomUUID().toString(),
                content,
                Map.of("productId", String.valueOf(savedProduct.getId()))
        );

        vectorStore.add(List.of(document));
       return savedProduct;
    }


    public Product updateProduct(Product product, MultipartFile image) throws IOException {
        // for update we use same things which we use to add the product
        product.setImageName(image.getOriginalFilename());
        product.setImageType(image.getContentType());
        product.setImageData(image.getBytes());

        return productRepo.save(product);
    }

    // // instead of using two different methods to add and update we can use single method addorUpdate method just in controller change the name of method call add and update to addoUpdate method
//    public Product updateorProduct(Product product, MultipartFile image) throws IOException {
//        // for update we use same things which we use to add the product
//        product.setImageName(image.getOriginalFilename());
//        product.setImageType(image.getContentType());
//        product.setImageData(image.getBytes());
//
//        return productRepo.save(product);
//    }

    public void deleteProduct(int id) {
         productRepo.deleteById(id);
    }

        // still now we were using JPA methods to perform various operation but now to search we have to create our own method on Repository class
    public List<Product> searchProducts(String keyword) {
        return productRepo.searchProducts(keyword);
    }

    public String generateDescription(String name, String category) {
        // we need prompt in format
        String description = String.format("""
                Write a concise and professional product description for an e-commerce listing.
                
                Product Name: %s
                Category: %s
                
                Keep it simple, engaging, and highlight its primary features or benefits.
                Avoid technical jargon and keep it customer-friendly.
                Limit the description to 250 characters maximum.
                """, name,category);

        String desc = chatClient.prompt(description)
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();

        return desc;
    }

    public byte[] generateImage(String name, String category, String description) {
        String imagePrompt = String.format("""
                 Generate a highly realistic, professional-grade e-commerce product image.
                
                                     Product Details:
                                     - Category: %s
                                     - Name: '%s'
                                     - Description: %s
                
                                     Requirements:
                                     - Use a clean, minimalistic, white or very light grey background.
                                     - Ensure the product is well-lit with soft, natural-looking lighting.
                                     - Add realistic shadows and soft reflections to ground the product naturally.
                                     - No humans, brand logos, watermarks, or text overlays should be visible.
                                     - Showcase the product from its most flattering angle that highlights key features.
                                     - Ensure the product occupies a prominent position in the frame, centered or slightly off-centered.
                                     - Maintain a high resolution and sharpness, ensuring all textures, colors, and details are clear.
                                     - Follow the typical visual style of top e-commerce websites like Amazon, Flipkart, or Shopify.
                                     - Make the product appear life-like and professionally photographed in a studio setup.
                                     - The final image should look immediately ready for use on an e-commerce website without further editing.
                                     """, category, name, description);

        byte[] aiImage = aiImageGenService.generateImage(imagePrompt); // we created another class named ai image generator in service
        return aiImage;
    }
}
