package com.ecom.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Product;
import com.ecom.service.ProductService;

@RestController
@RequestMapping("/api")
public class ProductController {

	@Autowired
	private ProductService service;

	@GetMapping("/products")
	public ResponseEntity<List<Product>> getProducts() {
		return new ResponseEntity<>(service.getAllProducts(), HttpStatus.OK);
	}

	@GetMapping("/product/{id}")
	public ResponseEntity<Product> getProductById(@PathVariable int id) {
		Product product = service.getProductById(id);
//		if(product!=null) {
		if (product.getId() > 0) {
			return new ResponseEntity<>(product, HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

//	@PostMapping("/product")
//	public ResponseEntity<Product> addProduct(@RequestBody Product product){
//		return new ResponseEntity<Product>(service.addProduct(product), HttpStatus.CREATED);
//	}

//	If we want to accept product images also from the client
//	we will send our request in two parts: 1. json data 2. image data
//	for this we will use @RequestPart instead of @RequestBody
	@PostMapping("/product")
	public ResponseEntity<?> addProduct(@RequestPart Product product, @RequestPart MultipartFile image) {
		try {
			return new ResponseEntity<>(service.addOrUpdateProduct(product, image), HttpStatus.CREATED);
		} catch (IOException e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

// fetch product image
	@GetMapping("/product/{productId}/image")
	public ResponseEntity<byte[]> getProductImage(@PathVariable int productId) {
		Product product = service.getProductById(productId);
		if (product.getId() > 0) {
			return new ResponseEntity<>(product.getImageData(), HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

//	update product by ID, but it's just for fetching product
	@PutMapping("/product/{id}")
	public ResponseEntity<String> updateProduct(@PathVariable int id, @RequestPart Product product,
			@RequestPart MultipartFile image) {
		Product updatedProduct = null;
		try {
			updatedProduct = service.addOrUpdateProduct(product, image);
			return new ResponseEntity<>("Updated", HttpStatus.OK);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	/*
	 * - In the current approach of passing the entire Product object,
	 * productRepo.save(product) checks whether product.getId() exists in the
	 * database. If it does, it performs an update, if not, it creates a new
	 * product. So, if the incoming product already has a valid ID, it will be
	 * updated as expected.
	 * 
	 * - However, this works only if the client sends the correct ID inside the
	 * product JSON that matches the ID in the URL path. To avoid any inconsistency
	 * or unintended inserts, a small and safe improvement would be to explicitly
	 * set:
	 * 
	 * product.setId(id); or pass the id in the json in postman
	 * 
	 * - This ensures that the update is always made for the product ID specified in
	 * the URL. Even if the client sends the wrong or no ID, the backend logic
	 * remains consistent and reliable.
	 */

	@DeleteMapping("/product/{id}")
	public ResponseEntity<String> deleteProduct(@PathVariable int id) {
		Product product = service.getProductById(id);
		if (product != null) {
			service.deleteProduct(id);
			return new ResponseEntity<>("Deleted", HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Not Found", HttpStatus.NOT_FOUND);
		}
	}

	/*
	 * shows “Deleted,” even if that product doesn’t exist. 1. Current logic *
	 * public Product getProductById(int id) { return
	 * productRepo.findById(id).orElse(new Product(-1)); } Here, even if the product
	 * does not exist, it never returns null — it returns a dummy Product object
	 * with id = -1. So in your controller:
	 * 
	 * if (product != null) { productService.deleteProduct(id); return new
	 * ResponseEntity<>("Deleted", HttpStatus.OK); } The condition product != null
	 * is always true, because a new dummy product is created—meaning it always
	 * shows “Deleted,” even if that product doesn’t exist.
	 * 
	 * 2. Fix the logic of getProductById(int id): * public Product
	 * getProductById(int id) { return productRepo.findById(id).orElse(null); } Now,
	 * the controller works exactly as expected. Feel free to ask if you have any
	 * doubts.
	 */

//	// search product by keyword using path variable
//	@GetMapping("/product/search/{keyword}")
//	public ResponseEntity<List<Product>> searchByKeyword(@PathVariable String keyword){
//		return new ResponseEntity<>(service.search(keyword), HttpStatus.FOUND);
//	}

	// search product by keyword using RequestParam,
	// url will be like //
	// http://localhost:8080/api/products/search?keyword=${value}
	// @RequestParam is used to capture values from URL query parameters and bind
	// them to method parameters
	@GetMapping("/products/search")
	public ResponseEntity<List<Product>> searchProducts(@RequestParam String keyword) {
		 System.out.println("searching with :" + keyword);
		return new ResponseEntity<>(service.searchProducts(keyword), HttpStatus.FOUND);
	}
}
