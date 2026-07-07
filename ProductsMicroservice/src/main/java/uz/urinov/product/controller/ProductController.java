package uz.urinov.product.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.urinov.product.dto.ProductCreateDto;
import uz.urinov.product.error.ErrorMessage;
import uz.urinov.product.service.ProductService;

import java.util.Date;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;


    @PostMapping("/asynchronous")
    public ResponseEntity<String> createProductAsynchronous(@RequestBody ProductCreateDto product) {
        String productId = productService.createProductAsynchronous(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(productId);
    }

    @PostMapping("/synchronous")
    public ResponseEntity<Object> createProductSynchronous(@RequestBody ProductCreateDto product) {

        String productId = null;
        try {
            productId = productService.createProductSynchronous(product);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorMessage(new Date(), e.getMessage(), "/products/synchronous"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(productId);
    }


}
