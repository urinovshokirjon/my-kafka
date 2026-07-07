package uz.urinov.product.service;

import uz.urinov.product.dto.ProductCreateDto;

public interface ProductService {
    String createProductAsynchronous(ProductCreateDto productCreateDto);
    String createProductSynchronous(ProductCreateDto productCreateDto) throws Exception;
}
