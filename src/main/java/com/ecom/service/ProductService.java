package com.ecom.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Product;
import com.ecom.repo.ProductRepo;

@Service
public class ProductService {

	@Autowired
	private ProductRepo repo;

	public List<Product> getAllProducts() {
		// TODO Auto-generated method stub
		return repo.findAll();
	}

	public Product getProductById(int id) {
		// TODO Auto-generated method stub
		return repo.findById(id).orElse(new Product(-1));
	}		
		/*
		 * bad practice of using null .orElse(null)
		 * 1. instead of null use .orElse(new Product(-1)) here, (it will create a product with id=-1,
		 * so, if id<0, it will throw http status as 404 not found
		 * 2. create a constructor in the model class with just 'id' as a parameter
		 * 		public Product(int id) {
					this.id= id;
				}
		 * 3.  In controller:
		 * 	if(product.getId()>0) {
			return new ResponseEntity<>(product, HttpStatus.OK);
			} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
			}
			
			Or use Exceptional Handling only:
			Optional<Product> product = repo.findById(id);
		if(product.isPresent()) {
			return product.get();
		}
			else throw new ProductNotFoundException("No Product Found");
		*/

//	public Product addProduct(Product product) {
//		return repo.save(product);
//	}

//	If we want to accept product images also from the client
	public Product addOrUpdateProduct(Product product, MultipartFile image) throws IOException {
		// TODO Auto-generated method stub
		product.setImageName(image.getOriginalFilename());
		product.setImageType(image.getContentType());
		product.setImageData(image.getBytes()); //THROWS EXCEPTION
		return repo.save(product);
	}

	// since the add and update Product has same code, we can create a common method addOrUpdateProduct
//	public Product updateProduct(Product product, MultipartFile image) throws IOException {
//		// TODO Auto-generated method stub
//		product.setImageName(image.getOriginalFilename());
//		product.setImageType(image.getContentType());
//		product.setImageData(image.getBytes()); //THROWS EXCEPTION
//		return repo.save(product);
//	}
	
	public void deleteProduct(int id) {
		repo.deleteById(id);
	}

	public List<Product> searchProducts(String keyword) {
		// TODO Auto-generated method stub
		return repo.searchProducts(keyword);
	}
}
